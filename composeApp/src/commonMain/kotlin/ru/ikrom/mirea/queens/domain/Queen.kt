package ru.ikrom.mirea.queens.domain

open class Queen(
    override val agentNumber: Int,
    override var row: Int,
    override val col: Int,
    override var prevQueen: Agent?,
    override val repository: IRepository
) : Agent {

    override fun getCurrentColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor =
        queenStates[Pair(row, col)] ?: AgentColor.RED

    override fun checkUnderAttack(queenStates: Map<Pair<Int, Int>, AgentColor>): Agent? {
        if (prevQueen == null) return null
        val currentColor = getCurrentColor(queenStates)
        return prevQueen!!.checkUnderAttack(row, col, currentColor, queenStates)
    }

    override fun checkUnderAttack(
        nextRow: Int,
        nextCol: Int,
        nextColor: AgentColor,
        queenStates: Map<Pair<Int, Int>, AgentColor>
    ): Agent? {
        val currentColor = getCurrentColor(queenStates)

        if (nextCol == col ||
            row - col == nextRow - nextCol ||
            row + col == nextRow + nextCol ||
            row == nextRow
        ) {
            return this
        }

        val firstQueenColor = getFirstQueenColor(queenStates)

        if (firstQueenColor != nextColor) {
            return this
        }

        if (prevQueen == null) {
            return null
        }
        return prevQueen!!.checkUnderAttack(nextRow, nextCol, nextColor, queenStates)
    }

    private fun getFirstQueenColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor {
        var current: Agent? = this
        while (current?.prevQueen != null) {
            current = current.prevQueen
        }
        return current?.getCurrentColor(queenStates) ?: AgentColor.RED
    }

    override suspend fun fetchColorFromRepository(boardSize: Int): AgentColor =
        repository.getCellColor(row, col, boardSize)

    override suspend fun fetchCostFromRepository(boardSize: Int): Int =
        repository.getCellCost(row, col, boardSize)

    override suspend fun saveStateToRepository(color: AgentColor, cost: Int, boardSize: Int) {
        repository.saveCellState(agentNumber, row, col, color, cost, boardSize)
    }
}

class Queen1(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(1, row, col, prevQueen, repository)

class Queen2(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(2, row, col, prevQueen, repository)

class Queen3(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(3, row, col, prevQueen, repository)

class Queen4(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(4, row, col, prevQueen, repository)

class Queen5(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(5, row, col, prevQueen, repository)

class Queen6(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(6, row, col, prevQueen, repository)

class Queen7(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(7, row, col, prevQueen, repository)

class Queen8(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(8, row, col, prevQueen, repository)

class Queen9(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(9, row, col, prevQueen, repository)

class Queen10(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(10, row, col, prevQueen, repository)

class Queen11(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(11, row, col, prevQueen, repository)

class Queen12(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(12, row, col, prevQueen, repository)

class Queen13(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(13, row, col, prevQueen, repository)

class Queen14(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(14, row, col, prevQueen, repository)

class Queen15(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(15, row, col, prevQueen, repository)

class Queen16(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(16, row, col, prevQueen, repository)

class Queen17(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(17, row, col, prevQueen, repository)

class Queen18(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(18, row, col, prevQueen, repository)

class Queen19(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(19, row, col, prevQueen, repository)

class Queen20(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) :
    Queen(20, row, col, prevQueen, repository)
