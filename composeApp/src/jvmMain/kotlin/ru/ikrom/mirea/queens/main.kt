package ru.ikrom.mirea.queens

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.ikrom.mirea.queens.data.RepositoryJvm
import ru.ikrom.mirea.queens.data.DatabaseConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun main() = application {
    // Инициализируем подключение к базе данных
    val repository = RepositoryJvm()
    
    Window(
        onCloseRequest = {
            // Закрываем подключение к базе данных при закрытии окна
            kotlinx.coroutines.runBlocking {
                kotlinx.coroutines.withContext(Dispatchers.IO) {
                    DatabaseConnection.closeConnection()
                }
            }
            exitApplication()
        },
        title = "queens (with Database)",
    ) {
        App(repository = repository)
    }
}