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
import ru.ikrom.mirea.queens.domain.Game
import ru.ikrom.mirea.queens.domain.QueenPriorityManager
import ru.ikrom.mirea.queens.ui.enums.AnimationSpeed
import ru.ikrom.mirea.queens.ui.states.BoardState

/**
 * ViewModel хранит всё состояние игры и управляет бизнес-логикой.
 * UI-слой только читает состояние и вызывает методы.
 */
class GameViewModel : ViewModel() {

    private val game = Game()

    // ── Состояние доски ──────────────────────────────────────────────────────
    var boardState by mutableStateOf(BoardState(emptyList(), null, null, DEFAULT_BOARD_SIZE))

    // ── Найденные решения: пара (список агентов, размер доски) ───────────────
    var solutions by mutableStateOf(listOf<Pair<List<Agent>, Int>>())

    // ── Выбранное решение для диалога ────────────────────────────────────────
    var selectedSolution by mutableStateOf<Pair<List<Agent>, Int>?>(null)

    var showSolutionDialog by mutableStateOf(false)

    /**
     * Агенты, созданные до начала игры (все на строке 0, столбцы фиксированы).
     * Во время игры только меняется [Agent.row] и [Agent.prevQueen] — новые объекты не создаются.
     */
    var createdAgents by mutableStateOf(listOf<Agent>())

    // ── Управление воспроизведением ──────────────────────────────────────────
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
     * @param agentsByPriority номера агентов в порядке убывания приоритета
     *   (первый элемент → столбец 0). Если список пуст или не совпадает по
     *   размеру, используются номера 1..N.
     */
    fun startGame(boardSize: Int, agentsByPriority: List<Int>) {
        val size = boardSize.coerceIn(1, MAX_BOARD_SIZE)

        // Формируем список номеров агентов по приоритету
        val priorityList = if (agentsByPriority.size == size) {
            agentsByPriority
        } else {
            (1..size).toList()
        }

        // Создаём агентов ОДИН РАЗ: строка 0, столбец = индекс в priorityList, prevQueen = null
        val agents = priorityList.mapIndexed { col, agentNumber ->
            QueenPriorityManager.createQueen(
                agentNumber = agentNumber,
                row = 0,
                col = col,
                prevQueen = null
            )
        }

        // Сброс состояния
        solutions = emptyList()
        selectedSolution = null
        showSolutionDialog = false
        createdAgents = agents
        boardState = BoardState(agents, null, null, size)
        _isPlaying.value = false
        isGameStarted = true

        viewModelScope.launch {
            _isPlaying.value = true
            withContext(Dispatchers.Default) {
                game.start(
                    agents = agents,
                    onAgentsCreated = { /* агенты уже отображены в начальном boardState */ },
                    onSolutionFound = { queens ->
                        solutions = solutions + listOf(Pair(queens, size))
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

    /** Открывает диалог с выбранным решением */
    fun selectSolution(solution: Pair<List<Agent>, Int>) {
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
