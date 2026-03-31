// Тестовый файл для проверки синтаксиса
import ru.ikrom.mirea.queens.domain.AgentColor
import ru.ikrom.mirea.queens.domain.QueenState

fun testSyntax() {
    // Проверяем создание QueenState
    val state = QueenState(0, 0, AgentColor.RED)
    println("QueenState создан: $state")
    
    // Проверяем конфликт
    val state2 = QueenState(0, 1, AgentColor.RED)
    val hasConflict = state.conflictsWith(state2)
    println("Конфликт: $hasConflict")
}

testSyntax()