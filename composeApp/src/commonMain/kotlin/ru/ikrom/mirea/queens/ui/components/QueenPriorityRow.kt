package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Строка таблицы приоритетов.
 * Показывает: "♛ N  приор: [−] P [+]"
 * где N — номер агента, P — его приоритет.
 * Ферзь с наибольшим приоритетом размещается первым (левее на доске).
 */
@Composable
fun QueenPriorityRow(
    agentNumber: Int,
    priority: Int,
    maxPriority: Int,
    onPriorityChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "♛",
            fontSize = 16.sp,
            modifier = Modifier.width(20.dp)
        )
        Text(
            text = "$agentNumber",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(20.dp)
        )
        Text(
            text = "приор:",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(44.dp)
        )
        // Кнопка уменьшения приоритета
        Box(
            modifier = Modifier
                .size(24.dp)
                .clickable {
                    val newVal = if (priority > 1) priority - 1 else maxPriority
                    onPriorityChange(newVal)
                }
                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center
        ) {
            Text("−", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            text = priority.toString(),
            modifier = Modifier
                .width(32.dp)
                .padding(horizontal = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.tertiary
        )
        // Кнопка увеличения приоритета
        Box(
            modifier = Modifier
                .size(24.dp)
                .clickable {
                    val newVal = if (priority < maxPriority) priority + 1 else 1
                    onPriorityChange(newVal)
                }
                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center
        ) {
            Text("+", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
