package ru.ikrom.mirea.queens.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

object DatabaseConnection {
    private const val URL = "jdbc:postgresql://localhost:15432/queens_db"
    private const val USER = "queens_user"
    private const val PASSWORD = "queens_password"
    private var connection: Connection? = null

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

    suspend fun closeConnection() = withContext(Dispatchers.IO) {
        try {
            connection?.close()
            connection = null
            println("✅ Подключение к базе данных закрыто")
        } catch (e: SQLException) {
            println("❌ Ошибка при закрытии подключения: ${e.message}")
        }
    }

    fun isConnected(): Boolean = connection != null && connection?.isClosed == false
}
