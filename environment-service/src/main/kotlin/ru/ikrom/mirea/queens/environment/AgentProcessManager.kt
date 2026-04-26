package ru.ikrom.mirea.queens.environment

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import ru.ikrom.mirea.queens.protocol.*

/**
 * Manages the lifecycle of QueenAgent JVM processes.
 *
 * Each agent runs as a SEPARATE JVM PROCESS launched via ProcessBuilder,
 * using the same JVM classpath. This ensures true process isolation,
 * making the architecture distributable to separate nodes.
 */
class AgentProcessManager {

    private val processes = mutableMapOf<String, Process>()
    private val agentPorts = mutableMapOf<String, Int>()

    private val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    companion object {
        const val BASE_AGENT_PORT = 8190
        const val HEALTH_CHECK_RETRIES = 30
        const val HEALTH_CHECK_DELAY_MS = 500L

        const val AGENT_MAIN_CLASS = "ru.ikrom.mirea.queens.agent.MainKt"

        /**
         * Path to the queen-agent fat JAR.
         * Set via QUEEN_AGENT_JAR env var (used in Docker).
         * If not set, falls back to launching via current JVM classpath (dev mode).
         */
        val AGENT_JAR_PATH: String? = System.getenv("QUEEN_AGENT_JAR")
    }

    /**
     * Launch N agent processes, one per column.
     * Returns map of agentId → port.
     *
     * In Docker: uses QUEEN_AGENT_JAR env var to find the agent fat JAR.
     * In dev:    re-uses current JVM's classpath (no JAR needed).
     */
    suspend fun launchAgents(agentIds: List<String>): Map<String, Int> {
        stopAllAgents()

        val result = mutableMapOf<String, Int>()
        val javaHome = System.getProperty("java.home")
        val javaExecutable = "$javaHome/bin/java"

        agentIds.forEachIndexed { index, agentId ->
            val port = BASE_AGENT_PORT + index

            val command = buildLaunchCommand(javaExecutable, port)
            val process = ProcessBuilder(command)
                .redirectOutput(ProcessBuilder.Redirect.INHERIT)
                .redirectError(ProcessBuilder.Redirect.INHERIT)
                .start()

            processes[agentId] = process
            agentPorts[agentId] = port
            result[agentId] = port
            println("[ProcessManager] Launched agent $agentId on port $port (pid=${process.pid()}, cmd=${command.joinToString(" ")})")
        }

        // Wait for all agents to be healthy
        for ((agentId, port) in result) {
            waitForAgentHealthy("http://localhost:$port", agentId)
        }

        return result
    }

    private fun buildLaunchCommand(javaExecutable: String, port: Int): List<String> {
        val agentJar = AGENT_JAR_PATH
        return if (agentJar != null) {
            // Docker / production: launch from fat JAR
            listOf(javaExecutable, "-jar", agentJar, "--port=$port")
        } else {
            // Dev mode: reuse current JVM classpath (all modules compiled together)
            listOf(javaExecutable, "-cp", System.getProperty("java.class.path"), AGENT_MAIN_CLASS, "--port=$port")
        }
    }

    /**
     * Send init config to each agent.
     */
    suspend fun initAgent(agentUrl: String, config: AgentInitConfig) {
        httpClient.post("$agentUrl/api/init") {
            contentType(ContentType.Application.Json)
            setBody(config)
        }
    }

    /**
     * Send start-chain signal to the first agent.
     */
    suspend fun startChain(firstAgentUrl: String, msg: StartChainMessage) {
        httpClient.post("$firstAgentUrl/api/start") {
            contentType(ContentType.Application.Json)
            setBody(msg)
        }
    }

    /**
     * Send stop signal to all agents and kill their processes.
     */
    suspend fun stopAllAgents() {
        agentPorts.entries.forEach { (agentId, port) ->
            try {
                httpClient.post("http://localhost:$port/api/stop") {
                    contentType(ContentType.Application.Json)
                    setBody(StopAgentMessage(gameId = "*", runId = "*"))
                }
            } catch (_: Exception) {
                // Process may already be dead
            }
        }
        delay(200)
        processes.values.forEach { process ->
            if (process.isAlive) {
                process.destroyForcibly()
            }
        }
        processes.clear()
        agentPorts.clear()
        println("[ProcessManager] All agents stopped.")
    }

    fun getAgentUrl(agentId: String): String? =
        agentPorts[agentId]?.let { "http://localhost:$it" }

    fun getAgentPort(agentId: String): Int? = agentPorts[agentId]

    fun isAgentAlive(agentId: String): Boolean =
        processes[agentId]?.isAlive == true

    private suspend fun waitForAgentHealthy(baseUrl: String, agentId: String) {
        repeat(HEALTH_CHECK_RETRIES) { attempt ->
            try {
                httpClient.get("$baseUrl/api/health")
                println("[ProcessManager] Agent $agentId is healthy after ${attempt + 1} checks.")
                return
            } catch (_: Exception) {
                delay(HEALTH_CHECK_DELAY_MS)
            }
        }
        println("[ProcessManager] WARNING: Agent $agentId did not become healthy in time.")
    }
}
