package ru.ikrom.mirea.queens.domain

interface Agent {
    val agentNumber: Int
    var row: Int
    val col: Int
    var prevQueen: Agent?
    val repository: IRepository

    fun getCurrentColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor
    fun checkUnderAttack(queenStates: Map<Pair<Int, Int>, AgentColor>): Agent?
    fun checkUnderAttack(
        nextRow: Int,
        nextCol: Int,
        nextColor: AgentColor,
        queenStates: Map<Pair<Int, Int>, AgentColor>
    ): Agent?

    suspend fun fetchColorFromRepository(boardSize: Int): AgentColor
    suspend fun fetchCostFromRepository(boardSize: Int): Int
    suspend fun saveStateToRepository(color: AgentColor, cost: Int, boardSize: Int)
}
