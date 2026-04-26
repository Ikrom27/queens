package ru.ikrom.mirea.queens.protocol

import kotlinx.serialization.Serializable

/**
 * A single atomic step in the N-Queens backtracking search.
 *
 * moveType:
 *   "try"       — agent placed a queen at (row, col); may have attackingCol if under attack
 *   "backtrack" — agent removed the queen at col; placedQueens is board WITHOUT this queen
 *   "solution"  — all N queens placed correctly; placedQueens holds the complete solution
 *   "done"      — search is fully complete; signals the UI animation to stop
 *
 * This record is self-contained: the UI only needs placedQueens + attackingCol to render
 * the board at this exact moment without any additional state.
 */
@Serializable
data class MoveRecord(
    val moveType: String,
    val col: Int,
    val row: Int,
    val agentNumber: Int,
    val placedQueens: List<QueenPositionDto>,
    val attackingCol: Int? = null,
    val solutionIndex: Int? = null,
    val totalCost: Int? = null,
    val moveIndex: Int = 0
)

/**
 * Batch of moves sent from a single agent to the Environment in one HTTP POST.
 * Sending in batches (rather than one-at-a-time) keeps HTTP overhead low while
 * flushing at each forward-call boundary preserves causal ordering across agents.
 */
@Serializable
data class MoveBatch(
    val agentId: String,
    val runId: String,
    val gameId: String,
    val moves: List<MoveRecord>
)
