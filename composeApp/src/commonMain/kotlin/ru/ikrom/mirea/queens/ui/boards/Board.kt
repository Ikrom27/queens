package ru.ikrom.mirea.queens.ui.boards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.ui.states.BoardState

@Composable
fun Board(
    boardState: BoardState,
    onCellClick: ((row: Int, col: Int) -> Unit)? = null
) {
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
                        val row = rank - 1
                        val col = file - 1
                        val isDarkSquare = (rank + fileIndex) % 2 == 1
                        val queenOnCell = queens.firstOrNull { it.row == row && it.col == col }
                        val hasQueen = queenOnCell != null

                        val isCurrent = current?.let { it.row == row && it.col == col } ?: false
                        val isAttacking = attackingQueen?.let { it.row == row && it.col == col } ?: false

                        val showTopCoordinate = rank == boardSize
                        val showLeftCoordinate = fileIndex == 0
                        val topCoordinate = if (showTopCoordinate) file.toString() else ""
                        val leftCoordinate = if (showLeftCoordinate) (boardSize - rank + 1).toString() else ""

                        Square(
                            isDarkSquare = isDarkSquare,
                            hasQueen = hasQueen,
                            agentNumber = queenOnCell?.agentNumber,
                            cellColor = boardState.getCellColor(row, col),
                            cellCost = boardState.getCellCost(row, col),
                            showTopCoordinate = showTopCoordinate,
                            showLeftCoordinate = showLeftCoordinate,
                            topCoordinate = topCoordinate,
                            leftCoordinate = leftCoordinate,
                            isAttacking = isAttacking,
                            isCurrent = isCurrent,
                            isPlaced = isCurrent && attackingQueen == null,
                            onClick = { onCellClick?.invoke(row, col) },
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
    cellColor: AgentColor = AgentColor.RED,
    cellCost: Int = 1,
    showTopCoordinate: Boolean = false,
    showLeftCoordinate: Boolean = false,
    topCoordinate: String = "",
    leftCoordinate: String = "",
    isAttacking: Boolean = false,
    isCurrent: Boolean = false,
    isPlaced: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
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

        // Цветовой индикатор в левом верхнем углу
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(2.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(
                    when (cellColor) {
                        AgentColor.RED -> Color.Red
                        AgentColor.GREEN -> Color.Green
                        AgentColor.BLUE -> Color.Blue
                    }
                )
        )

        if (hasQueen) {
            // Цвет иконки ферзя теперь всегда черный, так как цвет привязан к клетке
            Text(
                text = "♛",
                color = Color.Black,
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

        // Отображение стоимости в нижней части клетки по центру
        Text(
            text = cellCost.toString(),
            color = if (isDarkSquare) lightSquareColor else darkSquareColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        )
    }
}

private val darkSquareColor = Color(0xFFB58863)
private val lightSquareColor = Color(0xFFF0D9B5)
