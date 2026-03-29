package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.ikrom.mirea.queens.presentation.GameViewModel

/**
 * Правая панель со списком найденных решений.
 * При нажатии на решение открывается диалог с полной доской.
 */
@Composable
fun SolutionPanel(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        itemsIndexed(viewModel.solutions) { index, pair ->
            SolutionItem(
                index = index,
                solution = pair.first,
                boardSize = pair.second,
                isSelected = viewModel.selectedSolution == pair,
                onClick = { viewModel.selectSolution(pair) }
            )
        }
    }
}
