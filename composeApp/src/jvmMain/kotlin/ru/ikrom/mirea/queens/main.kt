package ru.ikrom.mirea.queens

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import ru.ikrom.mirea.queens.presentation.RemoteGameViewModel

/**
 * JVM Desktop entry point — Phase 4 client mode.
 *
 * The UI is a pure client to the EnvironmentService running in Docker.
 * No search logic runs inside the UI process.
 *
 * Environment URL is resolved in order:
 *   1. Env var QUEENS_ENVIRONMENT_URL
 *   2. System property queens.environment.url
 *   3. Default: http://localhost:8080
 *
 * To start the full stack:
 *   cd devtools && docker-compose up -d
 *   ./gradlew :composeApp:run
 */
fun main() = application {
    val environmentUrl = resolveEnvironmentUrl()

    // IMPORTANT: wrap inside remember { } so the ViewModel (and its WebSocket connection)
    // is created ONCE and reused across recompositions of the application { } scope.
    // Without remember, every recomposition creates a new ViewModel + new WS client,
    // causing the window to visually jump and the board to reset on each board update.
    val viewModel = remember {
        println("[UI] Connecting to environment at $environmentUrl")
        RemoteGameViewModel(environmentUrl = environmentUrl)
    }

    // Clean up WS/HTTP resources if the composition is disposed before the window closes.
    DisposableEffect(Unit) {
        onDispose { viewModel.onCleared() }
    }

    Window(
        onCloseRequest = {
            viewModel.onCleared()
            exitApplication()
        },
        state = WindowState(size = DpSize(1000.dp, 700.dp))
    ) {
        App(viewModelOverride = viewModel)
    }
}

private fun resolveEnvironmentUrl(): String =
    System.getenv("QUEENS_ENVIRONMENT_URL")
        ?: System.getProperty("queens.environment.url")
        ?: "http://localhost:8080"
