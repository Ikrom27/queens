package ru.ikrom.mirea.queens.protocol

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class UiEventDto {

    /**
     * A new move arrived from an agent. The UI should enqueue it for animation.
     * Moves are guaranteed to arrive in causal order within a single run.
     */
    @Serializable
    @SerialName("move")
    data class MoveQueued(
        val gameId: String,
        val runId: String,
        val move: MoveRecord,
        val totalMoves: Int
    ) : UiEventDto()

    /**
     * Sent to a UI client immediately on WebSocket connect, delivering the
     * complete move history accumulated so far for the active run.
     * The UI can start animating from the beginning or jump to the current position.
     */
    @Serializable
    @SerialName("history")
    data class HistorySnapshot(
        val gameId: String,
        val runId: String,
        val boardSize: Int,
        val cellStates: List<CellStateDto>,
        val moves: List<MoveRecord>,
        val solutions: List<SolutionDto>,
        val isSearchDone: Boolean
    ) : UiEventDto()

    /** Search fully complete across all agents. */
    @Serializable
    @SerialName("completed")
    data class SearchCompleted(
        val gameId: String,
        val runId: String,
        val totalSolutions: Int
    ) : UiEventDto()

    @Serializable
    @SerialName("gameStarted")
    data class GameStarted(
        val gameId: String,
        val runId: String,
        val boardSize: Int,
        val agentCount: Int
    ) : UiEventDto()

    @Serializable
    @SerialName("gameStopped")
    data class GameStopped(
        val gameId: String,
        val runId: String
    ) : UiEventDto()

    @Serializable
    @SerialName("agentLifecycle")
    data class AgentLifecycleChanged(
        val gameId: String,
        val runId: String,
        val agentId: String,
        val col: Int,
        val state: String
    ) : UiEventDto()

    /** Legacy snapshot (kept for health/debug endpoints). */
    @Serializable
    @SerialName("snapshot")
    data class SnapshotUpdate(val snapshot: GameSnapshotDto) : UiEventDto()
}
