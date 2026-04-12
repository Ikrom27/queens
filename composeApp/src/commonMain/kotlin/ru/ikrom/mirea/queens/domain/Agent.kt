package ru.ikrom.mirea.queens.domain

interface Agent {
    val agentNumber: Int
    var row: Int
    val col: Int
    var prevQueen: Agent?
    
    /**
     * Репозиторий для работы с состояниями агентов.
     * Инъектируется извне для обеспечения гибкости.
     */
    val repository: IRepository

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

    /**
     * Получает цвет текущей позиции агента из репозитория.
     *
     * @param boardSize размер доски
     * @return цвет клетки
     */
    suspend fun fetchColorFromRepository(boardSize: Int): AgentColor

    /**
     * Получает стоимость текущей позиции агента из репозитория.
     *
     * @param boardSize размер доски
     * @return стоимость клетки
     */
    suspend fun fetchCostFromRepository(boardSize: Int): Int

    /**
     * Сохраняет текущее состояние агента в репозиторий.
     *
     * @param color цвет клетки
     * @param cost стоимость клетки
     * @param boardSize размер доски
     */
    suspend fun saveStateToRepository(color: AgentColor, cost: Int, boardSize: Int)
}
