package ru.ikrom.mirea.queens.domain

/**
 * In-memory реализация IRepository для использования по умолчанию.
 * Хранит состояния в памяти без персистентности.
 */
class RepositoryInMemory : IRepository {
    
    private val states = mutableMapOf<Pair<Int, Int>, Pair<AgentColor, Int>>()
    
    override suspend fun getCellColor(row: Int, col: Int, boardSize: Int): AgentColor {
        return states[Pair(row, col)]?.first ?: AgentColor.RED
    }
    
    override suspend fun getCellCost(row: Int, col: Int, boardSize: Int): Int {
        return states[Pair(row, col)]?.second ?: 1
    }
    
    override suspend fun saveCellState(
        agentNumber: Int,
        row: Int,
        col: Int,
        color: AgentColor,
        cost: Int,
        boardSize: Int
    ) {
        states[Pair(row, col)] = Pair(color, cost)
    }
    
    override suspend fun initializeBoardStates(boardSize: Int) {
        // Инициализируем состояния, если они еще не созданы
        if (states.isEmpty()) {
            for (row in 0 until boardSize) {
                for (col in 0 until boardSize) {
                    // По умолчанию все клетки красного цвета и стоимостью 1
                    states[Pair(row, col)] = Pair(AgentColor.RED, 1)
                }
            }
        }
    }
    
    override suspend fun getAllStates(boardSize: Int): Map<Pair<Int, Int>, Pair<AgentColor, Int>> {
        return states.filterKeys { (row, col) -> row < boardSize && col < boardSize }
    }
    
    override suspend fun resetBoardStates(boardSize: Int) {
        // Удаляем все состояния для заданного размера доски
        states.keys.removeIf { (row, col) -> row < boardSize && col < boardSize }
        
        // Инициализируем заново с дефолтными значениями (красный цвет, стоимость 1)
        for (row in 0 until boardSize) {
            for (col in 0 until boardSize) {
                states[Pair(row, col)] = Pair(AgentColor.RED, 1)
            }
        }
    }
}
