package ru.ikrom.mirea.queens.domain

enum class AgentColor(val label: String) {
    RED("Красный"),
    GREEN("Зелёный"),
    BLUE("Синий");

    companion object {
        fun fromString(value: String): AgentColor =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: RED
    }
}
