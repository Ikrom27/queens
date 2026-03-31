package ru.ikrom.mirea.queens.ui.states

import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor

data class BoardState(
    val queens: List<Agent>,
    val queenStates: Map<Pair<Int, Int>, AgentColor> = emptyMap(), // (row, col) -> color
    val currentQueen: Agent?,
    val attackingQueen: Agent?,
    val boardSize: Int = 8,
) {
    /**
     * Получает цвет клетки по координатам.
     * Если цвет не задан, возвращает красный по умолчанию.
     */
    fun getCellColor(row: Int, col: Int): AgentColor {
        return queenStates[Pair(row, col)] ?: AgentColor.RED
    }
    
    /**
     * Обновляет цвет клетки.
     */
    fun updateCellColor(row: Int, col: Int, color: AgentColor): BoardState {
        val newStates = queenStates.toMutableMap()
        newStates[Pair(row, col)] = color
        return copy(queenStates = newStates)
    }
}
