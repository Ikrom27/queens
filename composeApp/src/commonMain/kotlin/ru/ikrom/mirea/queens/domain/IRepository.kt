package ru.ikrom.mirea.queens.domain

/**
 * Интерфейс репозитория для работы с состояниями агентов.
 * Позволяет инъектировать различные реализации (JVM с PostgreSQL, in-memory, и т.д.).
 */
interface IRepository {
    
    /**
     * Получает цвет клетки по координатам.
     * 
     * @param row номер строки (0-based)
     * @param col номер столбец (0-based)
     * @param boardSize размер доски
     * @return цвет клетки
     */
    suspend fun getCellColor(row: Int, col: Int, boardSize: Int): AgentColor
    
    /**
     * Получает стоимость клетки по координатам.
     * 
     * @param row номер строки (0-based)
     * @param col номер столбец (0-based)
     * @param boardSize размер доски
     * @return стоимость клетки
     */
    suspend fun getCellCost(row: Int, col: Int, boardSize: Int): Int
    
    /**
     * Сохраняет или обновляет состояние клетки.
     * 
     * @param agentNumber номер агента
     * @param row номер строки (0-based)
     * @param col номер столбец (0-based)
     * @param color цвет клетки
     * @param cost стоимость клетки
     * @param boardSize размер доски
     */
    suspend fun saveCellState(
        agentNumber: Int,
        row: Int,
        col: Int,
        color: AgentColor,
        cost: Int,
        boardSize: Int
    )
    
    /**
     * Инициализирует состояния всех клеток для заданного размера доски.
     * 
     * @param boardSize размер доски
     */
    suspend fun initializeBoardStates(boardSize: Int)
    
    /**
     * Получает все состояния для заданного размера доски.
     *
     * @param boardSize размер доски
     * @return карта пар (row, col) -> Pair(color, cost)
     */
    suspend fun getAllStates(boardSize: Int): Map<Pair<Int, Int>, Pair<AgentColor, Int>>
    
    /**
     * Сбрасывает все состояния для заданного размера доски на дефолтные значения.
     * Все клетки становятся красными со стоимостью 1.
     *
     * @param boardSize размер доски
     */
    suspend fun resetBoardStates(boardSize: Int)
}
