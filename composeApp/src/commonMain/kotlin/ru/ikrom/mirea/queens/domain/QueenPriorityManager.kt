package ru.ikrom.mirea.queens.domain

/**
 * Менеджер приоритетов ферзей.
 * Хранит список номеров агентов в порядке их приоритета (от высшего к низшему).
 * Ферзь с наибольшим приоритетом (первый в списке) размещается в первом столбце.
 */
object QueenPriorityManager {

    /**
     * Создаёт экземпляр ферзя по номеру агента.
     * Каждый номер соответствует отдельному классу-агенту.
     */
    fun createQueen(agentNumber: Int, row: Int, col: Int, prevQueen: Agent?): Agent {
        return when (agentNumber) {
            1  -> Queen1(row, col, prevQueen)
            2  -> Queen2(row, col, prevQueen)
            3  -> Queen3(row, col, prevQueen)
            4  -> Queen4(row, col, prevQueen)
            5  -> Queen5(row, col, prevQueen)
            6  -> Queen6(row, col, prevQueen)
            7  -> Queen7(row, col, prevQueen)
            8  -> Queen8(row, col, prevQueen)
            9  -> Queen9(row, col, prevQueen)
            10 -> Queen10(row, col, prevQueen)
            11 -> Queen11(row, col, prevQueen)
            12 -> Queen12(row, col, prevQueen)
            13 -> Queen13(row, col, prevQueen)
            14 -> Queen14(row, col, prevQueen)
            15 -> Queen15(row, col, prevQueen)
            16 -> Queen16(row, col, prevQueen)
            17 -> Queen17(row, col, prevQueen)
            18 -> Queen18(row, col, prevQueen)
            19 -> Queen19(row, col, prevQueen)
            20 -> Queen20(row, col, prevQueen)
            else -> Queen(agentNumber, row, col, prevQueen)
        }
    }
}
