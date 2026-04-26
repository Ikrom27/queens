package ru.ikrom.mirea.queens.environment

/**
 * Entry point for the Environment Service.
 *
 * Can be run:
 *   1. As standalone JAR: java -jar environment.jar [--port=8080]
 *   2. Embedded from UI main.kt via EnvironmentLauncher.startEmbedded()
 */
fun main(args: Array<String>) {
    val port = args
        .firstOrNull { it.startsWith("--port=") }
        ?.removePrefix("--port=")
        ?.toIntOrNull()
        ?: 8080

    println("[Environment] Starting on port $port")
    EnvironmentServer(port).start()
}

/**
 * Programmatic launcher for embedding the environment in the UI process.
 * The environment runs in a daemon thread (same JVM as UI, but logically separate).
 */
object EnvironmentLauncher {

    @Volatile private var started = false

    /**
     * Start the environment server in a background daemon thread.
     * Safe to call multiple times — starts only once.
     */
    fun startEmbedded(port: Int = 8080) {
        if (started) return
        started = true

        val thread = Thread {
            println("[Environment] Starting embedded on port $port")
            try {
                EnvironmentServer(port).start()
            } catch (e: Exception) {
                println("[Environment] Server error: ${e.message}")
            }
        }
        thread.isDaemon = true
        thread.name = "environment-server"
        thread.start()
    }
}
