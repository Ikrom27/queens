package ru.ikrom.mirea.queens.agent

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import ru.ikrom.mirea.queens.protocol.*
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Stateful backtracking runtime for a single queen agent.
 *
 * Record-and-Replay architecture
 * ───────────────────────────────
 * Agents run at FULL SPEED (no animation delays). Every row attempt — whether
 * valid or under attack — is recorded as a MoveRecord and buffered locally.
 * The buffer is flushed to the environment as a MoveBatch synchronously
 * BEFORE each forward call to the next agent.  This flush-before-forward
 * protocol guarantees causal ordering: env receives agent[i]'s "try" BEFORE
 * it receives any event from agent[i+1].
 *
 * Bidirectional backtracking (unchanged):
 *   Forward : agent[i] → POST /api/forward → agent[i+1]
 *   Backward: agent[i+1] returns HTTP response → agent[i] continues
 */
class AgentRuntime(private val config: AgentInitConfig) {

    val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val active = AtomicBoolean(true)
    private val currentRunId = config.runId
    private val currentGameId = config.gameId
    private val globalMoveIndex = AtomicInteger(0)

    private val cellStatesMap: Map<String, CellStateDto> =
        config.cellStates.associateBy { "${it.row},${it.col}" }

    private val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; classDiscriminator = "type" })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30 * 60 * 1000L
            connectTimeoutMillis = 5_000
        }
        engine { requestTimeout = 30 * 60 * 1000L }
    }

    // Per-agent move buffer, flushed synchronously before every forward call
    private val moveBuffer = mutableListOf<MoveRecord>()
    private var solutionCount = 0

    // ─── Main entry point ────────────────────────────────────────────────────

    /**
     * Process a ForwardMessage: try every valid row, forward on valid placement.
     * Returns when this subtree is fully exhausted (backtrack to caller).
     *
     * IMPORTANT: flushes the move buffer before each forward call and at the
     * end of the loop so causal ordering is maintained in the environment.
     */
    suspend fun processForward(msg: ForwardMessage) {
        if (!isValidContext(msg.runId, msg.gameId)) {
            println("[Agent ${config.agentId}] Ignoring stale forward (runId=${msg.runId})")
            return
        }

        val col = config.col
        val boardSize = config.boardSize
        val availableRows = config.fixedRow?.let { listOf(it) } ?: (0 until boardSize).toList()

        for (row in availableRows) {
            if (!active.get() || !isValidContext(msg.runId, msg.gameId)) break

            val myPos = QueenPositionDto(config.agentId, config.agentNumber, row, col)
            val newPlaced = msg.placedQueens + myPos

            // Detect row/diagonal attack (shown visually to user as red)
            val attackingCol = findRowDiagonalAttack(row, col, msg.placedQueens)
            // Color constraint (silently invalid — no special attack highlight)
            val colorValid = isColorConstraintValid(row, col, msg.placedQueens)
            val isValid = attackingCol == null && colorValid

            // Record "try" for EVERY row (valid or not), as the original algorithm does
            bufferMove(MoveRecord(
                moveType = "try",
                col = col, row = row, agentNumber = config.agentNumber,
                placedQueens = newPlaced,
                attackingCol = attackingCol
            ))

            if (isValid) {
                if (config.nextAgentUrl == null) {
                    // ── Last agent: solution found ──────────────────────────
                    val cost = calculateTotalCost(newPlaced)
                    bufferMove(MoveRecord(
                        moveType = "solution",
                        col = col, row = row, agentNumber = config.agentNumber,
                        placedQueens = newPlaced,
                        solutionIndex = solutionCount++,
                        totalCost = cost
                    ))
                    flushBuffer()   // send solution immediately
                } else {
                    // ── Forward to next agent ───────────────────────────────
                    // Flush BEFORE forwarding: ensures env sees our "try" before
                    // any event from agent[i+1].
                    flushBuffer()

                    if (active.get() && isValidContext(msg.runId, msg.gameId)) {
                        try {
                            httpClient.post("${config.nextAgentUrl}/api/forward") {
                                contentType(ContentType.Application.Json)
                                setBody(ForwardMessage(
                                    gameId = currentGameId,
                                    runId = currentRunId,
                                    messageId = UUID.randomUUID().toString(),
                                    placedQueens = newPlaced
                                ))
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            if (!active.get()) return
                            println("[Agent ${config.agentId}] Forward error: ${e.message}")
                        }
                    }
                }
            }

            // Record backtrack for EVERY row (matches original visual behaviour)
            bufferMove(MoveRecord(
                moveType = "backtrack",
                col = col, row = row, agentNumber = config.agentNumber,
                placedQueens = msg.placedQueens   // board WITHOUT this queen
            ))

            // Flush after a valid forward's backtrack so env stays in sync
            if (isValid && config.nextAgentUrl != null) {
                flushBuffer()
            }
        }

        // Flush any remaining invalid-row pairs accumulated after the last valid forward
        flushBuffer()
    }

    /** Called only by agent[0] after the full search completes. */
    suspend fun reportSearchCompleted() {
        bufferMove(MoveRecord(
            moveType = "done",
            col = config.col, row = 0, agentNumber = config.agentNumber,
            placedQueens = emptyList()
        ))
        flushBuffer()
        reportEvent(AgentEventDto.SearchCompleted(config.agentId, currentRunId, currentGameId))
    }

    /** Launches the search in the runtime's own scope — cancellable via stop(). */
    fun startSearch() {
        scope.launch {
            try {
                processForward(ForwardMessage(currentGameId, currentRunId, "start", emptyList()))
                reportSearchCompleted()
            } catch (e: CancellationException) {
                println("[Agent ${config.agentId}] Search cancelled.")
            } catch (e: Exception) {
                println("[Agent ${config.agentId}] Search error: ${e.message}")
                reportEvent(AgentEventDto.AgentError(
                    config.agentId, currentRunId, currentGameId, e.message ?: "unknown"
                ))
            }
        }
    }

    fun stop() {
        active.set(false)
        scope.cancel()
        httpClient.close()
        println("[Agent ${config.agentId}] Stopped.")
    }

    // ─── Buffer helpers ───────────────────────────────────────────────────────

    private fun bufferMove(move: MoveRecord) {
        moveBuffer.add(move.copy(moveIndex = globalMoveIndex.getAndIncrement()))
    }

    /**
     * Flush current buffer to environment as a single MoveBatch.
     * BLOCKING (awaits HTTP response) — this is intentional: causal ordering
     * requires the environment to acknowledge receipt before the next action.
     */
    private suspend fun flushBuffer() {
        if (moveBuffer.isEmpty()) return
        val batch = MoveBatch(
            agentId = config.agentId,
            runId = currentRunId,
            gameId = currentGameId,
            moves = moveBuffer.toList()
        )
        moveBuffer.clear()
        try {
            httpClient.post("${config.environmentUrl}/api/env/moves") {
                contentType(ContentType.Application.Json)
                setBody(batch)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("[Agent ${config.agentId}] Failed to flush moves: ${e.message}")
        }
    }

    // ─── Placement logic ──────────────────────────────────────────────────────

    /** Returns the col of the first queen that attacks (row, col) by row or diagonal. */
    private fun findRowDiagonalAttack(newRow: Int, newCol: Int, placed: List<QueenPositionDto>): Int? {
        for (q in placed) {
            if (q.row == newRow) return q.col
            if (q.row - q.col == newRow - newCol) return q.col
            if (q.row + q.col == newRow + newCol) return q.col
        }
        return null
    }

    /** All queens (if any) must share the same cell colour. */
    private fun isColorConstraintValid(row: Int, col: Int, placed: List<QueenPositionDto>): Boolean {
        if (placed.isEmpty()) return true
        val firstColor = getCellColor(placed.first().row, placed.first().col)
        return getCellColor(row, col) == firstColor
    }

    private fun isValidContext(runId: String, gameId: String): Boolean =
        runId == currentRunId && gameId == currentGameId && active.get()

    private fun getCellColor(row: Int, col: Int): String =
        cellStatesMap["$row,$col"]?.color ?: "RED"

    private fun calculateTotalCost(placed: List<QueenPositionDto>): Int =
        placed.sumOf { q -> cellStatesMap["${q.row},${q.col}"]?.cost ?: 1 }

    // ─── Legacy event reporting (lifecycle only) ───────────────────────────────

    private fun reportEvent(event: AgentEventDto) {
        scope.launch {
            try {
                httpClient.post("${config.environmentUrl}/api/env/event") {
                    contentType(ContentType.Application.Json)
                    setBody(event)
                }
            } catch (_: CancellationException) {
            } catch (e: Exception) {
                println("[Agent ${config.agentId}] Failed to report event: ${e.message}")
            }
        }
    }
}
