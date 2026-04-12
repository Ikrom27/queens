package ru.ikrom.mirea.queens.domain

/**
 * Repository interface for managing agent cell states.
 * Allows dependency injection of different implementations (JVM with PostgreSQL, in-memory, etc.).
 */
interface IRepository {
    
    suspend fun getCellColor(row: Int, col: Int, boardSize: Int): AgentColor
    
    suspend fun getCellCost(row: Int, col: Int, boardSize: Int): Int
    
    suspend fun saveCellState(
        agentNumber: Int,
        row: Int,
        col: Int,
        color: AgentColor,
        cost: Int,
        boardSize: Int
    )
    
    suspend fun initializeBoardStates(boardSize: Int)
    
    suspend fun getAllStates(boardSize: Int): Map<Pair<Int, Int>, Pair<AgentColor, Int>>
    
    suspend fun resetBoardStates(boardSize: Int)
}
