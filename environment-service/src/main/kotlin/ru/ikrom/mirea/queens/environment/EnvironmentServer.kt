package ru.ikrom.mirea.queens.environment

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.catch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable
import ru.ikrom.mirea.queens.data.RepositoryJvm
import ru.ikrom.mirea.queens.protocol.*
import java.util.concurrent.ConcurrentHashMap

@Serializable
private data class HealthDto(
    val status: String,
    val running: Boolean,
    val gameId: String,
    val runId: String
)

/**
 * Main Ktor HTTP+WebSocket server for the Environment service.
 *
 * REST API:
 *   POST /api/command        - UI → Environment commands (start/stop/config/reset)
 *   GET  /api/snapshot       - get current game snapshot
 *   POST /api/env/event      - Agent → Environment event reports
 *
 * WebSocket:
 *   WS /ws/updates           - UI subscribes to live UiEventDto stream
 */
class EnvironmentServer(private val port: Int = 8080) {

    private val json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "type"
        encodeDefaults = true
    }

    private val repository = RepositoryJvm()
    private val aggregator = GameStateAggregator()
    private val processManager = AgentProcessManager()
    private val lifecycleManager = GameLifecycleManager(aggregator, processManager, repository)

    // Connected WebSocket sessions
    private val wsClients = ConcurrentHashMap<String, DefaultWebSocketSession>()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun start() {
        // Relay aggregator events to all WS clients
        scope.launch {
            aggregator.uiEvents.collect { event ->
                val text = json.encodeToString(UiEventDto.serializer(), event)
                val deadClients = mutableListOf<String>()
                wsClients.forEach { (id, session) ->
                    try {
                        session.send(Frame.Text(text))
                    } catch (_: Exception) {
                        deadClients.add(id)
                    }
                }
                deadClients.forEach { wsClients.remove(it) }

                // Persist to DB when search completes
                if (event is UiEventDto.SearchCompleted) {
                    lifecycleManager.onSearchCompleted(event.totalSolutions)
                }
                // MoveQueued events are high-frequency; skip WS relay for SearchCompleted
                // that arrives via the aggregator (it was already emitted there)
            }
        }

        embeddedServer(Netty, port = port, host = "0.0.0.0") {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    classDiscriminator = "type"
                    encodeDefaults = true
                })
            }
            install(WebSockets)
            install(CORS) {
                anyHost()
                allowHeader(HttpHeaders.ContentType)
                allowMethod(HttpMethod.Get)
                allowMethod(HttpMethod.Post)
            }
            install(StatusPages) {
                exception<Throwable> { call, cause ->
                    println("[Environment] Error: ${cause.message}")
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse(cause.message ?: "Unknown"))
                }
            }
            routing {
                configureRoutes()
            }
        }.start(wait = true)
    }

    private fun Routing.configureRoutes() {

        // ─── UI → Environment: commands ───────────────────────────────────
        post("/api/command") {
            val command = call.receive<UiCommand>()
            handleCommand(call, command)
        }

        // ─── Snapshot ────────────────────────────────────────────────────
        get("/api/snapshot") {
            call.respond(lifecycleManager.getSnapshot())
        }

        // ─── Agent → Environment: move batches (primary path) ────────────
        post("/api/env/moves") {
            val batch = call.receive<MoveBatch>()
            aggregator.processMoves(batch)
            call.respond(HttpStatusCode.OK, mapOf("status" to "ok"))
        }

        // ─── Agent → Environment: lifecycle events (SearchCompleted etc.) ─
        post("/api/env/event") {
            val event = call.receive<AgentEventDto>()
            aggregator.processEvent(event)
            call.respond(HttpStatusCode.OK, mapOf("status" to "ok"))
        }

        // ─── UI WebSocket for live events ─────────────────────────────────
        webSocket("/ws/updates") {
            val clientId = java.util.UUID.randomUUID().toString()
            wsClients[clientId] = this
            println("[Environment] WS client connected: $clientId (total=${wsClients.size})")

            // Deliver full history snapshot immediately on connect so the UI
            // can start animating without missing moves that arrived before WS opened.
            try {
                val historySnapshot = aggregator.buildHistorySnapshot()
                send(Frame.Text(json.encodeToString(UiEventDto.serializer(), historySnapshot)))
            } catch (_: Exception) {}

            try {
                for (frame in incoming) { /* drain; UI sends nothing */ }
            } finally {
                wsClients.remove(clientId)
                println("[Environment] WS client disconnected: $clientId")
            }
        }

        // ─── Health ───────────────────────────────────────────────────────
        get("/api/health") {
            call.respond(
                HealthDto(
                    status = "ok",
                    running = lifecycleManager.isSearchRunning(),
                    gameId = lifecycleManager.getCurrentGameId(),
                    runId = lifecycleManager.getCurrentRunId()
                )
            )
        }
    }

    private suspend fun handleCommand(call: ApplicationCall, command: UiCommand) {
        when (command) {
            is UiCommand.StartGame -> {
                val (gameId, runId) = lifecycleManager.startGame(
                    boardSize = command.boardSize,
                    animationDelayMs = command.animationDelayMs
                )
                call.respond(
                    HttpStatusCode.OK,
                    StartGameResponse(gameId = gameId, runId = runId, boardSize = command.boardSize)
                )
            }
            is UiCommand.StopGame -> {
                lifecycleManager.stopCurrentRun()
                call.respond(HttpStatusCode.OK, mapOf("status" to "stopped"))
            }
            is UiCommand.UpdateConfig -> {
                lifecycleManager.updateCellConfig(
                    row = command.row, col = command.col,
                    color = command.color, cost = command.cost,
                    priority = command.priority, pinned = command.pinned,
                    boardSize = command.boardSize
                )
                call.respond(HttpStatusCode.OK, mapOf("status" to "ok"))
            }
            is UiCommand.Reset -> {
                lifecycleManager.resetBoard(command.boardSize)
                call.respond(HttpStatusCode.OK, mapOf("status" to "reset"))
            }
            is UiCommand.GetSnapshot -> {
                call.respond(lifecycleManager.getSnapshot())
            }
        }
    }
}
