package ru.ikrom.mirea.queens.domain

import ru.ikrom.mirea.queens.ui.BoardState

class Game {
    suspend fun start(
        boardSize: Int,
        onSolutionFound: (List<Queen>) -> Unit,
        onBoardUpdate: suspend (BoardState) -> Unit, // board, cur and beat
    ) {

        val queens = ArrayList<Queen>()
        suspend fun backtracking(prevQueen: Queen?, currentCol: Int) {
            if (currentCol == boardSize) {
                onSolutionFound(ArrayList(queens))
                return
            }
            for (row in 0 until boardSize) {
                val queen = Queen(row, currentCol, prevQueen)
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
