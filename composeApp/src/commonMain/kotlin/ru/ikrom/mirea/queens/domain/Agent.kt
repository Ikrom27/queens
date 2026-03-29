package ru.ikrom.mirea.queens.domain

interface Agent {
    val agentNumber: Int
    val row: Int
    val col: Int
    val prevQueen: Agent?
    fun checkUnderAttack(): Agent?
    fun checkUnderAttack(nextRow: Int, nextCol: Int): Agent?
}