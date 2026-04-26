package ru.ikrom.mirea.queens.ui.enums

enum class AnimationSpeed(
    val delayMs: Long,
    val label: String,
    val delayLabel: String
) {
    SLOW(1000L, "Медл", "1000мс"),
    MEDIUM(200L, "Сред", "200мс"),
    FAST(10L, "Быстро", "10мс");

    val displayName: String
        get() = when (this) {
            SLOW -> "Медленная"
            MEDIUM -> "Средняя"
            FAST -> "Быстрая"
        }
}