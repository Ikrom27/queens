package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import ru.ikrom.mirea.queens.presentation.GameViewModel
import ru.ikrom.mirea.queens.ui.boards.CommonBoard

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
            CommonBoard(
                queens = solution,
                queenStates = viewModel.boardState.queenStates,
                cellCosts = viewModel.boardState.cellCosts,
                boardSize = boardSize,
                boardSizeDp = 468f,
                showCoordinates = true,
                showAgentNumbers = true,
                showCellCosts = true,
                columnPriorities = viewModel.columnPriorities
            )
        },
        confirmButton = {
            TextButton(onClick = { viewModel.dismissSolutionDialog() }) {
                Text("Закрыть")
            }
        }
    )
}
