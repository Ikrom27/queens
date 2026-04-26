package ru.ikrom.mirea.queens.environment

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import ru.ikrom.mirea.queens.protocol.*
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Maintains the authoritative move history for the current game run and
 * broadcasts UiEventDto to all connected WebSocket clients.
 *
 * Move history is the single source of truth for animation.
 * The UI receives individual MoveQueued events as agents produce them,
 * and receives the full HistorySnapshot when first connecting mid-game.
 */
class GameStateAggregator {

    private val _uiEvents = MutableSharedFlow<UiEventDto>(
        extraBufferCapacity = 4096,
        replay = 0
    )
    val uiEvents: SharedFlow<UiEventDto> = _uiEvents.asSharedFlow()

    // Ordered move history — appended only, never mutated
    private val moveHistory = CopyOnWriteArrayList<MoveRecord>()

    // Solutions extracted from move history for quick access
    private val solutions = CopyOnWriteArrayList<SolutionDto>()

    // Cell configuration for this run
    private var cellStates: List<CellStateDto> = emptyList()

    @Volatile private var currentGameId: String = ""
    @Volatile private var currentRunId: String = ""
    @Volatile private var currentBoardSize: Int = 0
    @Volatile private var isRunning: Boolean = false
    @Volatile private var isCompleted: Boolean = false

    fun initRun(gameId: String, runId: String, boardSize: Int, cellStates: List<CellStateDto>) {
        this.currentGameId = gameId
        this.currentRunId = runId
        this.currentBoardSize = boardSize
        this.cellStates = cellStates
        this.moveHistory.clear()
        this.solutions.clear()
        this.isRunning = true
        this.isCompleted = false
    }

    fun stopRun() {
        isRunning = false
    }

    // ─── Move batch processing (primary path) ──────────────────────────────────

    /**
     * Receive a batch of moves from an agent, append to history and
     * broadcast each as a MoveQueued event.  Called from a Ktor handler coroutine.
     */
    suspend fun processMoves(batch: MoveBatch): Boolean {
        if (batch.runId != currentRunId || batch.gameId != currentGameId) {
            println("[Aggregator] Dropping stale move batch from ${batch.agentId} (runId=${batch.runId})")
            return false
        }
        for (move in batch.moves) {
            moveHistory.add(move)
            if (move.moveType == "solution") {
                solutions.add(SolutionDto(move.placedQueens, currentBoardSize, move.totalCost ?: 0))
            }
            _uiEvents.emit(UiEventDto.MoveQueued(
                gameId = currentGameId,
                runId = currentRunId,
                move = move,
                totalMoves = moveHistory.size
            ))
        }
        return true
    }

    // ─── Legacy event processing (lifecycle / SearchCompleted) ─────────────────

    suspend fun processEvent(event: AgentEventDto): Boolean {
        if (event.runId != currentRunId || event.gameId != currentGameId) {
            println("[Aggregator] Dropping stale event from ${event.agentId}")
            return false
        }
        when (event) {
            is AgentEventDto.SearchCompleted -> {
                isRunning = false
                isCompleted = true
                _uiEvents.emit(UiEventDto.SearchCompleted(
                    gameId = currentGameId,
                    runId = currentRunId,
                    totalSolutions = solutions.size
                ))
            }
            is AgentEventDto.AgentStarted -> {
                _uiEvents.emit(UiEventDto.AgentLifecycleChanged(
                    gameId = currentGameId,
                    runId = currentRunId,
                    agentId = event.agentId,
                    col = event.col,
                    state = "started"
                ))
            }
            is AgentEventDto.AgentError -> {
                println("[Aggregator] Agent error from ${event.agentId}: ${event.message}")
            }
            else -> { /* QueenPlaced/QueenRemoved/SolutionFound no longer used */ }
        }
        return true
    }

    // ─── Snapshot & history access ─────────────────────────────────────────────

    fun getMoveHistory(): List<MoveRecord> = moveHistory.toList()

    fun isSearchDone(): Boolean = isCompleted

    fun getSolutions(): List<SolutionDto> = solutions.toList()

    /**
     * Build a HistorySnapshot for a newly connecting WebSocket client.
     * Delivers the full move history accumulated so far.
     */
    fun buildHistorySnapshot(): UiEventDto.HistorySnapshot = UiEventDto.HistorySnapshot(
        gameId = currentGameId,
        runId = currentRunId,
        boardSize = currentBoardSize,
        cellStates = cellStates,
        moves = moveHistory.toList(),
        solutions = solutions.toList(),
        isSearchDone = isCompleted
    )

    /** Legacy snapshot — still used by /api/snapshot endpoint. */
    fun getSnapshot(): GameSnapshotDto {
        // Reconstruct current board state from last known positions in history
        val lastQueens = mutableMapOf<Int, QueenPositionDto>()
        for (move in moveHistory) {
            when (move.moveType) {
                "try", "solution" -> move.placedQueens.forEach { lastQueens[it.col] = it }
                "backtrack" -> lastQueens.remove(move.col)
            }
        }
        val queens = lastQueens.values.sortedBy { it.col }
        return GameSnapshotDto(
            gameId = currentGameId,
            runId = currentRunId,
            boardSize = currentBoardSize,
            queens = queens,
            currentQueenCol = null,
            attackingQueenCol = null,
            cellStates = cellStates,
            solutions = solutions.toList(),
            isRunning = isRunning,
            isCompleted = isCompleted
        )
    }
}
