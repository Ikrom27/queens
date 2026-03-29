package ru.ikrom.mirea.queens.ui.boards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.ui.states.BoardState

@Composable
fun Board(boardState: BoardState) {
    val queens = boardState.queens
    val current = boardState.currentQueen
    val attackingQueen = boardState.attackingQueen
    val boardSize = boardState.boardSize

    Box(modifier = Modifier.size(500.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (rank in boardSize downTo 1) {
                Row(modifier = Modifier.weight(1f)) {
                    for (fileIndex in 0 until boardSize) {
                        val file = fileIndex + 1
                        val isDarkSquare = (rank + fileIndex) % 2 == 1
                        val queenOnCell = queens.firstOrNull { it.row + 1 == rank && it.col + 1 == file }
                        val hasQueen = queenOnCell != null

                        val isCurrent = current?.let { it.row + 1 == rank && it.col + 1 == file } ?: false
                        val isAttacking = attackingQueen?.let { it.row + 1 == rank && it.col + 1 == file } ?: false

                        val showTopCoordinate = rank == boardSize
                        val showLeftCoordinate = fileIndex == 0
                        val topCoordinate = if (showTopCoordinate) file.toString() else ""
                        val leftCoordinate = if (showLeftCoordinate) (boardSize - rank + 1).toString() else ""

                        Square(
                            isDarkSquare = isDarkSquare,
                            hasQueen = hasQueen,
                            agentNumber = queenOnCell?.agentNumber,
                            queenColor = queenOnCell?.color,
                            showTopCoordinate = showTopCoordinate,
                            showLeftCoordinate = showLeftCoordinate,
                            topCoordinate = topCoordinate,
                            leftCoordinate = leftCoordinate,
                            isAttacking = isAttacking,
                            isCurrent = isCurrent,
                            isPlaced = isCurrent && attackingQueen == null,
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

@Composable
fun Square(
    isDarkSquare: Boolean,
    hasQueen: Boolean = false,
    agentNumber: Int? = null,
    queenColor: AgentColor? = null,
    showTopCoordinate: Boolean = false,
    showLeftCoordinate: Boolean = false,
    topCoordinate: String = "",
    leftCoordinate: String = "",
    isAttacking: Boolean = false,
    isCurrent: Boolean = false,
    isPlaced: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val defaultColor = if (isDarkSquare) darkSquareColor else lightSquareColor
            val color = when {
                isPlaced    -> Color.Green
                isAttacking -> Color.Red
                isCurrent   -> Color.Yellow
                else        -> defaultColor
            }
            drawRect(color = color)
        }

        if (hasQueen) {
            // Цвет иконки ферзя отражает цвет агента
            val iconColor = when (queenColor) {
                AgentColor.RED   -> Color(0xFFCC0000)
                AgentColor.GREEN -> Color(0xFF006600)
                AgentColor.BLUE  -> Color(0xFF0000CC)
                null             -> Color.Black
            }
            Text(
                text = "♛",
                color = iconColor,
                fontSize = 46.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Номер агента — в правом верхнем углу
        if (hasQueen && agentNumber != null) {
            Text(
                text = agentNumber.toString(),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
            )
        }

        if (showTopCoordinate && topCoordinate.isNotEmpty()) {
            Text(
                text = topCoordinate,
                color = if (isDarkSquare) lightSquareColor else darkSquareColor,
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
            )
        }

        if (showLeftCoordinate && leftCoordinate.isNotEmpty()) {
            Text(
                text = leftCoordinate,
                color = if (isDarkSquare) lightSquareColor else darkSquareColor,
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 2.dp)
            )
        }
    }
}

private val darkSquareColor = Color(0xFFB58863)
private val lightSquareColor = Color(0xFFF0D9B5)
