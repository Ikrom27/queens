package ru.ikrom.mirea.queens.ui.boards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor

@Composable
fun MiniSquare(
    isDarkSquare: Boolean,
    hasQueen: Boolean = false,
    cellColor: AgentColor = AgentColor.RED,
    cellCost: Int = 1,
    modifier: Modifier = Modifier
) {
    val defaultColor = if (isDarkSquare) darkSquareColor else lightSquareColor
    val cellBackgroundColor = cellColor.getShade(isDarkSquare)

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = cellBackgroundColor)
        }

        if (hasQueen) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.6f)
                    .align(Alignment.Center)
                    .background(Color.Black)
            )
        }

        // Отображение стоимости в правом нижнем углу
        Text(
            text = cellCost.toString(),
            color = if (isDarkSquare) lightSquareColor else darkSquareColor,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 1.dp, bottom = 1.dp)
        )
    }
}

@Composable
fun MiniBoard(
    queens: List<Agent>,
    queenStates: Map<Pair<Int, Int>, AgentColor> = emptyMap(),
    cellCosts: Map<Pair<Int, Int>, Int> = emptyMap(),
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
                        val cellCost = cellCosts[Pair(row, col)] ?: 1

                        MiniSquare(
                            isDarkSquare = isDarkSquare,
                            hasQueen = hasQueen,
                            cellColor = cellColor,
                            cellCost = cellCost,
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