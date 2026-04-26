-- Initialization script for Queens project database
-- Creates tables for storing agent states, colors, and costs

-- Create table for agent states
CREATE TABLE IF NOT EXISTS agent_states (
    id SERIAL PRIMARY KEY,
    agent_number INTEGER NOT NULL,
    row_position INTEGER NOT NULL,
    col_position INTEGER NOT NULL,
    color VARCHAR(20) NOT NULL CHECK (color IN ('RED', 'GREEN', 'BLUE')),
    cost INTEGER NOT NULL DEFAULT 1,
    board_size INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(agent_number, row_position, col_position, board_size)
);

-- Create table for solutions
CREATE TABLE IF NOT EXISTS solutions (
    id SERIAL PRIMARY KEY,
    board_size INTEGER NOT NULL,
    total_cost INTEGER NOT NULL,
    solution_data JSONB NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index for faster queries
CREATE INDEX idx_agent_states_agent_number ON agent_states(agent_number);
CREATE INDEX idx_agent_states_positions ON agent_states(row_position, col_position);
CREATE INDEX idx_solutions_board_size ON solutions(board_size);
CREATE INDEX idx_solutions_total_cost ON solutions(total_cost);

-- Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create trigger for agent_states table
CREATE TRIGGER update_agent_states_updated_at
    BEFORE UPDATE ON agent_states
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Phase 4: game run tracking tables (non-destructive additions)
CREATE TABLE IF NOT EXISTS game_runs (
    run_id VARCHAR(36) PRIMARY KEY,
    game_id VARCHAR(36) NOT NULL,
    board_size INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'running',
    total_solutions INTEGER NOT NULL DEFAULT 0,
    started_at TIMESTAMP DEFAULT NOW(),
    completed_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS game_solutions (
    id SERIAL PRIMARY KEY,
    run_id VARCHAR(36) REFERENCES game_runs(run_id) ON DELETE CASCADE,
    solution_index INTEGER NOT NULL,
    queens_positions JSONB NOT NULL,
    total_cost INTEGER NOT NULL,
    found_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_game_runs_game_id ON game_runs(game_id);
CREATE INDEX IF NOT EXISTS idx_game_solutions_run_id ON game_solutions(run_id);

-- Insert some default data for testing (8x8 board)
INSERT INTO agent_states (agent_number, row_position, col_position, color, cost, board_size)
SELECT 
    (row_position * 8 + col_position + 1) as agent_number,
    row_position,
    col_position,
    CASE 
        WHEN (row_position + col_position) % 3 = 0 THEN 'RED'
        WHEN (row_position + col_position) % 3 = 1 THEN 'GREEN'
        ELSE 'BLUE'
    END as color,
    (row_position + col_position + 1) as cost,
    8 as board_size
FROM generate_series(0, 7) as row_position,
     generate_series(0, 7) as col_position
ON CONFLICT (agent_number, row_position, col_position, board_size) DO NOTHING;
