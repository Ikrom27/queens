package ru.ikrom.mirea.queens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.ikrom.mirea.queens.domain.IRepository
import ru.ikrom.mirea.queens.domain.RepositoryInMemory
import ru.ikrom.mirea.queens.presentation.GameViewModel
import ru.ikrom.mirea.queens.ui.boards.Board
import ru.ikrom.mirea.queens.ui.components.ColorSelectionDialog
import ru.ikrom.mirea.queens.ui.components.ControlPanel
import ru.ikrom.mirea.queens.ui.components.SolutionDialog
import ru.ikrom.mirea.queens.ui.components.SolutionPanel

@Composable
@Preview
fun App(
    repository: IRepository = RepositoryInMemory(),
    viewModelOverride: GameViewModel? = null
) {
    val viewModel = viewModelOverride ?: remember { GameViewModel(repository) }

    SolutionDialog(viewModel = viewModel)

    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                ControlPanel(
                    viewModel = viewModel,
                    modifier = Modifier
                        .padding(16.dp)
                        .width(220.dp)
                )

                Box(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Board(
                        boardState = viewModel.boardState,
                        pinnedRowsByColumn = viewModel.pinnedRowsByColumn,
                        columnPriorities = viewModel.columnPriorities,
                        onCellClick = { row, col -> viewModel.onCellClick(row, col) }
                    )
                }

                SolutionPanel(
                    viewModel = viewModel,
                    modifier = Modifier
                        .width(200.dp)
                        .fillMaxHeight()
                        .padding(start = 16.dp)
                )
            }

            val selected = viewModel.selectedCellForColor
            val dialogPriority = selected?.second?.let { viewModel.priorityForColumn(it) } ?: 1
            val dialogPin = selected?.let { (r, c) -> viewModel.pinnedRowsByColumn[c] == r } ?: false
            ColorSelectionDialog(
                showDialog = viewModel.showColorSelectionDialog,
                initialPriority = dialogPriority,
                initialPin = dialogPin,
                onDismiss = { viewModel.dismissColorSelectionDialog() },
                onStateSelected = { color, cost, priority, pin ->
                    viewModel.setCellState(color, cost, priority, pin)
                }
            )
        }
    }
}
