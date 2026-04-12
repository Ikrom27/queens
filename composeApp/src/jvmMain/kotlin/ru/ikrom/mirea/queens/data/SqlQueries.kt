package ru.ikrom.mirea.queens.data

/**
 * SQL queries for database operations.
 */
object SqlQueries {
    
    const val GET_CELL_COLOR = """
        SELECT color FROM agent_states 
        WHERE row_position = ? AND col_position = ? AND board_size = ?
        LIMIT 1
    """
    
    const val GET_CELL_COST = """
        SELECT cost FROM agent_states 
        WHERE row_position = ? AND col_position = ? AND board_size = ?
        LIMIT 1
    """
    
    const val SAVE_CELL_STATE = """
        INSERT INTO agent_states (agent_number, row_position, col_position, color, cost, board_size)
        VALUES (?, ?, ?, ?, ?, ?)
        ON CONFLICT (agent_number, row_position, col_position, board_size)
        DO UPDATE SET
            color = EXCLUDED.color,
            cost = EXCLUDED.cost
    """
    
    const val CHECK_BOARD_STATES = """
        SELECT COUNT(*) FROM agent_states WHERE board_size = ?
    """
    
    const val GET_ALL_STATES = """
        SELECT row_position, col_position, color, cost 
        FROM agent_states 
        WHERE board_size = ?
    """
    
    const val DELETE_BOARD_STATES = """
        DELETE FROM agent_states WHERE board_size = ?
    """
}
