package ru.ikrom.mirea.queens.ui.boards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor

@Composable
fun MiniSquare(
    isDarkSquare: Boolean,
    hasQueen: Boolean = false,
    cellColor: AgentColor = AgentColor.RED,
    modifier: Modifier = Modifier
) {
    val darkSquareColor = if (isDarkSquare) darkSquareColor else lightSquareColor

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = darkSquareColor)
        }

        // Цветовой индикатор в левом верхнем углу
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxSize(0.3f)
                .background(
                    when (cellColor) {
                        AgentColor.RED -> Color.Red
                        AgentColor.GREEN -> Color.Green
                        AgentColor.BLUE -> Color.Blue
                    }
                )
        )

        if (hasQueen) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.6f)
                    .align(Alignment.Center)
                    .background(Color.Black)
            )
        }
    }
}

@Composable
fun MiniBoard(
    queens: List<Agent>,
    queenStates: Map<Pair<Int, Int>, AgentColor> = emptyMap(),
    boardSize: Int = 8,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (rank in boardSize downTo 1) {
                Row(modifier = Modifier.weight(1f)) {
                    for (fileIndex in 0 until boardSize) {
                        val row = rank - 1
                        val col = fileIndex
                        val isDarkSquare = (rank + fileIndex) % 2 == 1
                        val hasQueen = queens.any { it.row == row && it.col == col }
                        val cellColor = queenStates[Pair(row, col)] ?: AgentColor.RED

                        MiniSquare(
                            isDarkSquare = isDarkSquare,
                            hasQueen = hasQueen,
                            cellColor = cellColor,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

private val darkSquareColor = Color(0xFFB58863)
private val lightSquareColor = Color(0xFFF0D9B5)