package ru.ikrom.mirea.queens.ui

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
import ru.ikrom.mirea.queens.domain.Queen

@Composable
fun MiniSquare(
    isDarkSquare: Boolean,
    hasQueen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val darkSquareColor = if (isDarkSquare) darkSquareColor else lightSquareColor

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = darkSquareColor)
        }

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
    queens: List<Queen>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (rank in 8 downTo 1) {
                Row(modifier = Modifier.weight(1f)) {
                    for (fileIndex in 0 until 8) {
                        val isDarkSquare = (rank + fileIndex) % 2 == 1
                        val hasQueen = queens.any { it.row+1 == rank && it.col+1 == fileIndex + 1 }

                        MiniSquare(
                            isDarkSquare = isDarkSquare,
                            hasQueen = hasQueen,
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