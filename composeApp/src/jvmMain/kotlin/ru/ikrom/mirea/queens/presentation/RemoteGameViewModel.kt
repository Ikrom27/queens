package ru.ikrom.mirea.queens.presentation

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import ru.ikrom.mirea.queens.client.EnvironmentHttpClient
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.domain.RepositoryInMemory
import ru.ikrom.mirea.queens.domain.QueenPriorityManager
import ru.ikrom.mirea.queens.protocol.*
import ru.ikrom.mirea.queens.ui.enums.AnimationSpeed
import ru.ikrom.mirea.queens.ui.states.BoardState
import java.util.concurrent.CopyOnWriteArrayList

/**
 * JVM-only ViewModel that drives UI state from the EnvironmentService.
 *
 * Record-and-Replay model
 * ────────────────────────
 * Agents run at full speed and produce a causal MoveRecord history.
 * The environment streams MoveQueued events via WebSocket.
 * This ViewModel queues those moves and replays them through an independent
 * animation coroutine that honours play/pause and speed changes.
 *
 * On (re)connect the environment sends a HistorySnapshot so the UI jumps
 * straight to the current board state — no full replay from position 0.
 *
 * Control buttons:
 *   ↻  startGame       — launch new distributed search on environment
 *   ▶/⏸  togglePlayPause — pause/resume animation playback
 *   🐢/🚶/🐇  setAnimationSpeed — live speed change
 *   🔄  reset          — stop agents, clear everything
 */
class RemoteGameViewModel(
    private val environmentUrl: String = "http://localhost:8080"
) : GameViewModel(RepositoryInMemory()) {

    private val client = EnvironmentHttpClient(environmentUrl, viewModelScope)

    private var currentGameId: String = ""
    private var currentRunId: String = ""
    private var isSearchDone = false
    private var solutionCounter = 0

    // Thread-safe ordered history received from the environment
    private val moveHistory = CopyOnWriteArrayList<MoveRecord>()

    // Current position in moveHistory that the animation loop is reading
    private var playbackPosition = 0

    private var animationJob: Job? = null

    init {
        client.connect()
        client.events
            .onEach { event -> handleUiEvent(event) }
            .launchIn(viewModelScope)

        startAnimationLoop()
    }

    // ─── Animation loop ───────────────────────────────────────────────────────

    private fun startAnimationLoop() {
        animationJob?.cancel()
        animationJob = viewModelScope.launch {
            while (isActive) {
                if (!isPlaying) {
                    delay(50)
                    continue
                }

                if (playbackPosition >= moveHistory.size) {
                    if (isSearchDone) {
                        // Caught up with completed search — stop playing
                        _isPlaying.value = false
                    }
                    delay(50)   // wait for more moves or user to act
                    continue
                }

                val move = moveHistory[playbackPosition++]
                applyMoveToBoard(move)

                val delayMs = when (move.moveType) {
                    "try"       -> animationSpeedValue.delayMs
                    "backtrack" -> animationSpeedValue.delayMs / 2
                    "solution"  -> animationSpeedValue.delayMs * 3L
                    "done"      -> { _isPlaying.value = false; 0L }
                    else        -> animationSpeedValue.delayMs
                }
                if (delayMs > 0) delay(delayMs)
            }
        }
    }

    // ─── Board state application ──────────────────────────────────────────────

    private fun applyMoveToBoard(move: MoveRecord) {
        val repo = RepositoryInMemory()
        val queens = move.placedQueens.map { pos ->
            QueenPriorityManager.createQueen(
                agentNumber = pos.agentNumber,
                row = pos.row,
                col = pos.col,
                prevQueen = null,
                repository = repo
            )
        }

        val currentQueenAgent = when (move.moveType) {
            "try"  -> queens.firstOrNull { it.col == move.col }
            else   -> null
        }
        val attackingQueenAgent = move.attackingCol?.let { ac -> queens.firstOrNull { it.col == ac } }

        boardState = boardState.copy(
            queens = queens,
            currentQueen = currentQueenAgent,
            attackingQueen = attackingQueenAgent
        )

        if (move.moveType == "solution") {
            solutionCounter++
            solutions = solutions + listOf(Triple(queens, boardState.boardSize, move.totalCost ?: 0))
        }

        if (queens.isNotEmpty()) createdAgents = queens
    }

    // ─── Override lifecycle commands ──────────────────────────────────────────

    override fun startGame(boardSize: Int) {
        viewModelScope.launch {
            // Clear history and reset animation
            moveHistory.clear()
            playbackPosition = 0
            isSearchDone = false
            solutionCounter = 0
            solutions = emptyList()
            selectedSolution = null
            showSolutionDialog = false
            isGameStarted = true
            // Clear IDs so incoming events are accepted even before HTTP response
            currentGameId = ""
            currentRunId = ""

            boardState = boardState.copy(
                queens = emptyList(),
                boardSize = boardSize,
                currentQueen = null,
                attackingQueen = null
            )

            val response = client.startGame(boardSize, animationSpeedValue.delayMs) ?: return@launch
            currentGameId = response.gameId
            currentRunId = response.runId

            // Begin animation — moves will start arriving via WebSocket shortly
            _isPlaying.value = true
        }
    }

    /** Toggle animation playback. Works at any time, even mid-search. */
    override fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    /**
     * Replay the current move history from the beginning without re-running agents.
     * Useful after the search has finished to review the path taken.
     */
    fun replayFromStart() {
        playbackPosition = 0
        boardState = boardState.copy(
            queens = emptyList(),
            currentQueen = null,
            attackingQueen = null
        )
        solutions = emptyList()
        solutionCounter = 0
        _isPlaying.value = true
    }

    override fun setCellState(color: AgentColor, cost: Int, priority: Int, pinQueenAtCell: Boolean) {
        selectedCellForColor?.let { (row, col) ->
            columnPriorities = columnPriorities + (col to priority)
            pinnedRowsByColumn = if (pinQueenAtCell) {
                pinnedRowsByColumn + (col to row)
            } else {
                pinnedRowsByColumn - col
            }
            boardState = boardState.updateCellState(row, col, color, cost)
            viewModelScope.launch {
                client.updateConfig(row, col, color.name, cost, priority, pinQueenAtCell, boardState.boardSize)
            }
        }
        showColorSelectionDialog = false
        selectedCellForColor = null
    }

    override fun reset() {
        viewModelScope.launch {
            client.reset(boardState.boardSize)
            moveHistory.clear()
            playbackPosition = 0
            isSearchDone = false
            solutionCounter = 0
            currentGameId = ""
            currentRunId = ""
            solutions = emptyList()
            selectedSolution = null
            isGameStarted = false
            _isPlaying.value = false
            columnPriorities = emptyMap()
            pinnedRowsByColumn = emptyMap()

            boardState = BoardState(
                queens = emptyList(),
                queenStates = emptyMap(),
                cellCosts = emptyMap(),
                currentQueen = null,
                attackingQueen = null,
                boardSize = DEFAULT_BOARD_SIZE
            )
        }
    }

    // ─── WebSocket event handling ─────────────────────────────────────────────

    private fun handleUiEvent(event: UiEventDto) {
        when (event) {
            is UiEventDto.MoveQueued -> {
                if (!validateContext(event.gameId, event.runId)) return
                moveHistory.add(event.move)
            }

            is UiEventDto.HistorySnapshot -> {
                applyHistorySnapshot(event)
            }

            is UiEventDto.SearchCompleted -> {
                if (validateContext(event.gameId, event.runId)) {
                    isSearchDone = true
                }
            }

            is UiEventDto.GameStarted -> {
                currentGameId = event.gameId
                currentRunId = event.runId
                isGameStarted = true
            }

            is UiEventDto.GameStopped -> {
                isGameStarted = false
                _isPlaying.value = false
            }

            is UiEventDto.AgentLifecycleChanged -> { /* optional: update createdAgents */ }
            is UiEventDto.SnapshotUpdate       -> { /* legacy — ignored */ }
        }
    }

    private fun validateContext(gameId: String, runId: String): Boolean {
        if (currentGameId.isEmpty()) return true
        return gameId == currentGameId && runId == currentRunId
    }

    /**
     * Called when the WebSocket connects (or reconnects). Delivers all moves
     * accumulated in the environment so far.
     *
     * The UI must show the CURRENT environment state, NOT replay from the
     * beginning. To achieve this:
     *   1. Merge moves into local history.
     *   2. Jump playbackPosition to the end so the animation loop starts from NOW.
     *   3. Reconstruct the current board from the last move's placedQueens.
     *   4. Auto-resume animation only if search is still running (to show live moves).
     */
    private fun applyHistorySnapshot(snapshot: UiEventDto.HistorySnapshot) {
        if (snapshot.boardSize <= 0) return

        if (snapshot.gameId.isNotEmpty()) {
            currentGameId = snapshot.gameId
            currentRunId = snapshot.runId
        }

        // Cell colours / costs
        val qStates = snapshot.cellStates.associate { Pair(it.row, it.col) to AgentColor.valueOf(it.color) }
        val costs   = snapshot.cellStates.associate { Pair(it.row, it.col) to it.cost }

        // Merge: only add moves we don't already have
        val existingCount = moveHistory.size
        if (snapshot.moves.size > existingCount) {
            moveHistory.addAll(snapshot.moves.drop(existingCount))
        }

        // ── Jump to end: show current state immediately ────────────────────
        // Setting playbackPosition = history.size means the animation loop starts
        // from HERE (not from the beginning). New moves that arrive afterwards
        // are shown one-by-one at animation speed.
        playbackPosition = moveHistory.size

        // Reconstruct board from the last move in history
        val repo = RepositoryInMemory()
        val lastQueens: List<QueenPositionDto> = moveHistory.lastOrNull()?.placedQueens ?: emptyList()
        val agents = lastQueens.map { pos ->
            QueenPriorityManager.createQueen(pos.agentNumber, pos.row, pos.col, null, repo)
        }
        boardState = BoardState(
            queens = agents,
            queenStates = qStates,
            cellCosts = costs,
            currentQueen = null,
            attackingQueen = null,
            boardSize = snapshot.boardSize
        )

        // Solutions from snapshot (don't re-derive from move history)
        if (snapshot.solutions.isNotEmpty()) {
            solutions = snapshot.solutions.map { sol ->
                val sq = sol.queens.map { pos ->
                    QueenPriorityManager.createQueen(pos.agentNumber, pos.row, pos.col, null, repo)
                }
                Triple(sq, sol.boardSize, sol.totalCost)
            }
            solutionCounter = solutions.size
        }

        isSearchDone = snapshot.isSearchDone
        isGameStarted = moveHistory.isNotEmpty() || snapshot.isSearchDone

        // Resume animation only if search is still in progress so the user
        // sees new moves as they arrive without having to press ▶.
        if (!snapshot.isSearchDone && isGameStarted) {
            _isPlaying.value = true
        }
    }

    public override fun onCleared() {
        animationJob?.cancel()
        client.close()
        super.onCleared()
    }
}
