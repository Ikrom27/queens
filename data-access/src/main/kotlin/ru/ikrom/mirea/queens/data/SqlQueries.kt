package ru.ikrom.mirea.queens.data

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

    // Game run tracking
    const val UPSERT_GAME_RUN = """
        INSERT INTO game_runs (run_id, game_id, board_size, status)
        VALUES (?, ?, ?, 'running')
        ON CONFLICT (run_id) DO UPDATE SET status = EXCLUDED.status
    """

    const val COMPLETE_GAME_RUN = """
        UPDATE game_runs
        SET status = ?, completed_at = NOW(), total_solutions = ?
        WHERE run_id = ?
    """

    const val SAVE_SOLUTION = """
        INSERT INTO game_solutions (run_id, solution_index, queens_positions, total_cost)
        VALUES (?, ?, ?::jsonb, ?)
    """
}
