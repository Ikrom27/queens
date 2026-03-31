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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.domain.AgentColor

@Composable
fun ColorSelectionDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    onStateSelected: (AgentColor, Int) -> Unit
) {
    if (!showDialog) return
    
    var selectedColor by remember { mutableStateOf(AgentColor.RED) }
    var costInput by remember { mutableStateOf("50") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { },
        text = {
            Column {
                // Цветовые опции
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ColorOption(
                        color = Color(0xFFE53935),
                        agentColor = AgentColor.RED,
                        isSelected = selectedColor == AgentColor.RED,
                        onColorSelected = { selectedColor = it }
                    )
                    ColorOption(
                        color = Color(0xFF43A047),
                        agentColor = AgentColor.GREEN,
                        isSelected = selectedColor == AgentColor.GREEN,
                        onColorSelected = { selectedColor = it }
                    )
                    ColorOption(
                        color = Color(0xFF1E88E5),
                        agentColor = AgentColor.BLUE,
                        isSelected = selectedColor == AgentColor.BLUE,
                        onColorSelected = { selectedColor = it }
                    )
                }
                
                // Поле ввода стоимости
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Стоимость (1-100):",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    BasicTextField(
                        value = costInput,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || newValue.toIntOrNull() != null) {
                                costInput = newValue
                            }
                        },
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            fontSize = 16.sp
                        ),
                        modifier = Modifier
                            .size(80.dp, 48.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                2.dp,
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { 
                val cost = costInput.toIntOrNull() ?: 1
                onStateSelected(selectedColor, cost)
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun ColorOption(
    color: Color,
    agentColor: AgentColor,
    isSelected: Boolean,
    onColorSelected: (AgentColor) -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .clickable { onColorSelected(agentColor) }
    )
}