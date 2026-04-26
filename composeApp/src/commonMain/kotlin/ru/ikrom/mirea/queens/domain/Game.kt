package ru.ikrom.mirea.queens.domain

import ru.ikrom.mirea.queens.ui.states.BoardState

class Game {
    suspend fun start(
        agents: List<Agent>,
        queenStates: List<QueenState>,
        fixedRowsByColumn: Map<Int, Int> = emptyMap(),
        onAgentsCreated: suspend (List<Agent>) -> Unit = {},
        onSolutionFound: (List<Agent>, Int) -> Unit,
        onBoardUpdate: suspend (BoardState) -> Unit
    ) {
        val boardSize = agents.size
        if (boardSize == 0) return

        onAgentsCreated(agents)

        val placed = ArrayList<Agent>()
        val queenStatesMap = queenStates.associate { Pair(it.row, it.col) to it.color }
        val cellCostsMap = queenStates.associate { Pair(it.row, it.col) to it.cost }

        fun snapshotPlaced(): List<Agent> = placed.map { agent ->
            QueenPriorityManager.createQueen(
                agentNumber = agent.agentNumber,
                row = agent.row,
                col = agent.col,
                prevQueen = null,
                repository = agent.repository
            )
        }

        suspend fun backtracking(currentIndex: Int) {
            if (currentIndex == boardSize) {
                val snap = snapshotPlaced()
                val totalCost = snap.sumOf { cellCostsMap.getOrElse(Pair(it.row, it.col)) { 1 } }
                onSolutionFound(snap, totalCost)
                return
            }

            val current = agents[currentIndex]
            current.prevQueen = placed.lastOrNull()

            val statesForColumn = queenStates.filter { it.col == current.col }.sortedByDescending { it.row }
            val availableStates = fixedRowsByColumn[current.col]?.let { row ->
                statesForColumn.filter { it.row == row }
            } ?: statesForColumn
            for (state in availableStates) {
                current.row = state.row

                placed.add(current)

                val attackingQueen = current.checkUnderAttack(queenStatesMap)

                val snapshot = snapshotPlaced()
                val snapshotCurrent = snapshot.last()
                val snapshotAttacker = if (attackingQueen != null) {
                    snapshot.firstOrNull { it.col == attackingQueen.col }
                } else null

                onBoardUpdate(
                    BoardState(
                        queens = snapshot,
                        queenStates = queenStatesMap,
                        cellCosts = cellCostsMap,
                        currentQueen = snapshotCurrent,
                        attackingQueen = snapshotAttacker,
                        boardSize = boardSize
                    )
                )

                if (attackingQueen == null) {
                    backtracking(currentIndex + 1)
                }

                placed.removeLast()
            }

            current.row = 0
            current.prevQueen = null
        }

        backtracking(0)
    }
}
