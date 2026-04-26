    private fun interactionOrder(agents: List<Agent>): List<Agent> {
        fun priority(agent: Agent) = priorityForColumn(agent.col)
        val byPriority = compareBy<Agent>({ priority(it) }, { it.col })
        val pinned = agents.filter { pinnedRowsByColumn.containsKey(it.col) }.sortedWith(byPriority)
        val unpinned = agents.filterNot { pinnedRowsByColumn.containsKey(it.col) }.sortedWith(byPriority)
        return pinned + unpinned
    }