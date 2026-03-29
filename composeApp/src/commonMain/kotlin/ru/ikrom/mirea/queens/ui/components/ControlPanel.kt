package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.presentation.GameViewModel
import ru.ikrom.mirea.queens.ui.enums.AnimationSpeed

/**
 * Левая панель управления игрой.
 * Содержит: ввод размера доски, цвета ферзей, стоимость строк,
 * кнопки управления, выбор скорости, статистику.
 */
@Composable
fun ControlPanel(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    var boardSizeInput by remember { mutableStateOf(GameViewModel.DEFAULT_BOARD_SIZE.toString()) }
    val inputSize = boardSizeInput.toIntOrNull()?.coerceIn(1, GameViewModel.MAX_BOARD_SIZE)
        ?: GameViewModel.DEFAULT_BOARD_SIZE

    // Цвета ферзей: agentColors[i] = цвет ферзя №(i+1)
    val agentColors = remember(inputSize) {
        mutableStateListOf<AgentColor>().also { list ->
            repeat(inputSize) { list.add(AgentColor.RED) }
        }
    }

    // Стоимости строк: rowCosts[i] = стоимость строки i (0 = нижняя)
    val rowCosts = remember(inputSize) {
        mutableStateListOf<Int>().also { list ->
            repeat(inputSize) { list.add(1) }
        }
    }

    LazyColumn(modifier = modifier) {

        // ── Размер доски ─────────────────────────────────────────────────────
        item {
            Text("Размер доски:", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = boardSizeInput,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 2) boardSizeInput = input
                },
                label = { Text("N (1–${GameViewModel.MAX_BOARD_SIZE})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }

        // ── Цвета ферзей ──────────────────────────────────────────────────────
        item {
            Text("Цвета ферзей:", style = MaterialTheme.typography.labelMedium)
            Text(
                text = "Два ферзя одного цвета не могут стоять на одной строке.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
        }
        itemsIndexed(agentColors) { index, color ->
            AgentColorRow(
                agentNumber = index + 1,
                selectedColor = color,
                onColorChange = { agentColors[index] = it }
            )
        }

        item { Spacer(Modifier.height(12.dp)) }

        // ── Стоимость строк ───────────────────────────────────────────────────
        item {
            Text("Стоимость строк:", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
        }
        itemsIndexed(rowCosts) { index, cost ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Строка ${index + 1}:",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(64.dp)
                )
                OutlinedTextField(
                    value = cost.toString(),
                    onValueChange = { input ->
                        val v = input.toIntOrNull()
                        if (v != null && v in 0..999) rowCosts[index] = v
                        else if (input.isEmpty()) rowCosts[index] = 0
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    modifier = Modifier.width(72.dp)
                )
            }
        }

        item {
            Spacer(Modifier.height(12.dp))

            // ── Кнопка запуска ────────────────────────────────────────────────
            Button(
                onClick = {
                    val size = boardSizeInput.toIntOrNull()?.coerceIn(1, GameViewModel.MAX_BOARD_SIZE)
                        ?: GameViewModel.DEFAULT_BOARD_SIZE
                    viewModel.startGame(
                        boardSize = size,
                        agentColors = agentColors.toList(),
                        rowCosts = rowCosts.toList(),
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("▶ Начать игру")
            }

            Spacer(Modifier.height(8.dp))

            // ── Кнопка паузы/продолжения ──────────────────────────────────────
            Button(
                onClick = { viewModel.togglePlayPause() },
                modifier = Modifier.fillMaxWidth(),
                enabled = viewModel.isGameStarted
            ) {
                Text(if (viewModel.isPlaying) "⏸ Пауза" else "▶ Продолжить")
            }

            Spacer(Modifier.height(8.dp))

            // ── Выбор скорости ────────────────────────────────────────────────
            Text("Скорость:", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                AnimationSpeed.entries.forEach { speed ->
                    SpeedChip(
                        speed = speed,
                        isSelected = viewModel.animationSpeedValue == speed,
                        onClick = { viewModel.setAnimationSpeed(speed) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Статистика ────────────────────────────────────────────────────
            Text(
                text = "Найдено решений: ${viewModel.solutions.size}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
