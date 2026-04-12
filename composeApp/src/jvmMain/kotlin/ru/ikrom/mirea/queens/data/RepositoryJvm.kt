package ru.ikrom.mirea.queens.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.domain.IRepository

/**
 * JVM-специфичная реализация IRepository с использованием PostgreSQL.
 */
class RepositoryJvm : IRepository {
    
    override suspend fun getCellColor(row: Int, col: Int, boardSize: Int): AgentColor = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            val query = """
                SELECT color FROM agent_states 
                WHERE row_position = ? AND col_position = ? AND board_size = ?
                LIMIT 1
            """.trimIndent()
            
            connection.prepareStatement(query).use { statement ->
                statement.setInt(1, row)
                statement.setInt(2, col)
                statement.setInt(3, boardSize)
                
                val resultSet = statement.executeQuery()
                if (resultSet.next()) {
                    val colorString = resultSet.getString("color")
                    when (colorString.uppercase()) {
                        "RED" -> AgentColor.RED
                        "GREEN" -> AgentColor.GREEN
                        "BLUE" -> AgentColor.BLUE
                        else -> AgentColor.RED
                    }
                } else {
                    AgentColor.RED
                }
            }
        } catch (e: Exception) {
            println("❌ Ошибка при получении цвета клетки ($row, $col): ${e.message}")
            AgentColor.RED
        }
    }
    
    override suspend fun getCellCost(row: Int, col: Int, boardSize: Int): Int = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            val query = """
                SELECT cost FROM agent_states 
                WHERE row_position = ? AND col_position = ? AND board_size = ?
                LIMIT 1
            """.trimIndent()
            
            connection.prepareStatement(query).use { statement ->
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
            println("❌ Ошибка при получении стоимости клетки ($row, $col): ${e.message}")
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
            val query = """
                INSERT INTO agent_states (agent_number, row_position, col_position, color, cost, board_size)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (agent_number, row_position, col_position, board_size)
                DO UPDATE SET color = EXCLUDED.color, cost = EXCLUDED.cost, updated_at = CURRENT_TIMESTAMP
            """.trimIndent()
            
            connection.prepareStatement(query).use { statement ->
                statement.setInt(1, agentNumber)
                statement.setInt(2, row)
                statement.setInt(3, col)
                statement.setString(4, color.name)
                statement.setInt(5, cost)
                statement.setInt(6, boardSize)
                
                statement.executeUpdate()
                println("✅ Состояние клетки ($row, $col) сохранено: цвет=$color, стоимость=$cost")
            }
        } catch (e: Exception) {
            println("❌ Ошибка при сохранении состояния клетки ($row, $col): ${e.message}")
        }
    }
    
    override suspend fun initializeBoardStates(boardSize: Int) = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            
            // Проверяем, есть ли уже данные для этого размера доски
            val checkQuery = "SELECT COUNT(*) FROM agent_states WHERE board_size = ?"
            connection.prepareStatement(checkQuery).use { statement ->
                statement.setInt(1, boardSize)
                val resultSet = statement.executeQuery()
                if (resultSet.next() && resultSet.getInt(1) > 0) {
                    println("ℹ️ Состояния для доски $boardSize уже инициализированы")
                    return@withContext
                }
            }
            
            // Создаем состояния для всех клеток
            val insertQuery = """
                INSERT INTO agent_states (agent_number, row_position, col_position, color, cost, board_size)
                VALUES (?, ?, ?, ?, ?, ?)
            """.trimIndent()
            
            connection.prepareStatement(insertQuery).use { statement ->
                var agentNumber = 1
                for (row in 0 until boardSize) {
                    for (col in 0 until boardSize) {
                        // По умолчанию все клетки красного цвета и стоимостью 1
                        val color = AgentColor.RED
                        val cost = 1
                        
                        statement.setInt(1, agentNumber)
                        statement.setInt(2, row)
                        statement.setInt(3, col)
                        statement.setString(4, color.name)
                        statement.setInt(5, cost)
                        statement.setInt(6, boardSize)
                        
                        statement.addBatch()
                        agentNumber++
                    }
                }
                statement.executeBatch()
                println("✅ Инициализированы состояния для доски $boardSize ($agentNumber клеток)")
            }
        } catch (e: Exception) {
            println("❌ Ошибка при инициализации состояний доски: ${e.message}")
        }
    }
    
    override suspend fun getAllStates(boardSize: Int): Map<Pair<Int, Int>, Pair<AgentColor, Int>> = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            val query = """
                SELECT row_position, col_position, color, cost 
                FROM agent_states 
                WHERE board_size = ?
            """.trimIndent()
            
            connection.prepareStatement(query).use { statement ->
                statement.setInt(1, boardSize)
                
                val resultSet = statement.executeQuery()
                val result = mutableMapOf<Pair<Int, Int>, Pair<AgentColor, Int>>()
                
                while (resultSet.next()) {
                    val row = resultSet.getInt("row_position")
                    val col = resultSet.getInt("col_position")
                    val colorString = resultSet.getString("color")
                    val cost = resultSet.getInt("cost")
                    
                    val color = when (colorString.uppercase()) {
                        "RED" -> AgentColor.RED
                        "GREEN" -> AgentColor.GREEN
                        "BLUE" -> AgentColor.BLUE
                        else -> AgentColor.RED
                    }
                    
                    result[Pair(row, col)] = Pair(color, cost)
                }
                
                result
            }
        } catch (e: Exception) {
            println("❌ Ошибка при получении всех состояний: ${e.message}")
            emptyMap()
        }
    }
    
    override suspend fun resetBoardStates(boardSize: Int) = withContext(Dispatchers.IO) {
        try {
            val connection = DatabaseConnection.getConnection()
            
            // Удаляем все состояния для заданного размера доски
            val deleteQuery = "DELETE FROM agent_states WHERE board_size = ?"
            connection.prepareStatement(deleteQuery).use { statement ->
                statement.setInt(1, boardSize)
                val deletedRows = statement.executeUpdate()
                println("🗑️ Удалено $deletedRows состояний для доски $boardSize")
            }
            
            // Создаем новые состояния с дефолтными значениями (красный цвет, стоимость 1)
            val insertQuery = """
                INSERT INTO agent_states (agent_number, row_position, col_position, color, cost, board_size)
                VALUES (?, ?, ?, ?, ?, ?)
            """.trimIndent()
            
            connection.prepareStatement(insertQuery).use { statement ->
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
                println("✅ Сброшены состояния для доски $boardSize ($agentNumber клеток)")
            }
        } catch (e: Exception) {
            println("❌ Ошибка при сбросе состояний доски: ${e.message}")
        }
    }
}
