package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.presentation.GameViewModel
import ru.ikrom.mirea.queens.ui.enums.AnimationSpeed

/**
 * Левая панель управления игрой.
 * Содержит: ввод размера доски, таблицу приоритетов, кнопки управления,
 * выбор скорости, статистику и порядок расстановки.
 */
@Composable
fun ControlPanel(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    // Локальное состояние ввода (не хранится в ViewModel — это UI-состояние)
    var boardSizeInput by remember { mutableStateOf(GameViewModel.DEFAULT_BOARD_SIZE.toString()) }
    val inputSize = boardSizeInput.toIntOrNull()?.coerceIn(1, GameViewModel.MAX_BOARD_SIZE)
        ?: GameViewModel.DEFAULT_BOARD_SIZE

    // Приоритеты ферзей: queenPriorities[i] = приоритет ферзя №(i+1)
    // По умолчанию: ферзь №1 — наивысший приоритет (= N), ферзь №N — наименьший (= 1)
    val queenPriorities = remember(inputSize) {
        mutableStateListOf<Int>().also { list ->
            list.addAll((inputSize downTo 1).toList())
        }
    }

    Column(modifier = modifier) {
        // ── Размер доски ─────────────────────────────────────────────────────
        Text("Размер доски:", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = boardSizeInput,
            onValueChange = { input ->
                if (input.all { it.isDigit() } && input.length <= 2) {
                    boardSizeInput = input
                }
            },
            label = { Text("N (1–${GameViewModel.MAX_BOARD_SIZE})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Таблица приоритетов ───────────────────────────────────────────────
        Text("Приоритеты ферзей:", style = MaterialTheme.typography.labelMedium)
        Text(
            text = "Больший приоритет → левее на доске.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 300.dp)
        ) {
            items(inputSize) { agentIndex ->
                QueenPriorityRow(
                    agentNumber = agentIndex + 1,
                    priority = queenPriorities.getOrElse(agentIndex) { inputSize - agentIndex },
                    maxPriority = inputSize,
                    onPriorityChange = { newPriority ->
                        if (agentIndex < queenPriorities.size) {
                            queenPriorities[agentIndex] = newPriority
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── Кнопка запуска ────────────────────────────────────────────────────
        Button(
            onClick = {
                val size = boardSizeInput.toIntOrNull()?.coerceIn(1, GameViewModel.MAX_BOARD_SIZE)
                    ?: GameViewModel.DEFAULT_BOARD_SIZE
                // Сортируем агентов по убыванию приоритета → порядок расстановки
                val priorities = (0 until size).map { i ->
                    queenPriorities.getOrElse(i) { size - i }
                }
                val agentsByPriority = (0 until size)
                    .sortedByDescending { priorities.getOrElse(it) { 0 } }
                    .map { it + 1 }
                viewModel.startGame(size, agentsByPriority)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("▶ Начать игру")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ── Кнопка паузы/продолжения ──────────────────────────────────────────
        Button(
            onClick = { viewModel.togglePlayPause() },
            modifier = Modifier.fillMaxWidth(),
            enabled = viewModel.isGameStarted
        ) {
            Text(if (viewModel.isPlaying) "⏸ Пауза" else "▶ Продолжить")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ── Выбор скорости ────────────────────────────────────────────────────
        Text("Скорость:", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            AnimationSpeed.values().forEach { speed ->
                SpeedChip(
                    speed = speed,
                    isSelected = viewModel.animationSpeedValue == speed,
                    onClick = { viewModel.setAnimationSpeed(speed) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Статистика ────────────────────────────────────────────────────────
        Text(
            text = "Найдено решений: ${viewModel.solutions.size}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )

        // ── Порядок расстановки (после создания агентов) ──────────────────────
        if (viewModel.createdAgents.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Порядок расстановки:",
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            viewModel.createdAgents.forEachIndexed { colIndex, agentNum ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 1.dp)
                ) {
                    Text(
                        text = "Столбец ${colIndex + 1}:",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(72.dp)
                    )
                    Text(text = "♛", fontSize = 14.sp)
                    Text(
                        text = " №$agentNum",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
