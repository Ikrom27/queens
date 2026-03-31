package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.ikrom.mirea.queens.domain.AgentColor

@Composable
fun ColorSelectionDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    onColorSelected: (AgentColor) -> Unit
) {
    if (!showDialog) return
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выберите цвет клетки") },
        text = {
            Column {
                Text("Выберите цвет для этой клетки:", modifier = Modifier.padding(bottom = 16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ColorOption(
                        color = Color.Red,
                        label = "Красный",
                        agentColor = AgentColor.RED,
                        onColorSelected = onColorSelected
                    )
                    ColorOption(
                        color = Color.Green,
                        label = "Зеленый",
                        agentColor = AgentColor.GREEN,
                        onColorSelected = onColorSelected
                    )
                    ColorOption(
                        color = Color.Blue,
                        label = "Синий",
                        agentColor = AgentColor.BLUE,
                        onColorSelected = onColorSelected
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun ColorOption(
    color: Color,
    label: String,
    agentColor: AgentColor,
    onColorSelected: (AgentColor) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onColorSelected(agentColor) }
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color)
                .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}