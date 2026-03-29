package ru.ikrom.mirea.queens.domain

class Queen(
    override val row: Int,
    override val col: Int,
    override val prevQueen: Agent?
) : Agent {
    override fun checkUnderAttack(): Agent? {
        if (prevQueen == null) return null
        return prevQueen.checkUnderAttack(row, col)
    }

    override fun checkUnderAttack(nextRow: Int, nextCol: Int): Agent? {
        if (nextRow == row
            || nextCol == col
            || row - col == nextRow - nextCol // проверка по диагонали
            || row + col == nextRow + nextCol) {
            return this
        }
        if (prevQueen == null) {
            return null
        }
        return prevQueen.checkUnderAttack(nextRow, nextCol)
    }
}