package ru.ikrom.mirea.queens.protocol

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class UiCommand {
    @Serializable
    @SerialName("start")
    data class StartGame(
        val boardSize: Int,
        val animationDelayMs: Long = 200
    ) : UiCommand()

    @Serializable
    @SerialName("stop")
    data class StopGame(val gameId: String) : UiCommand()

    @Serializable
    @SerialName("updateConfig")
    data class UpdateConfig(
        val row: Int,
        val col: Int,
        val color: String,
        val cost: Int,
        val priority: Int,
        val pinned: Boolean,
        val boardSize: Int
    ) : UiCommand()

    @Serializable
    @SerialName("reset")
    data class Reset(val boardSize: Int) : UiCommand()

    @Serializable
    @SerialName("getSnapshot")
    object GetSnapshot : UiCommand()
}

@Serializable
data class StartGameResponse(
    val gameId: String,
    val runId: String,
    val boardSize: Int
)

@Serializable
data class ErrorResponse(val message: String)
