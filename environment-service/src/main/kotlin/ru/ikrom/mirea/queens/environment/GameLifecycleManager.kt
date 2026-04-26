package ru.ikrom.mirea.queens.environment

import kotlinx.coroutines.*
import ru.ikrom.mirea.queens.data.RepositoryJvm
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.protocol.*
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Controls the lifecycle of a game run:
 *   - Loads board config from DB
 *   - Computes agent interaction order (pinned-first, sorted by priority)
 *   - Launches and initializes agent processes
 *   - Starts the search chain
 *   - Handles stop/restart/reconfiguration
 *   - Persists run data to DB
 *
 * This class is the orchestration layer. It does NOT implement
 * any of the queens search logic itself — that lives in AgentRuntime.
 */
class GameLifecycleManager(
    private val aggregator: GameStateAggregator,
    private val processManager: AgentProcessManager,
    private val repository: RepositoryJvm
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // In-memory config (not persisted — session-specific)
    private val columnPriorities = mutableMapOf<Int, Int>()
    private val pinnedRowsByColumn = mutableMapOf<Int, Int>()

    @Volatile private var currentGameId: String = UUID.randomUUID().toString()
    @Volatile private var currentRunId: String = ""
    @Volatile private var currentBoardSize: Int = 8

    private val isRunning = AtomicBoolean(false)
    private val searchJob = AtomicReference<Job?>(null)

    /**
     * The URL at which agents can reach the environment.
     * In Docker: use QUEENS_ENV_CALLBACK_URL (e.g. http://environment:8080).
     * In dev:    defaults to localhost.
     */
    val environmentBaseUrl: String =
        System.getenv("QUEENS_ENV_CALLBACK_URL") ?: "http://localhost:8080"

    /**
     * Update a single cell's configuration.
     * Persists to DB and updates in-memory priority/pin state.
     */
    suspend fun updateCellConfig(
        row: Int, col: Int, color: String, cost: Int,
        priority: Int, pinned: Boolean, boardSize: Int
    ) {
        columnPriorities[col] = priority
        if (pinned) {
            pinnedRowsByColumn[col] = row
        } else {
            pinnedRowsByColumn.remove(col)
        }
        val agentColor = AgentColor.fromString(color)
        val agentNumber = row * boardSize + col + 1
        repository.saveCellState(agentNumber, row, col, agentColor, cost, boardSize)
    }

    /**
     * Start a new game. If a game is already running, stop it first.
     *
     * Returns (gameId, runId) IMMEDIATELY after initialising the aggregator so the HTTP
     * handler can respond to the UI without waiting for N JVM processes to warm up.
     * Agent launching + chain start happen in a background coroutine; the UI learns about
     * progress through WebSocket events (AgentLifecycleChanged, BoardUpdated, etc.).
     */
    suspend fun startGame(boardSize: Int, animationDelayMs: Long): Pair<String, String> {
        stopCurrentRun()

        val gameId = UUID.randomUUID().toString()
        val runId = UUID.randomUUID().toString()
        currentGameId = gameId
        currentRunId = runId
        currentBoardSize = boardSize

        // Load board config from DB (fast queries — done synchronously before returning)
        repository.initializeBoardStates(boardSize)
        val allStates = repository.getAllStates(boardSize)
        val cellStates = allStates.map { (pos, colorCost) ->
            CellStateDto(pos.first, pos.second, colorCost.first.name, colorCost.second)
        }

        // Compute agent chain order: pinned-first, sorted by priority then col
        val orderedCols = computeInteractionOrder(boardSize)
        val agentIds = orderedCols.mapIndexed { idx, col -> "agent-${runId.take(8)}-col$col-$idx" }

        // Initialise aggregator immediately so broadcast works from this point forward
        aggregator.initRun(gameId, runId, boardSize, cellStates)

        // Persist run record (non-blocking best-effort)
        try { repository.saveGameRun(runId, gameId, boardSize) } catch (_: Exception) {}

        isRunning.set(true)

        // ── Heavy work in background ───────────────────────────────────────────────────
        // Launching N JVM processes + polling health can take several seconds.
        // The HTTP handler has already returned; UI will receive progress via WebSocket.
        val job = scope.launch {
            try {
                // Signal UI: environment itself is "starting"
                aggregator.processEvent(
                    AgentEventDto.AgentStarted("env", runId, gameId, -1, 8080)
                )

                // Launch agent processes (ProcessBuilder × N) and wait for all to be healthy
                val agentPortMap = processManager.launchAgents(agentIds)
                val agentUrls = agentIds.map { id -> "http://localhost:${agentPortMap[id]!!}" }

                // Initialise each agent and notify UI
                agentIds.forEachIndexed { chainIndex, agentId ->
                    val col = orderedCols[chainIndex]
                    val agentUrl = agentUrls[chainIndex]
                    val prevUrl = if (chainIndex > 0) agentUrls[chainIndex - 1] else null
                    val nextUrl = if (chainIndex < agentIds.size - 1) agentUrls[chainIndex + 1] else null

                    processManager.initAgent(
                        agentUrl,
                        AgentInitConfig(
                            agentId = agentId,
                            agentNumber = chainIndex + 1,
                            col = col,
                            boardSize = boardSize,
                            gameId = gameId,
                            runId = runId,
                            fixedRow = pinnedRowsByColumn[col],
                            priority = columnPriorities[col] ?: (col + 1),
                            prevAgentUrl = prevUrl,
                            nextAgentUrl = nextUrl,
                            environmentUrl = environmentBaseUrl,
                            animationDelayMs = animationDelayMs,
                            cellStates = cellStates
                        )
                    )

                    aggregator.processEvent(
                        AgentEventDto.AgentStarted(agentId, runId, gameId, col, agentPortMap[agentId]!!)
                    )
                }

                // Kick off the chain. agent[0].startSearch() returns almost immediately
                // (202 Accepted); the actual search runs inside the agent's own scope.
                processManager.startChain(
                    agentUrls[0],
                    StartChainMessage(gameId = gameId, runId = runId)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("[Environment] Error starting game: ${e.message}")
                isRunning.set(false)
            }
        }
        searchJob.set(job)

        return Pair(gameId, runId)
    }

    /**
     * Stop the current game run gracefully.
     */
    suspend fun stopCurrentRun() {
        if (!isRunning.get() && currentRunId.isEmpty()) return

        println("[Environment] Stopping current run: $currentRunId")
        searchJob.get()?.cancel()
        isRunning.set(false)

        try { repository.completeGameRun(currentRunId, "stopped", aggregator.getSolutions().size) } catch (_: Exception) {}

        aggregator.stopRun()
        processManager.stopAllAgents()
    }

    /**
     * Reset board for given boardSize: clear DB states to defaults.
     */
    suspend fun resetBoard(boardSize: Int) {
        stopCurrentRun()
        columnPriorities.clear()
        pinnedRowsByColumn.clear()
        repository.resetBoardStates(boardSize)
    }

    /**
     * Handle search completion (called when aggregator receives SearchCompleted).
     * Persist final state to DB.
     */
    suspend fun onSearchCompleted(totalSolutions: Int) {
        isRunning.set(false)
        try {
            repository.completeGameRun(currentRunId, "completed", totalSolutions)
        } catch (_: Exception) {}
    }

    fun getSnapshot(): GameSnapshotDto = aggregator.getSnapshot()

    fun getCurrentGameId(): String = currentGameId
    fun getCurrentRunId(): String = currentRunId
    fun isSearchRunning(): Boolean = isRunning.get()

    /**
     * Compute agent interaction order from priorities and pinned state.
     * Mirrors GameViewModel.interactionOrder:
     *   - Pinned columns first, sorted by priority then col index
     *   - Unpinned columns after, sorted by priority then col index
     */
    private fun computeInteractionOrder(boardSize: Int): List<Int> {
        val allCols = (0 until boardSize).toList()
        val comparator = compareBy<Int>(
            { columnPriorities[it] ?: (it + 1) },
            { it }
        )
        val pinned = allCols.filter { pinnedRowsByColumn.containsKey(it) }.sortedWith(comparator)
        val unpinned = allCols.filterNot { pinnedRowsByColumn.containsKey(it) }.sortedWith(comparator)
        return pinned + unpinned
    }
}
