package ru.ikrom.mirea.queens.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
 * Содержит: ввод размера доски, цвета ферзей,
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

        item {
            Spacer(Modifier.height(12.dp))

            // ── Кнопки управления ──────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Кнопка рестарта (занимает все доступное пространство, с закругленными углами, без текста)
                Button(
                    onClick = {
                        val size = boardSizeInput.toIntOrNull()?.coerceIn(1, GameViewModel.MAX_BOARD_SIZE)
                            ?: GameViewModel.DEFAULT_BOARD_SIZE
                        viewModel.startGame(boardSize = size)
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "↻",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Кнопка паузы/продолжения (занимает все доступное пространство, с закругленными углами, без текста)
                Button(
                    onClick = { viewModel.togglePlayPause() },
                    modifier = Modifier.weight(1f),
                    enabled = viewModel.isGameStarted,
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (viewModel.isPlaying) "⏸" else "▶",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Кнопка скорости (занимает все доступное пространство, с закругленными углами, без текста)
                Button(
                    onClick = {
                        // Циклическое переключение скорости
                        val speeds = AnimationSpeed.entries
                        val currentIndex = speeds.indexOf(viewModel.animationSpeedValue)
                        val nextIndex = (currentIndex + 1) % speeds.size
                        viewModel.setAnimationSpeed(speeds[nextIndex])
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = when (viewModel.animationSpeedValue) {
                            AnimationSpeed.SLOW -> "🐢"
                            AnimationSpeed.MEDIUM -> "🚶"
                            AnimationSpeed.FAST -> "🐇"
                        },
                        fontSize = 24.sp
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Отображение текущей скорости текстом
            Text(
                text = "Скорость: ${viewModel.animationSpeedValue.displayName}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // Кнопка сброса на дефолтные значения
            Button(
                onClick = {
                    viewModel.reset()
                    boardSizeInput = GameViewModel.DEFAULT_BOARD_SIZE.toString()
                },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "🔄 Сброс",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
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
