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
import ru.ikrom.mirea.queens.ui.enums.AnimationSpeed
import ru.ikrom.mirea.queens.ui.states.BoardState
import kotlin.collections.emptyList

/**
 * ViewModel хранит всё состояние игры и управляет бизнес-логикой.
 * UI-слой только читает состояние и вызывает методы.
 *
 * Использует [viewModelScope] из lifecycle-viewmodel-compose (KMP-совместимый).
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

    // ── Агенты в порядке расстановки (после onAgentsCreated) ────────────────
    var createdAgents by mutableStateOf(listOf<Int>())

    // ── Управление воспроизведением ──────────────────────────────────────────
    /**
     * Используем MutableState напрямую, чтобы корутина видела актуальное значение
     * через [_isPlaying].value без захвата snapshot.
     */
    private val _isPlaying = mutableStateOf(false)
    val isPlaying: Boolean get() = _isPlaying.value

    var animationSpeedValue by mutableStateOf(AnimationSpeed.MEDIUM)

    var isGameStarted by mutableStateOf(false)

    // ────────────────────────────────────────────────────────────────────────
    // Публичные методы
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Запускает новую игру с заданными параметрами.
     *
     * @param boardSize размер доски (1–[MAX_BOARD_SIZE])
     * @param agentsByPriority номера агентов в порядке убывания приоритета
     */
    fun startGame(boardSize: Int, agentsByPriority: List<Int>) {
        val size = boardSize.coerceIn(1, MAX_BOARD_SIZE)

        // Сброс состояния перед новой игрой
        solutions = emptyList()
        selectedSolution = null
        showSolutionDialog = false
        createdAgents = emptyList()
        boardState = BoardState(emptyList(), null, null, size)
        _isPlaying.value = false
        isGameStarted = true

        viewModelScope.launch {
            _isPlaying.value = true
            withContext(Dispatchers.Default) {
                game.start(
                    boardSize = size,
                    agentsByPriority = agentsByPriority,
                    onAgentsCreated = { agents ->
                        createdAgents = agents
                    },
                    onSolutionFound = { queens ->
                        solutions = solutions + listOf(Pair(queens, size))
                    },
                    onBoardUpdate = { state ->
                        boardState = state
                        // Пауза: опрашиваем флаг пока не возобновится воспроизведение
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

    // ────────────────────────────────────────────────────────────────────────
    // Константы
    // ────────────────────────────────────────────────────────────────────────

    companion object {
        const val DEFAULT_BOARD_SIZE = 8
        const val MAX_BOARD_SIZE = 20
        private const val PAUSE_POLL_INTERVAL_MS = 50L
    }
}
