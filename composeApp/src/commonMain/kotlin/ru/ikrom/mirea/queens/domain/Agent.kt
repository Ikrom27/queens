package ru.ikrom.mirea.queens.domain

interface Agent {
    val agentNumber: Int
    var row: Int
    val col: Int
    var prevQueen: Agent?

    /**
     * Получает цвет текущего состояния ферзя.
     * Цвет определяется по позиции (row, col) из внешнего состояния.
     */
    fun getCurrentColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor

    /**
     * Проверяет, конфликтует ли данный агент с текущим агентом.
     * Вызывается на текущем агенте; проверяет конфликт с prevQueen-цепочкой.
     */
    fun checkUnderAttack(queenStates: Map<Pair<Int, Int>, AgentColor>): Agent?

    /**
     * Проверяет, атакует ли данный ферзь позицию [nextRow]:[nextCol] с цветом [nextColor].
     *
     * Конфликт возникает если:
     * - совпадают столбцы (nextCol == col)
     * - совпадают диагонали
     * - совпадают строка И цвет (nextRow == row && nextColor == nextColor)
     */
    fun checkUnderAttack(nextRow: Int, nextCol: Int, nextColor: AgentColor, queenStates: Map<Pair<Int, Int>, AgentColor>): Agent?
}
