package ru.ikrom.mirea.queens.domain

import ru.ikrom.mirea.queens.ui.states.BoardState

class Game {
    /**
     * Запускает алгоритм расстановки ферзей.
     *
     * Ферзи создаются заранее (row=0, prevQueen=null) и передаются сюда.
     * Во время бэктрекинга меняем только [Agent.row] и [Agent.prevQueen].
     *
     * Ограничения (все внутри [Agent.checkUnderAttack]):
     * 1. Совпадение столбцов — запрещено.
     * 2. Диагонали — запрещено.
     * 3. Два ферзя одного цвета на одной строке — запрещено.
     *
     * Стоимость решения = сумма cellCosts[agent.row][agent.col] для всех агентов.
     * Все найденные решения сохраняются; сортировка — на стороне UI.
     *
     * @param agents список агентов (col=0..N-1, row=0, prevQueen=null).
     * @param queenStates список состояний клеток с цветами и стоимостями.
     * @param onAgentsCreated вызывается один раз перед расстановкой.
     * @param onSolutionFound вызывается при нахождении решения;
     *   передаёт снимок позиций и суммарную стоимость.
     * @param onBoardUpdate вызывается при каждом изменении доски для анимации.
     */
    suspend fun start(
        agents: List<Agent>,
        queenStates: List<QueenState>,
        onAgentsCreated: suspend (List<Agent>) -> Unit = {},
        onSolutionFound: (List<Agent>, Int) -> Unit,
        onBoardUpdate: suspend (BoardState) -> Unit,
    ) {
        val boardSize = agents.size
        if (boardSize == 0) return

        onAgentsCreated(agents)

        val placed = ArrayList<Agent>()
        
        // Создаем Map для быстрого доступа к цветам и стоимостям клеток
        val queenStatesMap = queenStates.associate { Pair(it.row, it.col) to it.color }
        val cellCostsMap = queenStates.associate { Pair(it.row, it.col) to it.cost }

        /** Снимок текущих позиций — новые объекты с зафиксированными row/col. */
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
            // Устанавливаем prevQueen чтобы checkUnderAttack() обходил цепочку
            current.prevQueen = placed.lastOrNull()

            // Итерируемся по состояниям (QueenState) для текущего столбца, сверху вниз
            val availableStates = queenStates.filter { it.col == current.col }.sortedByDescending { it.row }
            for (state in availableStates) {
                current.row = state.row

                placed.add(current)

                // Вся логика конфликтов (столбец, диагонали, цвет+строка) — внутри checkUnderAttack
                val attackingQueen = current.checkUnderAttack(queenStatesMap)

                val snapshot = snapshotPlaced()
                val snapshotCurrent = snapshot.last()
                val snapshotAttacker = if (attackingQueen != null) {
                    snapshot.firstOrNull { it.col == attackingQueen.col }
                } else null

                onBoardUpdate(BoardState(
                    queens = snapshot,
                    queenStates = queenStatesMap,
                    cellCosts = cellCostsMap,
                    currentQueen = snapshotCurrent,
                    attackingQueen = snapshotAttacker,
                    boardSize = boardSize
                ))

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
