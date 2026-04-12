package ru.ikrom.mirea.queens.domain

/**
 * Фабрика ферзей.
 * Создаёт экземпляр конкретного класса-агента по номеру агента.
 */
object QueenPriorityManager {

    fun createQueen(agentNumber: Int, row: Int, col: Int, prevQueen: Agent?, repository: IRepository): Agent {
        return when (agentNumber) {
            1  -> Queen1(row, col, prevQueen, repository)
            2  -> Queen2(row, col, prevQueen, repository)
            3  -> Queen3(row, col, prevQueen, repository)
            4  -> Queen4(row, col, prevQueen, repository)
            5  -> Queen5(row, col, prevQueen, repository)
            6  -> Queen6(row, col, prevQueen, repository)
            7  -> Queen7(row, col, prevQueen, repository)
            8  -> Queen8(row, col, prevQueen, repository)
            9  -> Queen9(row, col, prevQueen, repository)
            10 -> Queen10(row, col, prevQueen, repository)
            11 -> Queen11(row, col, prevQueen, repository)
            12 -> Queen12(row, col, prevQueen, repository)
            13 -> Queen13(row, col, prevQueen, repository)
            14 -> Queen14(row, col, prevQueen, repository)
            15 -> Queen15(row, col, prevQueen, repository)
            16 -> Queen16(row, col, prevQueen, repository)
            17 -> Queen17(row, col, prevQueen, repository)
            18 -> Queen18(row, col, prevQueen, repository)
            19 -> Queen19(row, col, prevQueen, repository)
            20 -> Queen20(row, col, prevQueen, repository)
            else -> Queen(agentNumber, row, col, prevQueen, repository)
        }
    }
}
