package ru.ikrom.mirea.queens.domain

interface Agent {
    val agentNumber: Int
    var row: Int
    val col: Int
    var prevQueen: Agent?
    fun checkUnderAttack(): Agent?
    fun checkUnderAttack(nextRow: Int, nextCol: Int): Agent?
}
