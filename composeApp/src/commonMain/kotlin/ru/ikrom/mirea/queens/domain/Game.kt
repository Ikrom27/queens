package ru.ikrom.mirea.queens.domain

import ru.ikrom.mirea.queens.ui.states.BoardState

class Game {
    /**
     * Запускает алгоритм расстановки ферзей.
     *
     * Ферзи создаются **заранее** (все на строке 0, prevQueen = null) и передаются
     * сюда готовыми. Во время бэктрекинга мы только меняем [Agent.row] и
     * [Agent.prevQueen] у каждого ферзя — новые объекты не создаются.
     * Столбцы ([Agent.col]) остаются фиксированными на протяжении всей игры.
     *
     * Перед тем как перебирать строки для ферзя с индексом [currentIndex],
     * устанавливаем его [Agent.prevQueen] = ферзь слева (индекс currentIndex-1),
     * чтобы уже написанный метод [Agent.checkUnderAttack] сработал корректно.
     *
     * Для анимации передаём **снимок** (immutable copies) текущих позиций,
     * чтобы дальнейшие мутации не влияли на уже отправленный кадр.
     *
     * @param agents список агентов, отсортированных по убыванию приоритета
     *   (agents[0] — наивысший приоритет, col=0; agents[N-1] — col=N-1).
     *   Все агенты созданы с row=0, prevQueen=null.
     * @param onAgentsCreated вызывается один раз перед расстановкой.
     * @param onSolutionFound вызывается при нахождении каждого решения.
     * @param onBoardUpdate вызывается при каждом изменении доски для анимации.
     */
    suspend fun start(
        agents: List<Agent>,
        onAgentsCreated: suspend (List<Agent>) -> Unit = {},
        onSolutionFound: (List<Agent>) -> Unit,
        onBoardUpdate: suspend (BoardState) -> Unit,
    ) {
        val boardSize = agents.size
        if (boardSize == 0) return

        // Уведомляем UI о созданных агентах до начала расстановки
        onAgentsCreated(agents)

        // Список ферзей, уже расставленных на доске (индексы 0..currentIndex-1)
        val placed = ArrayList<Agent>()

        /**
         * Создаёт неизменяемый снимок текущих позиций ферзей из [placed].
         * Каждый элемент — новый объект с зафиксированными row/col,
         * поэтому дальнейшие мутации оригинальных агентов не влияют на кадр.
         */
        fun snapshotPlaced(): List<Agent> = placed.map { agent ->
            QueenPriorityManager.createQueen(
                agentNumber = agent.agentNumber,
                row = agent.row,
                col = agent.col,
                prevQueen = null   // для отображения prevQueen не нужен
            )
        }

        suspend fun backtracking(currentIndex: Int) {
            if (currentIndex == boardSize) {
                // Решение: снимок всех расставленных ферзей
                onSolutionFound(snapshotPlaced())
                return
            }

            val current = agents[currentIndex]

            // Устанавливаем ссылку на предыдущего ферзя, чтобы checkUnderAttack() работал
            current.prevQueen = placed.lastOrNull()

            // Перебираем строки для текущего ферзя (сверху вниз)
            for (row in boardSize - 1 downTo 0) {
                current.row = row                          // двигаем ферзя по строкам

                placed.add(current)
                val attackingQueen = current.checkUnderAttack()

                // Снимок для отображения: неизменяемые копии текущих позиций
                val snapshot = snapshotPlaced()
                // currentQueen и attackingQueen — тоже снимки по позиции
                val snapshotCurrent = snapshot.last()
                val snapshotAttacker = if (attackingQueen != null) {
                    snapshot.firstOrNull { it.col == attackingQueen.col }
                } else null

                onBoardUpdate(BoardState(snapshot, snapshotCurrent, snapshotAttacker, boardSize))

                if (attackingQueen == null) {
                    backtracking(currentIndex + 1)
                }

                placed.removeLast()
            }

            // Откат: сбрасываем состояние ферзя
            current.row = 0
            current.prevQueen = null
        }

        backtracking(0)
    }
}
