package ru.ikrom.mirea.queens.ui

import ru.ikrom.mirea.queens.domain.Agent

data class BoardState(
    val queens: List<Agent>,
    val currentQueen: Agent?,
    val attackingQueen: Agent?,
)
