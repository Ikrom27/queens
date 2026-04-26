package ru.ikrom.mirea.queens.domain

data class QueenState(
    val row: Int,
    val col: Int,
    val color: AgentColor = AgentColor.RED,
    val cost: Int = 1
)
