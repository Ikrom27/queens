package ru.ikrom.mirea.queens.domain

import ru.ikrom.mirea.queens.ui.BoardState

class Game {
    suspend fun start(
        boardSize: Int,
        onSolutionFound: (List<Agent>) -> Unit,
        onBoardUpdate: suspend (BoardState) -> Unit, // board, cur and beat
    ) {

        val queens = ArrayList<Agent>()
        suspend fun backtracking(prevQueen: Agent?, currentCol: Int) {
            if (currentCol == boardSize) {
                onSolutionFound(ArrayList(queens))
                return
            }
            for (row in boardSize-1 downTo 0) {
                val queen: Agent = Queen(row, currentCol, prevQueen)
                queens.add(queen)
                val attackingQueue = queen.checkUnderAttack()
                onBoardUpdate(BoardState(queens, queen, attackingQueue))
                if (attackingQueue == null) {
                    backtracking(queen, currentCol + 1)
                }
                queens.removeLast()
            }
        }

        backtracking(null, 0)
    }
}
