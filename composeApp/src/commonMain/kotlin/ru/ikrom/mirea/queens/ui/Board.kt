package ru.ikrom.mirea.queens.ui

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

@Composable
fun Board(boardState: BoardState) {
    val queens = boardState.queens
    val current = boardState.currentQueen
    val attackingQueen = boardState.attackingQueen
    Box(modifier = Modifier.size(500.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (rank in 8 downTo 1) {
                Row(modifier = Modifier.weight(1f)) {
                    for (fileIndex in 0 until 8) {
                        val file = fileIndex + 1 // преобразуем индекс в номер файла (1-8)
                        val isDarkSquare = (rank + fileIndex) % 2 == 1
                        val hasQueen = queens.any { it.row+1 == rank && it.col+1 == file }

                        // Проверяем, является ли эта клетка текущей позицией
                        val isCurrent = current?.let { it.row+1 == rank && it.col+1 == file } ?: false

                        // Проверяем, является ли эта клетка атакующей королевой
                        val isAttacking = attackingQueen?.let { it.row+1 == rank && it.col+1 == file } ?: false

                        val showTopCoordinate = rank == 8
                        val showLeftCoordinate = fileIndex == 0
                        val topCoordinate = if (showTopCoordinate) file.toString() else ""
                        val leftCoordinate = if (showLeftCoordinate) (8 - rank + 1).toString() else ""

                        Square(
                            isDarkSquare = isDarkSquare,
                            hasQueen = hasQueen,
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
            val color = if (isPlaced) Color.Green
            else if (isAttacking) Color.Red
            else if (isCurrent) Color.Yellow
            else defaultColor
            drawRect(color = color)
        }

        if (hasQueen) {
            Text(
                text = "♛",
                color = Color.Black,
                fontSize = 46.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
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

// Константы для цветов (добавьте в начало файла)
private val darkSquareColor = Color(0xFFB58863)
private val lightSquareColor = Color(0xFFF0D9B5)

