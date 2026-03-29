package ru.ikrom.mirea.queens.ui.states

import ru.ikrom.mirea.queens.domain.Agent

data class BoardState(
    val queens: List<Agent>,
    val currentQueen: Agent?,
    val attackingQueen: Agent?,
    val boardSize: Int = 8,
)
