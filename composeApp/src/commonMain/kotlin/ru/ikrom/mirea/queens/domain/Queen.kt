package ru.ikrom.mirea.queens.domain

class Queen(
    val row: Int,
    val col: Int,
    val prevQueen: Queen?
) {
    fun checkUnderAttack(): Queen? {
        if (prevQueen == null) return null
        return prevQueen.checkUnderAttack(row, col)
    }

    private fun checkUnderAttack(nextRow: Int, nextCol: Int): Queen? {
        if (nextRow == row
            || nextCol == col
            || row - col == nextRow - nextCol
            || row + col == nextRow + nextCol) {
            return this
        }
        if (prevQueen == null) {
            return null
        }
        return prevQueen.checkUnderAttack(nextRow, nextCol)
    }
}