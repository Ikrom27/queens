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
import ru.ikrom.mirea.queens.domain.Agent
import ru.ikrom.mirea.queens.domain.AgentColor
import kotlin.math.max

@Composable
fun CommonBoard(
    queens: List<Agent>,
    queenStates: Map<Pair<Int, Int>, AgentColor> = emptyMap(),
    cellCosts: Map<Pair<Int, Int>, Int> = emptyMap(),
    boardSize: Int = 8,
    boardSizeDp: Float = 500f,
    showCoordinates: Boolean = true,
    showAgentNumbers: Boolean = true,
    showCellCosts: Boolean = true,
    currentQueen: Agent? = null,
    attackingQueen: Agent? = null,
    useSquareForQueen: Boolean = false,
    onCellClick: ((row: Int, col: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(boardSizeDp.dp)) {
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

                        val isCurrent = currentQueen?.let { it.row == row && it.col == col } ?: false
                        val isAttacking = attackingQueen?.let { it.row == row && it.col == col } ?: false

                        val showTopCoordinate = showCoordinates && rank == boardSize
                        val showLeftCoordinate = showCoordinates && fileIndex == 0
                        val topCoordinate = if (showTopCoordinate) file.toString() else ""
                        val leftCoordinate = if (showLeftCoordinate) (boardSize - rank + 1).toString() else ""

                        CommonSquare(
                            isDarkSquare = isDarkSquare,
                            hasQueen = hasQueen,
                            agentNumber = queenOnCell?.agentNumber,
                            cellColor = queenStates[Pair(row, col)] ?: AgentColor.RED,
                            cellCost = cellCosts[Pair(row, col)] ?: 1,
                            showTopCoordinate = showTopCoordinate,
                            showLeftCoordinate = showLeftCoordinate,
                            topCoordinate = topCoordinate,
                            leftCoordinate = leftCoordinate,
                            isAttacking = isAttacking,
                            isCurrent = isCurrent,
                            isPlaced = isCurrent && attackingQueen == null,
                            boardSize = boardSize,
                            boardSizeDp = boardSizeDp,
                            showAgentNumbers = showAgentNumbers,
                            showCellCosts = showCellCosts,
                            useSquareForQueen = useSquareForQueen,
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
fun CommonSquare(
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
    boardSize: Int,
    boardSizeDp: Float,
    showAgentNumbers: Boolean = true,
    showCellCosts: Boolean = true,
    useSquareForQueen: Boolean = false,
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
                else        -> cellColor.getShade(isDarkSquare)
            }
            drawRect(color = color)
        }

        if (hasQueen) {
            if (useSquareForQueen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.6f)
                        .align(Alignment.Center)
                        .background(Color.Black)
                )
            } else {
                val cellSize = boardSizeDp.dp / max(1, boardSize)
                val queenSize = cellSize * 0.6f
                Text(
                    text = "♛",
                    color = Color.Black,
                    fontSize = (queenSize.value * 1.5).sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        if (hasQueen && agentNumber != null && showAgentNumbers) {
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

        if (showCellCosts) {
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
}

private val darkSquareColor = Color(0xFFB58863)
private val lightSquareColor = Color(0xFFF0D9B5)
