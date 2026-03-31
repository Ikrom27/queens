package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.ikrom.mirea.queens.presentation.GameViewModel
import ru.ikrom.mirea.queens.ui.boards.Board
import ru.ikrom.mirea.queens.ui.states.BoardState

/**
 * Диалог с полной доской для выбранного решения.
 */
@Composable
fun SolutionDialog(viewModel: GameViewModel) {
    if (!viewModel.showSolutionDialog) return

    val (solution, boardSize, totalCost) = viewModel.selectedSolution ?: return
    val solutionIndex = viewModel.sortedSolutions.indexOf(viewModel.selectedSolution) + 1

    AlertDialog(
        onDismissRequest = { viewModel.dismissSolutionDialog() },
        title = {
            Column {
                Text("Решение $solutionIndex")
                Text(
                    text = "Суммарная стоимость: $totalCost",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .size(400.dp)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Board(BoardState(
                    queens = solution,
                    queenStates = emptyMap(),
                    cellCosts = emptyMap(),
                    currentQueen = null,
                    attackingQueen = null,
                    boardSize = boardSize
                ))
            }
        },
        confirmButton = {
            TextButton(onClick = { viewModel.dismissSolutionDialog() }) {
                Text("Закрыть")
            }
        }
    )
}
