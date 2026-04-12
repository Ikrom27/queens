package ru.ikrom.mirea.queens.domain

import androidx.compose.ui.graphics.Color

/**
 * Цвет агента (ферзя) и строки.
 * Агент может быть размещён только на строке того же цвета.
 *
 * Каждый цвет имеет два оттенка: светлый (для светлых клеток) и темный (для темных клеток).
 */
enum class AgentColor(val label: String, val lightShade: Color, val darkShade: Color) {
    /**
     * Красный цвет - похожие на коричневые оттенки
     * Светлый: светло-коричневый (#D2B48C)
     * Темный: темно-коричневый (#8B4513)
     */
    RED(
        label = "Красный",
        lightShade = Color(0xfff0d9b5), // Tan
        darkShade = Color(0xFFA57A58)   // SaddleBrown
    ),

    /**
     * Зеленый цвет - болотный для темных клеток и бледно-зеленый для светлых
     * Светлый: бледно-зеленый (#90EE90)
     * Темный: болотный (#556B2F)
     */
    GREEN(
        label = "Зелёный",
        lightShade = Color(0xFFB5F0BB), // LightGreen
        darkShade = Color(0xFF5C8D4F)   // DarkOliveGreen
    ),

    /**
     * Синий цвет - лазуритный для темных клеток и бледный для светлых
     * Светлый: бледно-голубой (#ADD8E6)
     * Темный: лазуритный (#4682B4)
     */
    BLUE(
        label = "Синий",
        lightShade = Color(0xFFADD8E6), // LightBlue
        darkShade = Color(0xFF396A92)   // SteelBlue
    );

    /**
     * Возвращает оттенок в зависимости от типа клетки (светлая или темная)
     *
     * @param isDarkSquare true для темной клетки, false для светлой
     * @return соответствующий оттенок цвета
     */
    fun getShade(isDarkSquare: Boolean): Color {
        return if (isDarkSquare) darkShade else lightShade
    }
}
