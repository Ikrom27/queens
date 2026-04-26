package ru.ikrom.mirea.queens.protocol

import kotlinx.serialization.Serializable

/**
 * Configuration sent by Environment to each QueenAgent at startup.
 * Contains everything the agent needs to participate in the search.
 */
@Serializable
data class AgentInitConfig(
    val agentId: String,
    val agentNumber: Int,
    val col: Int,
    val boardSize: Int,
    val gameId: String,
    val runId: String,
    val fixedRow: Int?,
    val priority: Int,
    val prevAgentUrl: String?,
    val nextAgentUrl: String?,
    val environmentUrl: String,
    val animationDelayMs: Long,
    val cellStates: List<CellStateDto>
)

/**
 * Message sent by Environment to the first agent in the chain to start search.
 */
@Serializable
data class StartChainMessage(
    val gameId: String,
    val runId: String
)

/**
 * Sent by Environment to any agent to stop it immediately.
 */
@Serializable
data class StopAgentMessage(
    val gameId: String,
    val runId: String
)
