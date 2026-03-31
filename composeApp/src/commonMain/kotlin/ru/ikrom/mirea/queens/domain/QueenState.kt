package ru.ikrom.mirea.queens.domain

/**
 * Состояние ферзя, содержащее позицию и цвет клетки.
 * Каждая клетка может иметь свой цвет, который влияет на логику атак.
 */
data class QueenState(
    val row: Int,
    val col: Int,
    val color: AgentColor = AgentColor.RED, // по умолчанию красный
    val cost: Int = 1 // стоимость клетки, по умолчанию 1
) {
    /**
     * Проверяет, конфликтует ли данное состояние с другим состоянием.
     * Конфликт возникает если:
     * - совпадают диагонали
     * - совпадают строки И цвета
     */
    fun conflictsWith(other: QueenState): Boolean {
        return row - col == other.row - other.col || // главная диагональ
               row + col == other.row + other.col || // побочная диагональ
               (row == other.row && color == other.color) // цветовое ограничение
    }
}