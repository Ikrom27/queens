package ru.ikrom.mirea.queens.ui.boards

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor

@Composable
fun MiniBoard(
    queens: List<Agent>,
    queenStates: Map<Pair<Int, Int>, AgentColor> = emptyMap(),
    cellCosts: Map<Pair<Int, Int>, Int> = emptyMap(),
    boardSize: Int = 8,
    modifier: Modifier = Modifier
) {
    CommonBoard(
        queens = queens,
        queenStates = queenStates,
        cellCosts = cellCosts,
        boardSize = boardSize,
        boardSizeDp = 72f,
        showCoordinates = false,
        showAgentNumbers = false,
        showCellCosts = false,
        useSquareForQueen = true,
        modifier = modifier
    )
}