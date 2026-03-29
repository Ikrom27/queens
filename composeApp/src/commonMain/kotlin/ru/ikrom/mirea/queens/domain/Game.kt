package ru.ikrom.mirea.queens.domain

import ru.ikrom.mirea.queens.ui.states.BoardState

class Game {
    /**
     * Запускает алгоритм расстановки ферзей.
     *
     * @param boardSize размер доски (N×N)
     * @param agentsByPriority список номеров агентов в порядке приоритета:
     *   первый элемент — ферзь с наивысшим приоритетом (размещается в столбце 0),
     *   последний — с наименьшим (размещается в столбце N-1).
     *   Если список пуст или не совпадает по размеру, используются номера 1..N.
     * @param onAgentsCreated вызывается один раз перед расстановкой — передаёт
     *   упорядоченный список номеров агентов (от наивысшего приоритета к низшему).
     */
    suspend fun start(
        boardSize: Int,
        agentsByPriority: List<Int> = emptyList(),
        onAgentsCreated: suspend (List<Int>) -> Unit = {},
        onSolutionFound: (List<Agent>) -> Unit,
        onBoardUpdate: suspend (BoardState) -> Unit,
    ) {
        // Формируем список номеров агентов по приоритету
        val priorityList = if (agentsByPriority.size == boardSize) {
            agentsByPriority
        } else {
            (1..boardSize).toList()
        }

        // Уведомляем UI о созданных агентах до начала расстановки
        onAgentsCreated(priorityList)

        val queens = ArrayList<Agent>()

        suspend fun backtracking(prevQueen: Agent?, currentCol: Int) {
            if (currentCol == boardSize) {
                onSolutionFound(ArrayList(queens))
                return
            }
            // Номер агента для текущего столбца определяется приоритетом
            val agentNumber = priorityList[currentCol]
            for (row in boardSize - 1 downTo 0) {
                val queen: Agent = QueenPriorityManager.createQueen(agentNumber, row, currentCol, prevQueen)
                queens.add(queen)
                val attackingQueue = queen.checkUnderAttack()
                onBoardUpdate(BoardState(queens, queen, attackingQueue, boardSize))
                if (attackingQueue == null) {
                    backtracking(queen, currentCol + 1)
                }
                queens.removeLast()
            }
        }

        backtracking(null, 0)
    }
}
