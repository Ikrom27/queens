package ru.ikrom.mirea.queens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.Game
import ru.ikrom.mirea.queens.ui.Board
import ru.ikrom.mirea.queens.ui.BoardState
import ru.ikrom.mirea.queens.ui.MiniBoard

@Composable
@Preview
fun App() {
    val game = remember { Game() }
    var boardState by remember { mutableStateOf(BoardState(emptyList(), null, null)) }
    var solutions by remember { mutableStateOf(listOf<List<Agent>>()) }
    var selectedSolution by remember { mutableStateOf<List<Agent>?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    // Состояния управления
    var isPlaying by remember { mutableStateOf(true) }
    var animationSpeed by remember { mutableStateOf(AnimationSpeed.MEDIUM) }
    var currentDelay by remember { mutableStateOf(200L) }

    // Обновляем текущую задержку при изменении скорости
    LaunchedEffect(animationSpeed) {
        currentDelay = when (animationSpeed) {
            AnimationSpeed.SLOW -> 1000L
            AnimationSpeed.MEDIUM -> 200L
            AnimationSpeed.FAST -> 10L
        }
    }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            withContext(Dispatchers.Default) {
                game.start(
                    boardSize = 8,
                    onSolutionFound = { queens ->
                        solutions = solutions + listOf(queens)
                    },
                    onBoardUpdate = { state ->
                        boardState = state
                        delay(currentDelay)
                        // Проверяем, не поставили ли паузу во время задержки
                        if (!isPlaying) return@start
                    }
                )
            }
        }
    }

    // Диалоговое окно
    if (showDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    "Решение ${selectedSolution?.let { solutions.indexOf(it) + 1 } ?: 0}"
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .size(400.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    selectedSolution?.let { solution ->
                        Board(BoardState(solution, null, null))
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showDialog = false }
                ) {
                    Text("Закрыть")
                }
            }
        )
    }

    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Панель управления
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .width(200.dp)
                ) {
                    // Кнопка паузы/продолжения
                    Button(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isPlaying) "Пауза" else "Продолжить")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Выбор скорости
                    Text("Скорость:", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        AnimationSpeed.values().forEach { speed ->
                            SpeedChip(
                                speed = speed,
                                isSelected = animationSpeed == speed,
                                onClick = {
                                    animationSpeed = speed
                                    // Можно продолжить автоматически при смене скорости
                                    isPlaying = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Статистика
                    Text(
                        text = "Найдено решений: ${solutions.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Board(boardState)
                }

                LazyColumn(
                    modifier = Modifier
                        .width(200.dp)
                        .fillMaxHeight()
                        .padding(start = 16.dp)
                ) {
                    itemsIndexed(solutions) { index, solution ->
                        SolutionItem(
                            index = index,
                            solution = solution,
                            isSelected = selectedSolution == solution,
                            onClick = {
                                selectedSolution = solution
                                showDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
}

// Перечисление для скоростей
enum class AnimationSpeed {
    SLOW, MEDIUM, FAST
}

// Компонент для кнопки скорости
@Composable
fun SpeedChip(
    speed: AnimationSpeed,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speedText = when (speed) {
        AnimationSpeed.SLOW -> "Медл"
        AnimationSpeed.MEDIUM -> "Сред"
        AnimationSpeed.FAST -> "Быстро"
    }

    val delayText = when (speed) {
        AnimationSpeed.SLOW -> "1000мс"
        AnimationSpeed.MEDIUM -> "200мс"
        AnimationSpeed.FAST -> "10мс"
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .clickable(onClick = onClick)
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.small
            )
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = speedText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = delayText,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SolutionItem(
    index: Int,
    solution: List<Agent>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp)
            .background(
                if (isSelected) Color.LightGray
                else MaterialTheme.colorScheme.surface
            )
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = "Вариант ${index + 1}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            MiniBoard(
                queens = solution,
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}
