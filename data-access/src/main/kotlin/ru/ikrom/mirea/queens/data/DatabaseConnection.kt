package ru.ikrom.mirea.queens.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

object DatabaseConnection {
    private val URL = System.getenv("QUEENS_DB_URL") ?: "jdbc:postgresql://localhost:15432/queens_db"
    private val USER = System.getenv("QUEENS_DB_USER") ?: "queens_user"
    private val PASSWORD = System.getenv("QUEENS_DB_PASSWORD") ?: "queens_password"
    private var connection: Connection? = null

    suspend fun getConnection(): Connection = withContext(Dispatchers.IO) {
        if (connection == null || connection?.isClosed == true) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASSWORD)
                println("✅ DB connection established")
            } catch (e: SQLException) {
                println("❌ DB connection error: ${e.message}")
                throw e
            }
        }
        connection!!
    }

    suspend fun closeConnection() = withContext(Dispatchers.IO) {
        try {
            connection?.close()
            connection = null
            println("✅ DB connection closed")
        } catch (e: SQLException) {
            println("❌ Error closing DB connection: ${e.message}")
        }
    }

    fun isConnected(): Boolean = connection != null && connection?.isClosed == false
}
