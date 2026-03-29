package ru.ikrom.mirea.queens.domain

interface Agent {
    val agentNumber: Int
    var row: Int
    val col: Int
    var prevQueen: Agent?
    val color: AgentColor

    /**
     * Проверяет, конфликтует ли данный агент с текущим агентом.
     * Вызывается на текущем агенте; проверяет конфликт с prevQueen-цепочкой.
     */
    fun checkUnderAttack(): Agent?

    /**
     * Проверяет, атакует ли данный ферзь позицию [nextRow]:[nextCol] с цветом [nextColor].
     *
     * Конфликт возникает если:
     * - совпадают столбцы (nextCol == col)
     * - совпадают диагонали
     * - совпадают строка И цвет (nextRow == row && nextColor == color)
     */
    fun checkUnderAttack(nextRow: Int, nextCol: Int, nextColor: AgentColor): Agent?
}
