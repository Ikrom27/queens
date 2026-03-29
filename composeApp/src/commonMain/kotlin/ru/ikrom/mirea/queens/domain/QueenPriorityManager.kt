package ru.ikrom.mirea.queens.domain

/**
 * Фабрика ферзей.
 * Создаёт экземпляр конкретного класса-агента по номеру агента.
 */
object QueenPriorityManager {

    fun createQueen(agentNumber: Int, row: Int, col: Int, prevQueen: Agent?, color: AgentColor = AgentColor.RED): Agent {
        return when (agentNumber) {
            1  -> Queen1(row, col, prevQueen, color)
            2  -> Queen2(row, col, prevQueen, color)
            3  -> Queen3(row, col, prevQueen, color)
            4  -> Queen4(row, col, prevQueen, color)
            5  -> Queen5(row, col, prevQueen, color)
            6  -> Queen6(row, col, prevQueen, color)
            7  -> Queen7(row, col, prevQueen, color)
            8  -> Queen8(row, col, prevQueen, color)
            9  -> Queen9(row, col, prevQueen, color)
            10 -> Queen10(row, col, prevQueen, color)
            11 -> Queen11(row, col, prevQueen, color)
            12 -> Queen12(row, col, prevQueen, color)
            13 -> Queen13(row, col, prevQueen, color)
            14 -> Queen14(row, col, prevQueen, color)
            15 -> Queen15(row, col, prevQueen, color)
            16 -> Queen16(row, col, prevQueen, color)
            17 -> Queen17(row, col, prevQueen, color)
            18 -> Queen18(row, col, prevQueen, color)
            19 -> Queen19(row, col, prevQueen, color)
            20 -> Queen20(row, col, prevQueen, color)
            else -> Queen(agentNumber, row, col, prevQueen, color)
        }
    }
}
