package ru.ikrom.mirea.queens.domain

open class Queen(
    override val agentNumber: Int,
    override var row: Int,
    override val col: Int,
    override var prevQueen: Agent?,
) : Agent {

    override fun getCurrentColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor {
        return queenStates[Pair(row, col)] ?: AgentColor.RED
    }

    override fun checkUnderAttack(queenStates: Map<Pair<Int, Int>, AgentColor>): Agent? {
        if (prevQueen == null) return null
        val currentColor = getCurrentColor(queenStates)
        return prevQueen!!.checkUnderAttack(row, col, currentColor, queenStates)
    }

    /**
     * Проверяет, конфликтует ли данный ферзь с позицией [nextRow]:[nextCol] цвета [nextColor].
     *
     * Конфликт если:
     * - совпадают столбцы
     * - совпадают диагонали
     * - совпадают строка И цвет (два ферзя одного цвета не могут стоять на одной строке)
     */
    override fun checkUnderAttack(nextRow: Int, nextCol: Int, nextColor: AgentColor, queenStates: Map<Pair<Int, Int>, AgentColor>): Agent? {
        val currentColor = getCurrentColor(queenStates)
        
        // Проверяем стандартные конфликты (столбцы, диагонали)
        if (nextCol == col
            || row - col == nextRow - nextCol   // главная диагональ
            || row + col == nextRow + nextCol   // побочная диагональ
            || row == nextRow) { // та же строка
            return this
        }
        
        // Проверяем цветовой конфликт: все ферзи должны быть одного цвета
        // Получаем цвет первого ферзя (корня цепочки)
        val firstQueenColor = getFirstQueenColor(queenStates)
        
        // Если следующий ферзь имеет другой цвет, чем первый ферзь - конфликт
        if (firstQueenColor != nextColor) {
            return this
        }
        
        if (prevQueen == null) {
            return null
        }
        return prevQueen!!.checkUnderAttack(nextRow, nextCol, nextColor, queenStates)
    }
    
    /**
     * Получает цвет первого ферзя в цепочке (корня).
     * Все ферзи должны иметь тот же цвет, что и первый.
     */
    private fun getFirstQueenColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor {
        var current: Agent? = this
        while (current?.prevQueen != null) {
            current = current.prevQueen
        }
        return current?.getCurrentColor(queenStates) ?: AgentColor.RED
    }
}

// Отдельные классы ферзей с фиксированными номерами агентов
class Queen1(row: Int, col: Int, prevQueen: Agent?) : Queen(1, row, col, prevQueen)
class Queen2(row: Int, col: Int, prevQueen: Agent?) : Queen(2, row, col, prevQueen)
class Queen3(row: Int, col: Int, prevQueen: Agent?) : Queen(3, row, col, prevQueen)
class Queen4(row: Int, col: Int, prevQueen: Agent?) : Queen(4, row, col, prevQueen)
class Queen5(row: Int, col: Int, prevQueen: Agent?) : Queen(5, row, col, prevQueen)
class Queen6(row: Int, col: Int, prevQueen: Agent?) : Queen(6, row, col, prevQueen)
class Queen7(row: Int, col: Int, prevQueen: Agent?) : Queen(7, row, col, prevQueen)
class Queen8(row: Int, col: Int, prevQueen: Agent?) : Queen(8, row, col, prevQueen)
class Queen9(row: Int, col: Int, prevQueen: Agent?) : Queen(9, row, col, prevQueen)
class Queen10(row: Int, col: Int, prevQueen: Agent?) : Queen(10, row, col, prevQueen)
class Queen11(row: Int, col: Int, prevQueen: Agent?) : Queen(11, row, col, prevQueen)
class Queen12(row: Int, col: Int, prevQueen: Agent?) : Queen(12, row, col, prevQueen)
class Queen13(row: Int, col: Int, prevQueen: Agent?) : Queen(13, row, col, prevQueen)
class Queen14(row: Int, col: Int, prevQueen: Agent?) : Queen(14, row, col, prevQueen)
class Queen15(row: Int, col: Int, prevQueen: Agent?) : Queen(15, row, col, prevQueen)
class Queen16(row: Int, col: Int, prevQueen: Agent?) : Queen(16, row, col, prevQueen)
class Queen17(row: Int, col: Int, prevQueen: Agent?) : Queen(17, row, col, prevQueen)
class Queen18(row: Int, col: Int, prevQueen: Agent?) : Queen(18, row, col, prevQueen)
class Queen19(row: Int, col: Int, prevQueen: Agent?) : Queen(19, row, col, prevQueen)
class Queen20(row: Int, col: Int, prevQueen: Agent?) : Queen(20, row, col, prevQueen)
