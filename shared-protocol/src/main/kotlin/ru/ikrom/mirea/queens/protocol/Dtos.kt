package ru.ikrom.mirea.queens.protocol

import kotlinx.serialization.Serializable

@Serializable
data class QueenPositionDto(
    val agentId: String,
    val agentNumber: Int,
    val row: Int,
    val col: Int
)

@Serializable
data class CellStateDto(
    val row: Int,
    val col: Int,
    val color: String,
    val cost: Int
)

@Serializable
data class SolutionDto(
    val queens: List<QueenPositionDto>,
    val boardSize: Int,
    val totalCost: Int
)

@Serializable
data class GameSnapshotDto(
    val gameId: String,
    val runId: String,
    val boardSize: Int,
    val queens: List<QueenPositionDto>,
    val currentQueenCol: Int?,
    val attackingQueenCol: Int?,
    val cellStates: List<CellStateDto>,
    val solutions: List<SolutionDto>,
    val isRunning: Boolean,
    val isCompleted: Boolean
)

@Serializable
data class AgentStatusDto(
    val agentId: String,
    val agentNumber: Int,
    val col: Int,
    val port: Int,
    val runId: String,
    val gameId: String,
    val isAlive: Boolean
)
