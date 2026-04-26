package ru.ikrom.mirea.queens.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.domain.IRepository

class RepositoryJvm : IRepository {

    override suspend fun getCellColor(row: Int, col: Int, boardSize: Int): AgentColor =
        withContext(Dispatchers.IO) {
            try {
                val connection = DatabaseConnection.getConnection()
                connection.prepareStatement(SqlQueries.GET_CELL_COLOR).use { statement ->
                    statement.setInt(1, row)
                    statement.setInt(2, col)
                    statement.setInt(3, boardSize)
                    val resultSet = statement.executeQuery()
                    if (resultSet.next()) parseAgentColor(resultSet.getString("color"))
                    else AgentColor.RED
                }
            } catch (e: Exception) {
                println("❌ Error getting cell color ($row, $col): ${e.message}")
                AgentColor.RED
            }
        }

    override suspend fun getCellCost(row: Int, col: Int, boardSize: Int): Int =
        withContext(Dispatchers.IO) {
            try {
                val connection = DatabaseConnection.getConnection()
                connection.prepareStatement(SqlQueries.GET_CELL_COST).use { statement ->
                    statement.setInt(1, row)
                    statement.setInt(2, col)
                    statement.setInt(3, boardSize)
                    val resultSet = statement.executeQuery()
                    if (resultSet.next()) resultSet.getInt("cost") else 1
                }
            } catch (e: Exception) {
                println("❌ Error getting cell cost ($row, $col): ${e.message}")
                1
            }
        }

    override suspend fun saveCellState(
        agentNumber: Int, row: Int, col: Int, color: AgentColor, cost: Int, boardSize: Int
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
            connection.prepareStatement(SqlQueries.CHECK_BOARD_STATES).use { statement ->
                statement.setInt(1, boardSize)
                val resultSet = statement.executeQuery()
                if (resultSet.next() && resultSet.getInt(1) > 0) return@withContext
            }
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
                println("✅ Initialized board states for size $boardSize")
            }
        } catch (e: Exception) {
            println("❌ Error initializing board states: ${e.message}")
        }
    }

    override suspend fun getAllStates(boardSize: Int): Map<Pair<Int, Int>, Pair<AgentColor, Int>> =
        withContext(Dispatchers.IO) {
            try {
                val connection = DatabaseConnection.getConnection()
                connection.prepareStatement(SqlQueries.GET_ALL_STATES).use { statement ->
                    statement.setInt(1, boardSize)
                    val resultSet = statement.executeQuery()
                    val result = mutableMapOf<Pair<Int, Int>, Pair<AgentColor, Int>>()
                    while (resultSet.next()) {
                        val row = resultSet.getInt("row_position")
                        val col = resultSet.getInt("col_position")
                        val color = parseAgentColor(resultSet.getString("color"))
                        val cost = resultSet.getInt("cost")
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
            connection.prepareStatement(SqlQueries.DELETE_BOARD_STATES).use { stmt ->
                stmt.setInt(1, boardSize)
                stmt.executeUpdate()
            }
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
                println("✅ Reset board states for size $boardSize")
            }
        } catch (e: Exception) {
            println("❌ Error resetting board states: ${e.message}")
        }
    }

    suspend fun saveGameRun(runId: String, gameId: String, boardSize: Int) =
        withContext(Dispatchers.IO) {
            try {
                val connection = DatabaseConnection.getConnection()
                connection.prepareStatement(SqlQueries.UPSERT_GAME_RUN).use { stmt ->
                    stmt.setString(1, runId)
                    stmt.setString(2, gameId)
                    stmt.setInt(3, boardSize)
                    stmt.executeUpdate()
                }
            } catch (e: Exception) {
                println("❌ Error saving game run: ${e.message}")
            }
        }

    suspend fun completeGameRun(runId: String, status: String, totalSolutions: Int) =
        withContext(Dispatchers.IO) {
            try {
                val connection = DatabaseConnection.getConnection()
                connection.prepareStatement(SqlQueries.COMPLETE_GAME_RUN).use { stmt ->
                    stmt.setString(1, status)
                    stmt.setInt(2, totalSolutions)
                    stmt.setString(3, runId)
                    stmt.executeUpdate()
                }
            } catch (e: Exception) {
                println("❌ Error completing game run: ${e.message}")
            }
        }

    suspend fun saveSolution(runId: String, solutionIndex: Int, queensJson: String, totalCost: Int) =
        withContext(Dispatchers.IO) {
            try {
                val connection = DatabaseConnection.getConnection()
                connection.prepareStatement(SqlQueries.SAVE_SOLUTION).use { stmt ->
                    stmt.setString(1, runId)
                    stmt.setInt(2, solutionIndex)
                    stmt.setString(3, queensJson)
                    stmt.setInt(4, totalCost)
                    stmt.executeUpdate()
                }
            } catch (e: Exception) {
                println("❌ Error saving solution: ${e.message}")
            }
        }

    private fun parseAgentColor(colorString: String): AgentColor = AgentColor.fromString(colorString)
}
