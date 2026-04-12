package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.ikrom.mirea.queens.presentation.GameViewModel

/**
 * Правая панель со списком найденных решений.
 * Поддерживает сортировку по стоимости (возр./убыв.).
 */
@Composable
fun SolutionPanel(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // ── Заголовок + кнопка сортировки ────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Решения",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { viewModel.toggleSortOrder() },
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Text(
                    text = if (viewModel.sortAscending) "↑ Стоим." else "↓ Стоим.",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            itemsIndexed(viewModel.sortedSolutions) { index, triple ->
                val (solution, boardSize, totalCost) = triple
                // Find the original index in the unsorted solutions list
                val originalIndex = viewModel.solutions.indexOf(triple)
                SolutionItem(
                    index = originalIndex,
                    solution = solution,
                    boardSize = boardSize,
                    totalCost = totalCost,
                    isSelected = viewModel.selectedSolution == triple,
                    queenStates = viewModel.boardState.queenStates,
                    cellCosts = viewModel.boardState.cellCosts,
                    onClick = { viewModel.selectSolution(triple) }
                )
            }
        }
    }
}
