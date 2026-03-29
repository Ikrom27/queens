package ru.ikrom.mirea.queens.domain

open class Queen(
    override val agentNumber: Int,
    override var row: Int,
    override val col: Int,
    override var prevQueen: Agent?,
    override val color: AgentColor = AgentColor.RED,
) : Agent {

    override fun checkUnderAttack(): Agent? {
        if (prevQueen == null) return null
        return prevQueen!!.checkUnderAttack(row, col, color)
    }

    /**
     * Проверяет, конфликтует ли данный ферзь с позицией [nextRow]:[nextCol] цвета [nextColor].
     *
     * Конфликт если:
     * - совпадают столбцы
     * - совпадают диагонали
     * - совпадают строка И цвет (два ферзя одного цвета не могут стоять на одной строке)
     */
    override fun checkUnderAttack(nextRow: Int, nextCol: Int, nextColor: AgentColor): Agent? {
        if (nextCol == col
            || row - col == nextRow - nextCol   // главная диагональ
            || row + col == nextRow + nextCol   // побочная диагональ
            || (row == nextRow && color == nextColor)) { // цветовое ограничение
            return this
        }
        if (prevQueen == null) {
            return null
        }
        return prevQueen!!.checkUnderAttack(nextRow, nextCol, nextColor)
    }
}

// Отдельные классы ферзей с фиксированными номерами агентов
class Queen1(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(1, row, col, prevQueen, color)
class Queen2(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(2, row, col, prevQueen, color)
class Queen3(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(3, row, col, prevQueen, color)
class Queen4(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(4, row, col, prevQueen, color)
class Queen5(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(5, row, col, prevQueen, color)
class Queen6(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(6, row, col, prevQueen, color)
class Queen7(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(7, row, col, prevQueen, color)
class Queen8(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(8, row, col, prevQueen, color)
class Queen9(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(9, row, col, prevQueen, color)
class Queen10(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(10, row, col, prevQueen, color)
class Queen11(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(11, row, col, prevQueen, color)
class Queen12(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(12, row, col, prevQueen, color)
class Queen13(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(13, row, col, prevQueen, color)
class Queen14(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(14, row, col, prevQueen, color)
class Queen15(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(15, row, col, prevQueen, color)
class Queen16(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(16, row, col, prevQueen, color)
class Queen17(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(17, row, col, prevQueen, color)
class Queen18(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(18, row, col, prevQueen, color)
class Queen19(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(19, row, col, prevQueen, color)
class Queen20(row: Int, col: Int, prevQueen: Agent?, color: AgentColor) : Queen(20, row, col, prevQueen, color)
