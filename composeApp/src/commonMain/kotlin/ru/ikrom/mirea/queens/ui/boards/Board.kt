package ru.ikrom.mirea.queens.ui.boards

import androidx.compose.runtime.Composable
import ru.ikrom.mirea.queens.ui.states.BoardState

@Composable
fun Board(
    boardState: BoardState,
    pinnedRowsByColumn: Map<Int, Int> = emptyMap(),
    columnPriorities: Map<Int, Int> = emptyMap(),
    onCellClick: ((row: Int, col: Int) -> Unit)? = null
) {
    CommonBoard(
        queens = boardState.queens,
        queenStates = boardState.queenStates,
        cellCosts = boardState.cellCosts,
        boardSize = boardState.boardSize,
        boardSizeDp = 500f,
        showCoordinates = true,
        showAgentNumbers = true,
        showCellCosts = true,
        currentQueen = boardState.currentQueen,
        attackingQueen = boardState.attackingQueen,
        pinnedRowsByColumn = pinnedRowsByColumn,
        columnPriorities = columnPriorities,
        onCellClick = onCellClick
    )
}
