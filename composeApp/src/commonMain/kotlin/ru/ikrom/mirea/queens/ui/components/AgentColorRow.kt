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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.domain.AgentColor

/** Строка настройки цвета агента: "♛ N  [R] [G] [B]" */
@Composable
fun AgentColorRow(
    agentNumber: Int,
    selectedColor: AgentColor,
    onColorChange: (AgentColor) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "♛", fontSize = 14.sp, modifier = Modifier.width(18.dp))
        Text(
            text = "$agentNumber",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(22.dp)
        )
        Spacer(Modifier.width(4.dp))
        AgentColor.entries.forEach { color ->
            val isSelected = color == selectedColor
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .padding(2.dp)
                    .background(agentColorToUiColor(color), MaterialTheme.shapes.small)
                    .then(
                        if (isSelected) Modifier.border(2.dp, Color.Black, MaterialTheme.shapes.small)
                        else Modifier
                    )
                    .clickable { onColorChange(color) }
            )
        }
    }
}

internal fun agentColorToUiColor(color: AgentColor): Color = when (color) {
    AgentColor.RED   -> Color(0xFFE53935)
    AgentColor.GREEN -> Color(0xFF43A047)
    AgentColor.BLUE  -> Color(0xFF1E88E5)
}
