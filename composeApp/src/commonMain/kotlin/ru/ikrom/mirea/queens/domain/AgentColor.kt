package ru.ikrom.mirea.queens.domain

/**
 * Цвет агента (ферзя) и строки.
 * Агент может быть размещён только на строке того же цвета.
 */
enum class AgentColor(val label: String) {
    RED("Красный"),
    GREEN("Зелёный"),
    BLUE("Синий"),
}
