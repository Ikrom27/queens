package ru.ikrom.mirea.queens.protocol

import kotlinx.serialization.Serializable

/**
 * Sent from agent[i] to agent[i+1] to propagate partial placement forward.
 * The HTTP call is SYNCHRONOUS - it returns only when agent[i+1] and all
 * subsequent agents have exhausted their search subtree. This implements
 * the implicit backward channel: when the HTTP response returns, it means
 * agent[i+1]'s subtree is done (backtrack signal).
 */
@Serializable
data class ForwardMessage(
    val gameId: String,
    val runId: String,
    val messageId: String,
    val placedQueens: List<QueenPositionDto>
)

/**
 * Health check response.
 */
@Serializable
data class HealthResponse(
    val agentId: String,
    val status: String,
    val runId: String
)
