    fun setCellState(color: AgentColor, cost: Int, priority: Int, pinQueenAtCell: Boolean) {
        selectedCellForColor?.let { (row, col) ->
            columnPriorities = columnPriorities + (col to priority)
            pinnedRowsByColumn = if (pinQueenAtCell) {
                pinnedRowsByColumn + (col to row)
            } else {
                pinnedRowsByColumn - col
            }
            boardState = boardState.updateCellState(row, col, color, cost)
            viewModelScope.launch {
                val agentNumber = row * boardState.boardSize + col + 1
                repository.saveCellState(agentNumber, row, col, color, cost, boardState.boardSize)
            }
        }
        showColorSelectionDialog = false
        selectedCellForColor = null
    }