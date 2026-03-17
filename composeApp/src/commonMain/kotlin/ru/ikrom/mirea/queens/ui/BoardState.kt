package ru.ikrom.mirea.queens.ui

import ru.ikrom.mirea.queens.domain.Queen

data class BoardState(
    val queens: List<Queen>,
    val currentQueen: Queen?,
    val attackingQueen: Queen?,
)
