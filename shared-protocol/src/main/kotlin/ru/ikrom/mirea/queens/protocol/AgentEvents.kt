package ru.ikrom.mirea.queens.protocol

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AgentEventDto {
    abstract val agentId: String
    abstract val runId: String
    abstract val gameId: String

    @Serializable
    @SerialName("placed")
    data class QueenPlaced(
        override val agentId: String,
        override val runId: String,
        override val gameId: String,
        val row: Int,
        val col: Int
    ) : AgentEventDto()

    @Serializable
    @SerialName("removed")
    data class QueenRemoved(
        override val agentId: String,
        override val runId: String,
        override val gameId: String,
        val col: Int
    ) : AgentEventDto()

    @Serializable
    @SerialName("solution")
    data class SolutionFound(
        override val agentId: String,
        override val runId: String,
        override val gameId: String,
        val queens: List<QueenPositionDto>,
        val totalCost: Int
    ) : AgentEventDto()

    @Serializable
    @SerialName("completed")
    data class SearchCompleted(
        override val agentId: String,
        override val runId: String,
        override val gameId: String
    ) : AgentEventDto()

    @Serializable
    @SerialName("started")
    data class AgentStarted(
        override val agentId: String,
        override val runId: String,
        override val gameId: String,
        val col: Int,
        val port: Int
    ) : AgentEventDto()

    @Serializable
    @SerialName("error")
    data class AgentError(
        override val agentId: String,
        override val runId: String,
        override val gameId: String,
        val message: String?
    ) : AgentEventDto()
}
