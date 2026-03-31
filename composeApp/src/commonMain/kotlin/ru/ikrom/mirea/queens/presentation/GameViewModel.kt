package ru.ikrom.mirea.queens.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.domain.Game
import ru.ikrom.mirea.queens.domain.QueenPriorityManager
import ru.ikrom.mirea.queens.domain.QueenState
import ru.ikrom.mirea.queens.ui.enums.AnimationSpeed
import ru.ikrom.mirea.queens.ui.states.BoardState

/**
 * Хранит состояние игры и управляет бизнес-логикой.
 *
 * Решение: Triple(снимок позиций, размер доски, суммарная стоимость).
 * Сортировка решений — по стоимости, направление задаётся [sortAscending].
 */
class GameViewModel : ViewModel() {

    private val game = Game()

    // ── Состояние доски ──────────────────────────────────────────────────────
    var boardState by mutableStateOf(BoardState(emptyList(), emptyMap(), null, null, DEFAULT_BOARD_SIZE))

    // ── Управление цветами клеток ────────────────────────────────────────────
    var selectedCellForColor by mutableStateOf<Pair<Int, Int>?>(null)
    var showColorSelectionDialog by mutableStateOf(false)

    // ── Найденные решения: (агенты, размер доски, суммарная стоимость) ───────
    var solutions by mutableStateOf(listOf<Triple<List<Agent>, Int, Int>>())

    // ── Выбранное решение для диалога ────────────────────────────────────────
    var selectedSolution by mutableStateOf<Triple<List<Agent>, Int, Int>?>(null)
    var showSolutionDialog by mutableStateOf(false)

    // ── Сортировка решений ───────────────────────────────────────────────────
    /** true = по возрастанию стоимости, false = по убыванию */
    var sortAscending by mutableStateOf(true)

    val sortedSolutions: List<Triple<List<Agent>, Int, Int>>
        get() = if (sortAscending) solutions.sortedBy { it.third }
                else solutions.sortedByDescending { it.third }

    // ── Агенты, созданные до начала игры ─────────────────────────────────────
    var createdAgents by mutableStateOf(listOf<Agent>())

    // ── Управление воспроизведением ──────────────────────────────────────────

    // ── Методы для управления цветами клеток ─────────────────────────────────
    
    /**
     * Обрабатывает клик на клетку для выбора цвета
     */
    fun onCellClick(row: Int, col: Int) {
        selectedCellForColor = Pair(row, col)
        showColorSelectionDialog = true
    }
    
    /**
     * Устанавливает цвет для выбранной клетки
     */
    fun setCellColor(color: AgentColor) {
        selectedCellForColor?.let { (row, col) ->
            boardState = boardState.updateCellColor(row, col, color)
        }
        showColorSelectionDialog = false
        selectedCellForColor = null
    }
    
    /**
     * Закрывает диалог выбора цвета
     */
    fun dismissColorSelectionDialog() {
        showColorSelectionDialog = false
        selectedCellForColor = null
    }
    
    /**
     * Создает список QueenState на основе настроенных цветов клеток
     */
    private fun createQueenStates(): List<QueenState> {
        val queenStates = mutableListOf<QueenState>()
        val boardSize = boardState.boardSize
        
        for (col in 0 until boardSize) {
            for (row in 0 until boardSize) {
                val color = boardState.getCellColor(row, col)
                queenStates.add(QueenState(row, col, color))
            }
        }
        
        return queenStates
    }
    private val _isPlaying = mutableStateOf(false)
    val isPlaying: Boolean get() = _isPlaying.value

    var animationSpeedValue by mutableStateOf(AnimationSpeed.MEDIUM)
    var isGameStarted by mutableStateOf(false)

    // ────────────────────────────────────────────────────────────────────────
    // Публичные методы
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Запускает новую игру.
     *
     * @param boardSize размер доски (1–[MAX_BOARD_SIZE])
     * @param rowCosts стоимость каждой строки (индекс = номер строки 0..N-1).
     *   Если список короче boardSize, остальные строки получают стоимость 0.
     */
    fun startGame(
        boardSize: Int,
        rowCosts: List<Int>,
    ) {
        val size = boardSize.coerceIn(1, MAX_BOARD_SIZE)

        val normalizedRowCosts = List(size) { i -> rowCosts.getOrElse(i) { 0 } }

        // Создаём агентов ОДИН РАЗ: агент №(i+1), col=i, row=0, prevQueen=null
        val agents = List(size) { i ->
            QueenPriorityManager.createQueen(
                agentNumber = i + 1,
                row = 0,
                col = i,
                prevQueen = null
            )
        }

        // Создаем список QueenState на основе настроенных цветов клеток
        val queenStates = createQueenStates()

        solutions = emptyList()
        selectedSolution = null
        showSolutionDialog = false
        createdAgents = agents
        boardState = BoardState(agents, emptyMap(), null, null, size)
        _isPlaying.value = false
        isGameStarted = true

        viewModelScope.launch {
            _isPlaying.value = true
            withContext(Dispatchers.Default) {
                game.start(
                    agents = agents,
                    rowCosts = normalizedRowCosts,
                    queenStates = queenStates,
                    onAgentsCreated = { /* уже отображены в начальном boardState */ },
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

    /** Переключает паузу / воспроизведение */
    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    /** Устанавливает скорость анимации */
    fun setAnimationSpeed(speed: AnimationSpeed) {
        animationSpeedValue = speed
    }

    /** Переключает порядок сортировки решений */
    fun toggleSortOrder() {
        sortAscending = !sortAscending
    }

    /** Открывает диалог с выбранным решением */
    fun selectSolution(solution: Triple<List<Agent>, Int, Int>) {
        selectedSolution = solution
        showSolutionDialog = true
    }

    /** Закрывает диалог решения */
    fun dismissSolutionDialog() {
        showSolutionDialog = false
    }

    companion object {
        const val DEFAULT_BOARD_SIZE = 8
        const val MAX_BOARD_SIZE = 20
        private const val PAUSE_POLL_INTERVAL_MS = 50L
    }
}
