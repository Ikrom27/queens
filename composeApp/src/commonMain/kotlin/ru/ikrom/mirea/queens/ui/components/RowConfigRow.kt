package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.domain.AgentColor

/**
 * Строка настройки строки доски: "Строка N  стоимость [___]  [R] [G] [B]"
 */
@Composable
fun RowConfigRow(
    rowIndex: Int,          // 0-based
    cost: Int,
    color: AgentColor,
    onCostChange: (Int) -> Unit,
    onColorChange: (AgentColor) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Стр.${rowIndex + 1}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(44.dp)
        )
        Spacer(Modifier.width(4.dp))
        OutlinedTextField(
            value = cost.toString(),
            onValueChange = { input ->
                val v = input.toIntOrNull()
                if (v != null && v in 0..999) onCostChange(v)
                else if (input.isEmpty()) onCostChange(0)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            modifier = Modifier.width(56.dp)
        )
        Spacer(Modifier.width(6.dp))
        AgentColor.entries.forEach { c ->
            val isSelected = c == color
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .padding(2.dp)
                    .background(agentColorToUiColor(c), MaterialTheme.shapes.small)
                    .then(
                        if (isSelected) Modifier.border(2.dp, Color.Black, MaterialTheme.shapes.small)
                        else Modifier
                    )
                    .clickable { onColorChange(c) }
            )
        }
    }
}
