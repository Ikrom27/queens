package ru.ikrom.mirea.queens.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.domain.Game
import ru.ikrom.mirea.queens.domain.IRepository
import ru.ikrom.mirea.queens.domain.QueenPriorityManager
import ru.ikrom.mirea.queens.domain.QueenState
import ru.ikrom.mirea.queens.domain.RepositoryInMemory
import ru.ikrom.mirea.queens.ui.enums.AnimationSpeed
import ru.ikrom.mirea.queens.ui.states.BoardState

open class GameViewModel(
    private val repository: IRepository = RepositoryInMemory()
) : ViewModel() {

    private val game = Game()
    private var gameJob: Job? = null

    var boardState by mutableStateOf(
        BoardState(
            queens = emptyList(),
            queenStates = emptyMap(),
            cellCosts = emptyMap(),
            currentQueen = null,
            attackingQueen = null,
            boardSize = DEFAULT_BOARD_SIZE
        )
    )

    init {
        viewModelScope.launch {
            val (queenStatesMap, cellCostsMap) = loadBoardStates(DEFAULT_BOARD_SIZE)
            boardState = boardState.copy(
                queenStates = queenStatesMap,
                cellCosts = cellCostsMap
            )
        }
    }

    var selectedCellForColor by mutableStateOf<Pair<Int, Int>?>(null)
    var showColorSelectionDialog by mutableStateOf(false)

    var pinnedRowsByColumn by mutableStateOf(mapOf<Int, Int>())
        protected set

    var columnPriorities by mutableStateOf(mapOf<Int, Int>())
        protected set

    fun priorityForColumn(col: Int): Int =
        columnPriorities[col] ?: (col + 1)

    var solutions by mutableStateOf(listOf<Triple<List<Agent>, Int, Int>>())

    var selectedSolution by mutableStateOf<Triple<List<Agent>, Int, Int>?>(null)
    var showSolutionDialog by mutableStateOf(false)

    var sortAscending by mutableStateOf(true)

    val sortedSolutions: List<Triple<List<Agent>, Int, Int>>
        get() = if (sortAscending) {
            solutions.sortedBy { it.third }
        } else {
            solutions.sortedByDescending { it.third }
        }

    var createdAgents by mutableStateOf(listOf<Agent>())

    fun onCellClick(row: Int, col: Int) {
        selectedCellForColor = Pair(row, col)
        showColorSelectionDialog = true
    }

    open fun setCellState(color: AgentColor, cost: Int, priority: Int, pinQueenAtCell: Boolean) {
        selectedCellForColor?.let { (row, col) ->
            columnPriorities = columnPriorities + (col to priority)
            pinnedRowsByColumn = if (pinQueenAtCell) {
                pinnedRowsByColumn + (col to row)
            } else {
                pinnedRowsByColumn - col
            }
            boardState = boardState.updateCellState(row, col, color, cost)
            viewModelScope.launch {
                val agentNumber = row * boardState.boardSize + col + 1
                repository.saveCellState(agentNumber, row, col, color, cost, boardState.boardSize)
            }
        }
        showColorSelectionDialog = false
        selectedCellForColor = null
    }

    private fun interactionOrder(agents: List<Agent>): List<Agent> {
        fun priority(agent: Agent) = priorityForColumn(agent.col)
        val byPriority = compareBy<Agent>({ priority(it) }, { it.col })
        val pinned = agents.filter { pinnedRowsByColumn.containsKey(it.col) }.sortedWith(byPriority)
        val unpinned = agents.filterNot { pinnedRowsByColumn.containsKey(it.col) }.sortedWith(byPriority)
        return pinned + unpinned
    }

    fun dismissColorSelectionDialog() {
        showColorSelectionDialog = false
        selectedCellForColor = null
    }

    private suspend fun loadBoardStates(
        boardSize: Int
    ): Pair<Map<Pair<Int, Int>, AgentColor>, Map<Pair<Int, Int>, Int>> {
        repository.initializeBoardStates(boardSize)
        val allStates = repository.getAllStates(boardSize)
        val queenStatesMap = allStates.mapValues { it.value.first }
        val cellCostsMap = allStates.mapValues { it.value.second }
        return Pair(queenStatesMap, cellCostsMap)
    }

    protected val _isPlaying = mutableStateOf(false)
    val isPlaying: Boolean get() = _isPlaying.value

    var animationSpeedValue by mutableStateOf(AnimationSpeed.MEDIUM)
    var isGameStarted by mutableStateOf(false)

    open fun startGame(boardSize: Int) {
        gameJob?.cancel()
        val size = boardSize.coerceIn(1, MAX_BOARD_SIZE)

        val agents = List(size) { i ->
            QueenPriorityManager.createQueen(
                agentNumber = i + 1,
                row = 0,
                col = i,
                prevQueen = null,
                repository = repository
            )
        }

        solutions = emptyList()
        selectedSolution = null
        showSolutionDialog = false
        createdAgents = agents
        _isPlaying.value = false
        isGameStarted = true

        viewModelScope.launch {
            val (queenStatesMap, cellCostsMap) = loadBoardStates(size)
            val orderedAgents = interactionOrder(agents)
            boardState = boardState.copy(
                queens = agents,
                boardSize = size,
                queenStates = queenStatesMap,
                cellCosts = cellCostsMap
            )

            gameJob = viewModelScope.launch {
                _isPlaying.value = true
                withContext(Dispatchers.Default) {
                    val queenStates = boardState.queenStates.map { (pos, color) ->
                        QueenState(pos.first, pos.second, color, boardState.cellCosts[pos] ?: 1)
                    }
                    game.start(
                        agents = orderedAgents,
                        queenStates = queenStates,
                        fixedRowsByColumn = pinnedRowsByColumn,
                        onAgentsCreated = { },
                        onSolutionFound = { queens, totalCost ->
                            solutions = solutions + listOf(Triple(queens, size, totalCost))
                        },
                        onBoardUpdate = { state ->
                            boardState = state
                            while (!_isPlaying.value) {
                                delay(PAUSE_POLL_INTERVAL_MS)
                            }
                            delay(animationSpeedValue.delayMs)
                        }
                    )
                }
                _isPlaying.value = false
            }
        }
    }

    open fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    fun setAnimationSpeed(speed: AnimationSpeed) {
        animationSpeedValue = speed
    }

    fun toggleSortOrder() {
        sortAscending = !sortAscending
    }

    fun selectSolution(solution: Triple<List<Agent>, Int, Int>) {
        selectedSolution = solution
        showSolutionDialog = true
    }

    fun dismissSolutionDialog() {
        showSolutionDialog = false
    }

    open fun reset() {
        viewModelScope.launch {
            gameJob?.cancel()
            val defaultBoardSize = DEFAULT_BOARD_SIZE
            repository.resetBoardStates(defaultBoardSize)

            solutions = emptyList()
            selectedSolution = null
            showSolutionDialog = false
            _isPlaying.value = false
            isGameStarted = false
            animationSpeedValue = AnimationSpeed.MEDIUM
            sortAscending = true
            pinnedRowsByColumn = emptyMap()
            columnPriorities = emptyMap()

            val agents = List(defaultBoardSize) { i ->
                QueenPriorityManager.createQueen(
                    agentNumber = i + 1,
                    row = 0,
                    col = i,
                    prevQueen = null,
                    repository = repository
                )
            }
            createdAgents = agents

            val allStates = repository.getAllStates(defaultBoardSize)
            val queenStatesMap = allStates.mapValues { it.value.first }
            val cellCostsMap = allStates.mapValues { it.value.second }

            boardState = BoardState(
                queens = emptyList(),
                queenStates = queenStatesMap,
                cellCosts = cellCostsMap,
                currentQueen = null,
                attackingQueen = null,
                boardSize = defaultBoardSize
            )
        }
    }

    companion object {
        const val DEFAULT_BOARD_SIZE = 8
        const val MAX_BOARD_SIZE = 20
        private const val PAUSE_POLL_INTERVAL_MS = 50L
    }
}
