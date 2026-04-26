package ru.ikrom.mirea.queens.client

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.Json
import ru.ikrom.mirea.queens.protocol.*

/**
 * HTTP + WebSocket client for communicating with the EnvironmentService.
 *
 * Responsibilities:
 *   - Send commands (start/stop/config/reset) to environment
 *   - Receive live UiEventDto stream via WebSocket
 *   - Request current snapshot
 */
class EnvironmentHttpClient(
    private val baseUrl: String = "http://localhost:8080",
    private val scope: CoroutineScope
) {
    private val json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "type"
        encodeDefaults = true
    }

    private val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(json)
        }
        install(WebSockets)
        install(HttpTimeout) {
            // startGame now returns immediately (agents launch in background),
            // but keep a generous timeout for other calls.
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 5_000
        }
    }

    private val _events = MutableSharedFlow<UiEventDto>(
        extraBufferCapacity = 512,
        replay = 1
    )
    val events: SharedFlow<UiEventDto> = _events.asSharedFlow()

    private var wsJob: Job? = null

    // ─── Commands ─────────────────────────────────────────────────────────

    suspend fun startGame(boardSize: Int, animationDelayMs: Long = 200): StartGameResponse? =
        runCatching {
            httpClient.post("$baseUrl/api/command") {
                contentType(ContentType.Application.Json)
                setBody(UiCommand.StartGame(boardSize, animationDelayMs) as UiCommand)
            }.body<StartGameResponse>()
        }.getOrElse { e ->
            println("[EnvironmentClient] startGame error: ${e.message}")
            null
        }

    suspend fun stopGame(gameId: String) {
        runCatching {
            httpClient.post("$baseUrl/api/command") {
                contentType(ContentType.Application.Json)
                setBody(UiCommand.StopGame(gameId) as UiCommand)
            }
        }.onFailure { e -> println("[EnvironmentClient] stopGame error: ${e.message}") }
    }

    suspend fun updateConfig(
        row: Int, col: Int, color: String, cost: Int,
        priority: Int, pinned: Boolean, boardSize: Int
    ) {
        runCatching {
            httpClient.post("$baseUrl/api/command") {
                contentType(ContentType.Application.Json)
                setBody(
                    UiCommand.UpdateConfig(row, col, color, cost, priority, pinned, boardSize) as UiCommand
                )
            }
        }.onFailure { e -> println("[EnvironmentClient] updateConfig error: ${e.message}") }
    }

    suspend fun reset(boardSize: Int) {
        runCatching {
            httpClient.post("$baseUrl/api/command") {
                contentType(ContentType.Application.Json)
                setBody(UiCommand.Reset(boardSize) as UiCommand)
            }
        }.onFailure { e -> println("[EnvironmentClient] reset error: ${e.message}") }
    }

    suspend fun getSnapshot(): GameSnapshotDto? =
        runCatching {
            httpClient.get("$baseUrl/api/snapshot").body<GameSnapshotDto>()
        }.getOrElse { e ->
            println("[EnvironmentClient] getSnapshot error: ${e.message}")
            null
        }

    // ─── WebSocket subscription ───────────────────────────────────────────

    /**
     * Connect to environment's WebSocket and forward events to the shared flow.
     * Reconnects automatically on disconnect.
     */
    fun connect() {
        wsJob?.cancel()
        wsJob = scope.launch {
            while (isActive) {
                try {
                    connectWebSocket()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    println("[EnvironmentClient] WS disconnected: ${e.message}. Reconnecting in 2s...")
                    delay(2_000)
                }
            }
        }
    }

    private suspend fun connectWebSocket() {
        val wsUrl = baseUrl.replace("http://", "ws://").replace("https://", "wss://")
        httpClient.webSocket("$wsUrl/ws/updates") {
            println("[EnvironmentClient] WS connected to $wsUrl/ws/updates")
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    try {
                        val event = json.decodeFromString(UiEventDto.serializer(), frame.readText())
                        _events.emit(event)
                    } catch (e: Exception) {
                        println("[EnvironmentClient] Failed to decode event: ${e.message}")
                    }
                }
            }
        }
    }

    /**
     * Wait until the environment health endpoint responds OK.
     */
    suspend fun waitForEnvironment(timeoutMs: Long = 15_000): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            try {
                val response = httpClient.get("$baseUrl/api/health")
                if (response.status.isSuccess()) {
                    println("[EnvironmentClient] Environment is ready.")
                    return true
                }
            } catch (_: Exception) {}
            delay(300)
        }
        println("[EnvironmentClient] Environment did not become ready within ${timeoutMs}ms.")
        return false
    }

    fun close() {
        wsJob?.cancel()
        httpClient.close()
    }
}
