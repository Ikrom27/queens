# Алгоритмический отчет: Задача N ферзей с цветовыми и стоимостными ограничениями

## Введение

Данный отчет описывает алгоритмические аспекты реализации задачи N ферзей с дополнительными ограничениями: цветовыми ограничениями на клетки и стоимостными характеристиками. Реализация использует подход с агентами, каждый из которых представляет ферзя на доске, и применяет алгоритм обратного отслеживания (backtracking) для поиска всех возможных решений.

## 1. Изменение размера доски и числа агентов

### 1.1 Инициализация агентов

Размер доски и количество агентов (ферзей) определяются параметром при запуске игры. Агенты создаются заранее с фиксированными столбцами, что позволяет исключить конфликты по столбцам из алгоритма поиска.

```kotlin
// GameViewModel.kt
fun startGame(boardSize: Int) {
    val size = boardSize.coerceIn(1, MAX_BOARD_SIZE)
    
    // Создаём агентов ОДИН РАЗ: агент №(i+1), col=i, row=0, prevQueen=null
    val agents = List(size) { i ->
        QueenPriorityManager.createQueen(
            agentNumber = i + 1,
            row = 0,
            col = i,
            prevQueen = null
        )
    }
    // ...
}
```

Каждый агент имеет уникальный номер (agentNumber), который соответствует его порядку на доске. Столбец (col) фиксирован для каждого агента и равен его индексу в списке (0, 1, 2, ..., N-1). Начальная строка (row) устанавливается в 0, а ссылка на предыдущего ферзя (prevQueen) инициализируется как null.

### 1.2 Фабрика агентов

Для создания агентов используется паттерн Factory Method, который возвращает конкретный класс агента на основе его номера:

```kotlin
// QueenPriorityManager.kt
object QueenPriorityManager {
    fun createQueen(agentNumber: Int, row: Int, col: Int, prevQueen: Agent?): Agent {
        return when (agentNumber) {
            1  -> Queen1(row, col, prevQueen)
            2  -> Queen2(row, col, prevQueen)
            // ... до 20
            else -> Queen(agentNumber, row, col, prevQueen)
        }
    }
}
```

Такой подход позволяет иметь отдельные классы для каждого ферзя, что может быть полезно для расширения функциональности в будущем (например, для реализации различных стратегий поведения для разных ферзей).

### 1.3 Интерфейс агента

Все агенты реализуют общий интерфейс `Agent`, который определяет основные методы для работы с позицией и проверкой конфликтов:

```kotlin
// Agent.kt
interface Agent {
    val agentNumber: Int
    var row: Int
    val col: Int
    var prevQueen: Agent?
    
    fun getCurrentColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor
    fun checkUnderAttack(queenStates: Map<Pair<Int, Int>, AgentColor>): Agent?
    fun checkUnderAttack(nextRow: Int, nextCol: Int, nextColor: AgentColor, queenStates: Map<Pair<Int, Int>, AgentColor>): Agent?
}
```

Поля `row` и `prevQueen` являются изменяемыми (var), что позволяет алгоритму обратного отслеживания модифицировать позицию агента без создания новых объектов.

### 1.4 Динамическое изменение размера доски

При изменении размера доски создается новый список агентов с соответствующим количеством элементов. Старые агенты отменяются через механизм корутин:

```kotlin
// GameViewModel.kt
private var gameJob: Job? = null

fun startGame(boardSize: Int) {
    // Отменяем предыдущую игру, если она запущена
    gameJob?.cancel()
    
    val size = boardSize.coerceIn(1, MAX_BOARD_SIZE)
    val agents = List(size) { i ->
        QueenPriorityManager.createQueen(
            agentNumber = i + 1,
            row = 0,
            col = i,
            prevQueen = null
        )
    }
    
    gameJob = viewModelScope.launch {
        // Запуск алгоритма поиска
    }
}
```

Такой подход обеспечивает корректную работу при многократном запуске игры с разными размерами доски.

## 2. Логика работы с цветами состояний

### 2.1 Цветовая модель

Каждая клетка доски имеет цвет из набора {RED, GREEN, BLUE}. Цвета хранятся в карте `queenStates`, где ключом является пара координат (row, col), а значением - цвет клетки:

```kotlin
// Game.kt
val queenStatesMap = queenStates.associate { Pair(it.row, it.col) to it.color }
```

### 2.2 Основное правило цветов

Ключевое ограничение алгоритма: все ферзи в одном решении должны иметь одинаковый цвет. Это правило реализуется через проверку цвета каждого ферзя относительно цвета первого ферзя в цепочке.

При проверке конфликта ферзь сначала получает свой цвет из карты состояний:

```kotlin
// Queen.kt
override fun getCurrentColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor {
    return queenStates[Pair(row, col)] ?: AgentColor.RED
}
```

Если цвет для данной позиции не задан, используется красный цвет по умолчанию.

### 2.3 Проверка цветового конфликта

Алгоритм проверки конфликта включает в себя несколько этапов. Сначала проверяются стандартные конфликты (столбцы, диагонали, строки), затем выполняется проверка цветового ограничения:

```kotlin
// Queen.kt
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
    val firstQueenColor = getFirstQueenColor(queenStates)
    
    // Если следующий ферзь имеет другой цвет, чем первый ферзь - конфликт
    if (firstQueenColor != nextColor) {
        return this
    }
    
    // Рекурсивная проверка с предыдущим ферзем
    if (prevQueen == null) {
        return null
    }
    return prevQueen!!.checkUnderAttack(nextRow, nextCol, nextColor, queenStates)
}
```

### 2.4 Получение цвета первого ферзя

Для проверки цветового ограничения алгоритм должен знать цвет первого ферзя в цепочке. Это реализуется через метод `getFirstQueenColor`, который проходит по цепочке `prevQueen` до корня:

```kotlin
// Queen.kt
private fun getFirstQueenColor(queenStates: Map<Pair<Int, Int>, AgentColor>): AgentColor {
    var current: Agent? = this
    while (current?.prevQueen != null) {
        current = current.prevQueen
    }
    return current?.getCurrentColor(queenStates) ?: AgentColor.RED
}
```

Этот метод гарантирует, что цвет первого ферзя будет использован как эталон для всех остальных ферзей в решении.

### 2.5 Влияние цвета на поиск решений

Цветовое ограничение значительно сокращает пространство поиска. Если на доске присутствуют клетки разных цветов, то алгоритм будет находить только те решения, где все ферзи находятся на клетках одного цвета.

Например, если первый ферзь размещается на красной клетке, то все остальные ферзи также должны быть размещены на красных клетках. Это означает, что решения с зелеными или синими ферзями не будут рассматриваться в данном проходе алгоритма.

## 3. Логика работы со стоимостью состояний

### 3.1 Модель стоимости

Каждая клетка доски имеет стоимость, которая по умолчанию равна 1. Стоимость хранится в карте `cellCostsMap`, аналогично цветам:

```kotlin
// Game.kt
val cellCostsMap = queenStates.associate { Pair(it.row, it.col) to it.cost }
```

Стоимость может быть изменена пользователем через интерфейс, что позволяет создавать задачи с различными весовыми функциями.

### 3.2 Вычисление общей стоимости решения

Когда алгоритм находит полное решение (все N ферзей размещены без конфликтов), вычисляется общая стоимость этого решения как сумма стоимостей всех занятых клеток:

```kotlin
// Game.kt
suspend fun backtracking(currentIndex: Int) {
    if (currentIndex == boardSize) {
        val snap = snapshotPlaced()
        val totalCost = snap.sumOf { cellCostsMap.getOrElse(Pair(it.row, it.col)) { 1 } }
        onSolutionFound(snap, totalCost)
        return
    }
    // ... перебор позиций
}
```

Метод `getOrElse` используется для получения стоимости клетки, если она не задана в карте, то возвращается значение по умолчанию (1).

### 3.3 Создание снимка решения

Для сохранения найденного решения создается снимок (snapshot) позиций всех размещенных ферзей. Это необходимо, чтобы зафиксировать текущее состояние агентов, так как в процессе работы алгоритма их позиции изменяются:

```kotlin
// Game.kt
fun snapshotPlaced(): List<Agent> = placed.map { agent ->
    QueenPriorityManager.createQueen(
        agentNumber = agent.agentNumber,
        row = agent.row,
        col = agent.col,
        prevQueen = null
    )
}
```

Важно отметить, что в снимке поле `prevQueen` устанавливается в `null`, так как снимок используется только для отображения и вычисления стоимости, а не для дальнейших проверок конфликтов.

### 3.4 Использование стоимости при поиске

Стоимость не влияет на сам процесс поиска решений (алгоритм находит все возможные решения независимо от их стоимости), но используется для сортировки и выбора оптимальных решений.

Это означает, что алгоритм сначала находит все возможные расстановки ферзей, удовлетворяющие ограничениям (конфликты по столбцам, диагоналям, строкам и цветам), а затем вычисляет стоимость каждого решения.

### 3.5 Управление стоимостью через интерфейс

Пользователь может изменять стоимость любой клетки через интерфейс. Изменения сохраняются в состоянии доски и учитываются при следующем запуске алгоритма:

```kotlin
// GameViewModel.kt
fun setCellState(color: AgentColor, cost: Int) {
    selectedCellForColor?.let { (row, col) ->
        boardState = boardState.updateCellState(row, col, color, cost)
    }
    showColorSelectionDialog = false
    selectedCellForColor = null
}
```

Метод `updateCellState` создает новую копию состояния доски с обновленной стоимостью для выбранной клетки:

```kotlin
// BoardState.kt
fun updateCellState(row: Int, col: Int, color: AgentColor, cost: Int = 1): BoardState {
    val newStates = queenStates.toMutableMap()
    val newCosts = cellCosts.toMutableMap()
    newStates[Pair(row, col)] = color
    newCosts[Pair(row, col)] = cost
    return copy(queenStates = newStates, cellCosts = newCosts)
}
```

## 4. Логика формирования результатов и сортировка

### 4.1 Структура решения

Каждое найденное решение представляется в виде кортежа `Triple<List<Agent>, Int, Int>`, где:
- Первый элемент: список агентов с их позициями
- Второй элемент: размер доски
- Третий элемент: суммарная стоимость решения

```kotlin
// GameViewModel.kt
var solutions by mutableStateOf(listOf<Triple<List<Agent>, Int, Int>>())
```

### 4.2 Сохранение решений

При нахождении решения алгоритм вызывает колбэк `onSolutionFound`, который добавляет решение в общий список:

```kotlin
// GameViewModel.kt
onSolutionFound = { queens, totalCost ->
    solutions = solutions + listOf(Triple(queens, size, totalCost))
}
```

Использование иммутабельного списка (`solutions + listOf(...)`) гарантирует потокобезопасность при работе с корутинами.

### 4.3 Сортировка решений

Сортировка решений выполняется по стоимости. Направление сортировки (по возрастанию или убыванию) определяется флагом `sortAscending`:

```kotlin
// GameViewModel.kt
var sortAscending by mutableStateOf(true)

val sortedSolutions: List<Triple<List<Agent>, Int, Int>>
    get() = if (sortAscending) solutions.sortedBy { it.third }
            else solutions.sortedByDescending { it.third }
```

Свойство `sortedSolutions` является вычисляемым (computed), что означает, что сортировка выполняется лениво при каждом доступе к этому свойству. Это позволяет эффективно переключаться между направлениями сортировки без необходимости пересортировки всего списка.

### 4.4 Выбор решения для просмотра

Пользователь может выбрать любое решение из списка для детального просмотра. Выбранное решение сохраняется в отдельном состоянии:

```kotlin
// GameViewModel.kt
var selectedSolution by mutableStateOf<Triple<List<Agent>, Int, Int>?>(null)
var showSolutionDialog by mutableStateOf(false)

fun selectSolution(solution: Triple<List<Agent>, Int, Int>) {
    selectedSolution = solution
    showSolutionDialog = true
}
```

### 4.5 Оптимизация сортировки

Для больших досок количество решений может быть значительным (например, для доски 8x8 существует 92 решения). Для оптимизации сортировки можно использовать более эффективные алгоритмы или кэширование результатов сортировки.

В текущей реализации используется стандартный метод `sortedBy`/`sortedByDescending`, который применяет алгоритм Timsort с временной сложностью O(n log n). Для большинства практических задач этого достаточно, но для очень больших досок может потребоваться дополнительная оптимизация.

### 4.6 Отображение результатов

Результаты отображаются в виде списка, где каждый элемент показывает порядковый номер решения и его стоимость. Пользователь может переключаться между направлениями сортировки и выбирать решения для просмотра:

```kotlin
// GameViewModel.kt
fun toggleSortOrder() {
    sortAscending = !sortAscending
}
```

При переключении направления сортировки список решений автоматически пересортировывается благодаря вычисляемому свойству `sortedSolutions`.

## Заключение

Реализация задачи N ферзей с цветовыми и стоимостными ограничениями демонстрирует эффективное применение алгоритма обратного отслеживания в сочетании с агентным подходом. Основные алгоритмические особенности:

1. **Фиксированные столбцы агентов** позволяют исключить конфликты по столбцам из алгоритма поиска, что сокращает пространство поиска.

2. **Цветовые ограничения** реализуются через проверку цвета каждого ферзя относительно цвета первого ферзя в цепочке, что обеспечивает корректность решений.

3. **Стоимостная модель** позволяет находить оптимальные решения с точки зрения суммарной стоимости, не влияя на сам процесс поиска.

4. **Эффективная сортировка** решений с использованием вычисляемых свойств обеспечивает гибкость и производительность при работе с большим количеством решений.

Данный подход может быть легко расширен для реализации дополнительных ограничений или оптимизаций, таких как эвристики для ускорения поиска или параллельное выполнение алгоритма.
