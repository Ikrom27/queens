package ru.ikrom.mirea.queens

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import ru.ikrom.mirea.queens.data.RepositoryJvm
import ru.ikrom.mirea.queens.data.DatabaseConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun main() = application {
    val repository = RepositoryJvm()
    
    Window(
        onCloseRequest = {
            kotlinx.coroutines.runBlocking {
                kotlinx.coroutines.withContext(Dispatchers.IO) {
                    DatabaseConnection.closeConnection()
                }
            }
            exitApplication()
        },
        title = "queens (with Database)",
        state = WindowState(
            size = DpSize(1000.dp, 700.dp)
        )
    ) {
        App(repository = repository)
    }
}