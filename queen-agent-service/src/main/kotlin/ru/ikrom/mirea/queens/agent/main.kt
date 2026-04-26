package ru.ikrom.mirea.queens.agent

/**
 * Entry point for a QueenAgent process.
 * Launched by the EnvironmentService via ProcessBuilder, one JVM process per agent.
 *
 * Usage:
 *   java -cp <classpath> ru.ikrom.mirea.queens.agent.MainKt --port=<port>
 *
 * The agent will start a Ktor HTTP server on the given port and wait for
 * initialization from the Environment service.
 */
fun main(args: Array<String>) {
    val port = args
        .firstOrNull { it.startsWith("--port=") }
        ?.removePrefix("--port=")
        ?.toIntOrNull()
        ?: 8090

    println("[QueenAgent] Starting on port $port")
    AgentServer(port).start()
}
