package ru.ikrom.mirea.queens.domain

import androidx.compose.ui.graphics.Color

enum class AgentColor(
    val label: String,
    val lightShade: Color,
    val darkShade: Color
) {
    RED(
        label = "Красный",
        lightShade = Color(0xfff0d9b5), // Tan
        darkShade = Color(0xFFA57A58)   // SaddleBrown
    ),
    GREEN(
        label = "Зелёный",
        lightShade = Color(0xFFB5F0BB), // LightGreen
        darkShade = Color(0xFF5C8D4F)   // DarkOliveGreen
    ),
    BLUE(
        label = "Синий",
        lightShade = Color(0xFFADD8E6), // LightBlue
        darkShade = Color(0xFF396A92)   // SteelBlue
    );

    fun getShade(isDarkSquare: Boolean): Color = if (isDarkSquare) darkShade else lightShade
}
