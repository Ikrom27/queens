package ru.ikrom.mirea.queens.domain

open class Queen(
    override val agentNumber: Int,
    override var row: Int,
    override val col: Int,
    override var prevQueen: Agent?,
    override val repository: IRepository,
) : Agent {

    override fun getCurrentColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor {
        return queenStates[Pair(row, col)] ?: AgentColor.RED
    }

    override fun checkUnderAttack(queenStates: Map<Pair<Int, Int>, AgentColor>): Agent? {
        if (prevQueen == null) return null
        val currentColor = getCurrentColor(queenStates)
        return prevQueen!!.checkUnderAttack(row, col, currentColor, queenStates)
    }

    /**
     * Проверяет, конфликтует ли данный ферзь с позицией [nextRow]:[nextCol] цвета [nextColor].
     *
     * Конфликт если:
     * - совпадают столбцы
     * - совпадают диагонали
     * - совпадают строка И цвет (два ферзя одного цвета не могут стоять на одной строке)
     */
    override fun checkUnderAttack(nextRow: Int, nextCol: Int, nextColor: AgentColor, queenStates: Map<Pair<Int, Int>, AgentColor>): Agent? {
        val currentColor = getCurrentColor(queenStates)
        
        // Проверяем стандартные конфликты (столбцы, диагонали)
        if (nextCol == col
            || row - col == nextRow - nextCol   // главная диагональ
            || row + col == nextRow + nextCol   // побочная диагональ
            || row == nextRow) { // та же строка
            return this
        }
        
        // Проверяем цветовой конфликт: все ферзи должны быть одного цвета
        // Получаем цвет первого ферзя (корня цепочки)
        val firstQueenColor = getFirstQueenColor(queenStates)
        
        // Если следующий ферзь имеет другой цвет, чем первый ферзь - конфликт
        if (firstQueenColor != nextColor) {
            return this
        }
        
        if (prevQueen == null) {
            return null
        }
        return prevQueen!!.checkUnderAttack(nextRow, nextCol, nextColor, queenStates)
    }
    
    /**
     * Получает цвет первого ферзя в цепочке (корня).
     * Все ферзи должны иметь тот же цвет, что и первый.
     */
    private fun getFirstQueenColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor {
        var current: Agent? = this
        while (current?.prevQueen != null) {
            current = current.prevQueen
        }
        return current?.getCurrentColor(queenStates) ?: AgentColor.RED
    }

    /**
     * Получает цвет текущей позиции агента из репозитория.
     */
    override suspend fun fetchColorFromRepository(boardSize: Int): AgentColor {
        return repository.getCellColor(row, col, boardSize)
    }

    /**
     * Получает стоимость текущей позиции агента из репозитория.
     */
    override suspend fun fetchCostFromRepository(boardSize: Int): Int {
        return repository.getCellCost(row, col, boardSize)
    }

    /**
     * Сохраняет текущее состояние агента в репозиторий.
     */
    override suspend fun saveStateToRepository(color: AgentColor, cost: Int, boardSize: Int) {
        repository.saveCellState(agentNumber, row, col, color, cost, boardSize)
    }
}

// Отдельные классы ферзей с фиксированными номерами агентов
class Queen1(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(1, row, col, prevQueen, repository)
class Queen2(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(2, row, col, prevQueen, repository)
class Queen3(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(3, row, col, prevQueen, repository)
class Queen4(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(4, row, col, prevQueen, repository)
class Queen5(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(5, row, col, prevQueen, repository)
class Queen6(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(6, row, col, prevQueen, repository)
class Queen7(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(7, row, col, prevQueen, repository)
class Queen8(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(8, row, col, prevQueen, repository)
class Queen9(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(9, row, col, prevQueen, repository)
class Queen10(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(10, row, col, prevQueen, repository)
class Queen11(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(11, row, col, prevQueen, repository)
class Queen12(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(12, row, col, prevQueen, repository)
class Queen13(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(13, row, col, prevQueen, repository)
class Queen14(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(14, row, col, prevQueen, repository)
class Queen15(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(15, row, col, prevQueen, repository)
class Queen16(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(16, row, col, prevQueen, repository)
class Queen17(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(17, row, col, prevQueen, repository)
class Queen18(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(18, row, col, prevQueen, repository)
class Queen19(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(19, row, col, prevQueen, repository)
class Queen20(row: Int, col: Int, prevQueen: Agent?, repository: IRepository) : Queen(20, row, col, prevQueen, repository)
