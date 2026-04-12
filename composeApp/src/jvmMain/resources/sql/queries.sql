-- SQL queries for agent_states table

-- Get cell color by position and board size
SELECT color FROM agent_states 
WHERE row_position = ? AND col_position = ? AND board_size = ?
LIMIT 1;

-- Get cell cost by position and board size
SELECT cost FROM agent_states 
WHERE row_position = ? AND col_position = ? AND board_size = ?
LIMIT 1;

-- Save or update cell state
INSERT INTO agent_states (agent_number, row_position, col_position, color, cost, board_size)
VALUES (?, ?, ?, ?, ?, ?)
ON CONFLICT (agent_number, row_position, col_position, board_size)
DO UPDATE SET
    color = EXCLUDED.color,
    cost = EXCLUDED.cost;

-- Check if board states exist
SELECT COUNT(*) FROM agent_states WHERE board_size = ?;

-- Get all states for a board size
SELECT row_position, col_position, color, cost 
FROM agent_states 
WHERE board_size = ?;

-- Delete all states for a board size
DELETE FROM agent_states WHERE board_size = ?;
