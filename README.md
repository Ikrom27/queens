# Queens — распределённая многоагентная система задачи N-ферзей

Kotlin Multiplatform-проект, реализующий задачу N-ферзей в виде распределённой системы: каждый ферзь — отдельный JVM-процесс, поиск выполняется в фоне, UI воспроизводит историю ходов в реальном времени.

## Демонстрация

<video src="docs/Демонстрация.mp4" controls width="100%">
  <a href="docs/Демонстрация.mp4">Скачать демонстрацию</a>
</video>

---

## Модули

| Модуль | Назначение |
|---|---|
| `composeApp` | Десктопный UI (Compose Multiplatform JVM). Только отображение — никакой логики поиска. Подключается к `environment-service` по HTTP + WebSocket. |
| `environment-service` | Backend-сервис (Ktor). Управляет жизненным циклом игры, запускает агентов как дочерние JVM-процессы, агрегирует историю ходов, транслирует события в UI через WebSocket. Хранит состояние в PostgreSQL. |
| `queen-agent-service` | Агент-ферзь (Ktor). Один процесс = один столбец доски. Реализует поиск с возвратом, передаёт ход следующему агенту по цепочке. Отправляет историю ходов в окружение пачками. |
| `shared-protocol` | Общие DTO и протокол: `MoveRecord`, `MoveBatch`, `AgentInitConfig`, `ForwardMessage`, `UiEventDto` и др. Используется всеми сервисами. |
| `shared-domain` | Доменная модель: `Agent`, `Queen`, `AgentColor`, `QueenPriorityManager`, `RepositoryInMemory`. |
| `data-access` | JDBC-доступ к PostgreSQL: сохранение состояний клеток, игровых запусков, решений. |
| `devtools` | Docker Compose конфигурация: `environment-service` + `PostgreSQL`. |

---

## Требования

- Java 21+
- Docker + Docker Compose (Colima на macOS)
- Gradle (обёртка `./gradlew` включена)

---

## Запуск

### 1. Собрать JAR-файлы

```bash
./gradlew :environment-service:shadowJar :queen-agent-service:shadowJar
```

### 2. Поднять backend (окружение + БД)

```bash
cd devtools
docker-compose up -d --build
```

Проверить готовность:

```bash
curl http://localhost:8080/api/health
```

### 3. Запустить UI

```bash
./gradlew :composeApp:run
```

UI автоматически подключится к `http://localhost:8080` и отобразит текущее состояние игры.

---

## Управление

| Кнопка | Действие |
|---|---|
| ↻ | Запустить новую игру (задать размер доски) |
| ▶ / ⏸ | Воспроизвести / поставить анимацию на паузу |
| 🐢 / 🚶 / 🐇 | Переключить скорость анимации |
| 🔄 | Сброс — остановить агентов, очистить доску |

UI можно перезапустить в любой момент — он продолжит показывать текущее состояние с того места, где остановился.

---

## Конфигурация БД

- **URL**: `jdbc:postgresql://localhost:15432/queens_db`
- **Пользователь**: `queens_user`
- **Пароль**: `queens_password`
