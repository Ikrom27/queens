package ru.ikrom.mirea.queens.ui.states

import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor

data class BoardState(
    val queens: List<Agent>,
    val queenStates: Map<Pair<Int, Int>, AgentColor> = emptyMap(), // (row, col) -> color
    val cellCosts: Map<Pair<Int, Int>, Int> = emptyMap(), // (row, col) -> cost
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
     * Получает стоимость клетки по координатам.
     * Если стоимость не задана, возвращает 1 по умолчанию.
     */
    fun getCellCost(row: Int, col: Int): Int {
        return cellCosts[Pair(row, col)] ?: 1
    }
    
    /**
     * Обновляет цвет и стоимость клетки.
     */
    fun updateCellState(row: Int, col: Int, color: AgentColor, cost: Int = 1): BoardState {
        val newStates = queenStates.toMutableMap()
        val newCosts = cellCosts.toMutableMap()
        newStates[Pair(row, col)] = color
        newCosts[Pair(row, col)] = cost
        return copy(queenStates = newStates, cellCosts = newCosts)
    }
}
