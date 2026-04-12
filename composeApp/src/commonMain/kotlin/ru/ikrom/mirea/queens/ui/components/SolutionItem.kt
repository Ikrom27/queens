package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.ui.boards.MiniBoard

@Composable
fun SolutionItem(
    index: Int,
    solution: List<Agent>,
    boardSize: Int,
    totalCost: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Создаем карты цветов и стоимостей для миниатюры на основе решения
    val queenStates = solution.associate { agent ->
        Pair(agent.row, agent.col) to AgentColor.RED // По умолчанию красный, можно настроить
    }
    
    // Создаем карту стоимостей на основе позиций ферзей
    val cellCosts = solution.associate { agent ->
        Pair(agent.row, agent.col) to 1 // По умолчанию стоимость 1, можно настроить
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                if (isSelected) Color.LightGray
                else MaterialTheme.colorScheme.surface
            )
            .padding(8.dp)
    ) {
        Text(
            text = "Вариант ${index + 1}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Стоимость: $totalCost",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        MiniBoard(
            queens = solution,
            queenStates = queenStates,
            cellCosts = cellCosts,
            boardSize = boardSize,
            modifier = Modifier
                .size(72.dp)
                .align(Alignment.CenterHorizontally)
        )
    }
}
