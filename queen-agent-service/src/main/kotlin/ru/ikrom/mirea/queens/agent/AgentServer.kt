package ru.ikrom.mirea.queens.agent

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import ru.ikrom.mirea.queens.protocol.*
import java.util.concurrent.atomic.AtomicReference

/**
 * Ktor HTTP server for a single QueenAgent process.
 *
 * Endpoints:
 *   POST /api/init        — receive configuration from Environment
 *   POST /api/start       — start chain (only agent[0] receives this)
 *   POST /api/forward     — receive forward message from prev agent (or env)
 *                           BLOCKS until this agent's subtree is exhausted
 *   POST /api/stop        — stop the agent
 *   GET  /api/health      — health check
 */
class AgentServer(private val port: Int) {

    private val runtimeRef = AtomicReference<AgentRuntime?>(null)
    private val configRef = AtomicReference<AgentInitConfig?>(null)

    fun start() {
        embeddedServer(Netty, port = port, host = "0.0.0.0") {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    classDiscriminator = "type"
                })
            }
            install(StatusPages) {
                exception<Throwable> { call, cause ->
                    println("[AgentServer:$port] Unhandled error: ${cause.message}")
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse(cause.message ?: "Unknown error"))
                }
            }
            routing {
                configureRoutes()
            }
        }.start(wait = true)
    }

    private fun Routing.configureRoutes() {

        get("/api/health") {
            val runtime = runtimeRef.get()
            val config = configRef.get()
            call.respond(
                HealthResponse(
                    agentId = config?.agentId ?: "uninitialized",
                    status = if (runtime != null) "ready" else "waiting_init",
                    runId = config?.runId ?: ""
                )
            )
        }

        post("/api/init") {
            val initConfig = call.receive<AgentInitConfig>()
            println("[Agent] Initializing: agentId=${initConfig.agentId}, col=${initConfig.col}, port=$port")

            // Stop previous runtime if any
            runtimeRef.get()?.stop()

            val runtime = AgentRuntime(initConfig)
            runtimeRef.set(runtime)
            configRef.set(initConfig)

            call.respond(HttpStatusCode.OK, mapOf("status" to "initialized"))
        }

        post("/api/start") {
            val msg = call.receive<StartChainMessage>()
            val runtime = runtimeRef.get()
            val config = configRef.get()

            if (runtime == null || config == null) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Agent not initialized"))
                return@post
            }
            if (msg.runId != config.runId || msg.gameId != config.gameId) {
                call.respond(HttpStatusCode.Conflict, ErrorResponse("Stale start message (wrong runId/gameId)"))
                return@post
            }

            // Respond immediately so the caller (environment) is not blocked.
            // The search runs inside the runtime's own coroutine scope, which means
            // stop() → scope.cancel() will properly cancel it.
            call.respond(HttpStatusCode.Accepted, mapOf("status" to "starting"))
            runtime.startSearch()
        }

        post("/api/forward") {
            val msg = call.receive<ForwardMessage>()
            val runtime = runtimeRef.get()
            val config = configRef.get()

            if (runtime == null || config == null) {
                call.respond(HttpStatusCode.ServiceUnavailable, ErrorResponse("Agent not initialized"))
                return@post
            }
            if (msg.runId != config.runId || msg.gameId != config.gameId) {
                // Stale message — ignore silently, respond OK so caller doesn't error
                call.respond(HttpStatusCode.OK, mapOf("status" to "ignored_stale"))
                return@post
            }

            // Process forward SYNCHRONOUSLY (suspend until subtree exhausted).
            // When this returns, it is the implicit backtrack signal to the caller.
            runtime.processForward(msg)
            call.respond(HttpStatusCode.OK, mapOf("status" to "exhausted"))
        }

        post("/api/stop") {
            val msg = call.receive<StopAgentMessage>()
            val runtime = runtimeRef.get()
            runtime?.stop()
            runtimeRef.set(null)
            configRef.set(null)
            println("[Agent:$port] Stopped by environment (gameId=${msg.gameId})")
            call.respond(HttpStatusCode.OK, mapOf("status" to "stopped"))
        }
    }
}
