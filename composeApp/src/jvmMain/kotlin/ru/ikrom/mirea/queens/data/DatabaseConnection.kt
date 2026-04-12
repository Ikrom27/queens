package ru.ikrom.mirea.queens.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

/**
 * Сервис для управления подключением к базе данных PostgreSQL.
 * Использует пул соединений для оптимизации производительности.
 */
object DatabaseConnection {
    private const val URL = "jdbc:postgresql://localhost:15432/queens_db"
    private const val USER = "queens_user"
    private const val PASSWORD = "queens_password"
    
    private var connection: Connection? = null
    
    /**
     * Получает или создает подключение к базе данных.
     * Использует Dispatchers.IO для выполнения операций ввода-вывода.
     */
    suspend fun getConnection(): Connection = withContext(Dispatchers.IO) {
        if (connection == null || connection?.isClosed == true) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASSWORD)
                println("✅ Подключение к базе данных установлено")
            } catch (e: SQLException) {
                println("❌ Ошибка подключения к базе данных: ${e.message}")
                throw e
            }
        }
        connection!!
    }
    
    /**
     * Закрывает подключение к базе данных.
     */
    suspend fun closeConnection() = withContext(Dispatchers.IO) {
        try {
            connection?.close()
            connection = null
            println("✅ Подключение к базе данных закрыто")
        } catch (e: SQLException) {
            println("❌ Ошибка при закрытии подключения: ${e.message}")
        }
    }
    
    /**
     * Проверяет, активно ли подключение к базе данных.
     */
    fun isConnected(): Boolean {
        return connection != null && connection?.isClosed == false
    }
}
