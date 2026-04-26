    fun startGame(boardSize: Int) {
        gameJob?.cancel()
        val size = boardSize.coerceIn(1, MAX_BOARD_SIZE)

        val agents = List(size) { i ->
            QueenPriorityManager.createQueen(
                agentNumber = i + 1,
                row = 0,
                col = i,
                prevQueen = null,
                repository = repository
            )
        }

        solutions = emptyList()
        selectedSolution = null
        showSolutionDialog = false
        createdAgents = agents
        _isPlaying.value = false
        isGameStarted = true

        viewModelScope.launch {
            val (queenStatesMap, cellCostsMap) = loadBoardStates(size)
            val orderedAgents = interactionOrder(agents)
            boardState = boardState.copy(
                queens = agents,
                boardSize = size,
                queenStates = queenStatesMap,
                cellCosts = cellCostsMap
            )

            gameJob = viewModelScope.launch {
                _isPlaying.value = true
                withContext(Dispatchers.Default) {
                    val queenStates = boardState.queenStates.map { (pos, color) ->
                        QueenState(pos.first, pos.second, color, boardState.cellCosts[pos] ?: 1)
                    }
                    game.start(
                        agents = orderedAgents,
                        queenStates = queenStates,
                        fixedRowsByColumn = pinnedRowsByColumn,
                        onAgentsCreated = { },
                        onSolutionFound = { queens, totalCost ->
                            solutions = solutions + listOf(Triple(queens, size, totalCost))
                        },
                        onBoardUpdate = { state ->
                            boardState = state
                            while (!_isPlaying.value) {
                                delay(PAUSE_POLL_INTERVAL_MS)
                            }
                            delay(animationSpeedValue.delayMs)
                        }
                    )
                }
                _isPlaying.value = false
            }
        }
    }