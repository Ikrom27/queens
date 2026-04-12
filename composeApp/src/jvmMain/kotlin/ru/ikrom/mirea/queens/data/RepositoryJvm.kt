package ru.ikrom.mirea.queens.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.domain.IRepository

/**
 * JVM-specific implementation of IRepository using PostgreSQL.
 */
class RepositoryJvm : IRepository {
    
    override suspend fun getCellColor(row: Int, col: Int, boardSize: Int): AgentColor = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            connection.prepareStatement(SqlQueries.GET_CELL_COLOR).use { statement ->
                statement.setInt(1, row)
                statement.setInt(2, col)
                statement.setInt(3, boardSize)
                
                val resultSet = statement.executeQuery()
                if (resultSet.next()) {
                    parseAgentColor(resultSet.getString("color"))
                } else {
                    AgentColor.RED
                }
            }
        } catch (e: Exception) {
            println("❌ Error getting cell color ($row, $col): ${e.message}")
            AgentColor.RED
        }
    }
    
    override suspend fun getCellCost(row: Int, col: Int, boardSize: Int): Int = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            connection.prepareStatement(SqlQueries.GET_CELL_COST).use { statement ->
                statement.setInt(1, row)
                statement.setInt(2, col)
                statement.setInt(3, boardSize)
                
                val resultSet = statement.executeQuery()
                if (resultSet.next()) {
                    resultSet.getInt("cost")
                } else {
                    1
                }
            }
        } catch (e: Exception) {
            println("❌ Error getting cell cost ($row, $col): ${e.message}")
            1
        }
    }
    
    override suspend fun saveCellState(
        agentNumber: Int,
        row: Int,
        col: Int,
        color: AgentColor,
        cost: Int,
        boardSize: Int
    ) = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            connection.prepareStatement(SqlQueries.SAVE_CELL_STATE).use { statement ->
                statement.setInt(1, agentNumber)
                statement.setInt(2, row)
                statement.setInt(3, col)
                statement.setString(4, color.name)
                statement.setInt(5, cost)
                statement.setInt(6, boardSize)
                
                statement.executeUpdate()
            }
        } catch (e: Exception) {
            println("❌ Error saving cell state ($row, $col): ${e.message}")
        }
        Unit
    }
    
    override suspend fun initializeBoardStates(boardSize: Int) = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            
            // Check if states already exist
            connection.prepareStatement(SqlQueries.CHECK_BOARD_STATES).use { statement ->
                statement.setInt(1, boardSize)
                val resultSet = statement.executeQuery()
                if (resultSet.next() && resultSet.getInt(1) > 0) {
                    println("ℹ️ Board states for size $boardSize already initialized")
                    return@withContext
                }
            }
            
            // Create default states (red color, cost 1)
            connection.prepareStatement(SqlQueries.SAVE_CELL_STATE).use { statement ->
                var agentNumber = 1
                for (row in 0 until boardSize) {
                    for (col in 0 until boardSize) {
                        statement.setInt(1, agentNumber)
                        statement.setInt(2, row)
                        statement.setInt(3, col)
                        statement.setString(4, AgentColor.RED.name)
                        statement.setInt(5, 1)
                        statement.setInt(6, boardSize)
                        
                        statement.addBatch()
                        agentNumber++
                    }
                }
                statement.executeBatch()
                println("✅ Initialized board states for size $boardSize ($agentNumber cells)")
            }
        } catch (e: Exception) {
            println("❌ Error initializing board states: ${e.message}")
        }
    }
    
    override suspend fun getAllStates(boardSize: Int): Map<Pair<Int, Int>, Pair<AgentColor, Int>> = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            connection.prepareStatement(SqlQueries.GET_ALL_STATES).use { statement ->
                statement.setInt(1, boardSize)
                
                val resultSet = statement.executeQuery()
                val result = mutableMapOf<Pair<Int, Int>, Pair<AgentColor, Int>>()
                
                while (resultSet.next()) {
                    val row = resultSet.getInt("row_position")
                    val col = resultSet.getInt("col_position")
                    val colorString = resultSet.getString("color")
                    val cost = resultSet.getInt("cost")
                    
                    val color = parseAgentColor(colorString)
                    result[Pair(row, col)] = Pair(color, cost)
                }
                
                result
            }
        } catch (e: Exception) {
            println("❌ Error getting all states: ${e.message}")
            emptyMap()
        }
    }
    
    override suspend fun resetBoardStates(boardSize: Int) = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            
            // Delete existing states
            connection.prepareStatement(SqlQueries.DELETE_BOARD_STATES).use { statement ->
                statement.setInt(1, boardSize)
                val deletedRows = statement.executeUpdate()
                println("🗑️ Deleted $deletedRows states for board size $boardSize")
            }
            
            // Create default states (red color, cost 1)
            connection.prepareStatement(SqlQueries.SAVE_CELL_STATE).use { statement ->
                var agentNumber = 1
                for (row in 0 until boardSize) {
                    for (col in 0 until boardSize) {
                        statement.setInt(1, agentNumber)
                        statement.setInt(2, row)
                        statement.setInt(3, col)
                        statement.setString(4, AgentColor.RED.name)
                        statement.setInt(5, 1)
                        statement.setInt(6, boardSize)
                        
                        statement.addBatch()
                        agentNumber++
                    }
                }
                statement.executeBatch()
                println("✅ Reset board states for size $boardSize ($agentNumber cells)")
            }
        } catch (e: Exception) {
            println("❌ Error resetting board states: ${e.message}")
        }
    }
    
    private fun parseAgentColor(colorString: String): AgentColor {
        return when (colorString.uppercase()) {
            "RED" -> AgentColor.RED
            "GREEN" -> AgentColor.GREEN
            "BLUE" -> AgentColor.BLUE
            else -> AgentColor.RED
        }
    }
}
