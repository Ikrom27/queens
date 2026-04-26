This is a Kotlin Multiplatform project targeting Web, Desktop (JVM).

### Build and Run Desktop (JVM) Application

To build and run the development version of the desktop app, use the run configuration from the run widget
in your IDE’s toolbar or run it directly from the terminal:

- on macOS/Linux
  ```shell
  ./gradlew :composeApp:run
  ```
- on Windows
  ```shell
  .\gradlew.bat :composeApp:run
  ```

### Build and Run Web Application

To build and run the development version of the web app, use the run configuration from the run widget
in your IDE's toolbar or run it directly from the terminal:

- for the Wasm target (faster, modern browsers):
    - on macOS/Linux
      ```shell
      ./gradlew :composeApp:wasmJsBrowserDevelopmentRun
      ```
    - on Windows
      ```shell
      .\gradlew.bat :composeApp:wasmJsBrowserDevelopmentRun
      ```
- for the JS target (slower, supports older browsers):
    - on macOS/Linux
      ```shell
      ./gradlew :composeApp:jsBrowserDevelopmentRun
      ```
    - on Windows
      ```shell
      .\gradlew.bat :composeApp:jsBrowserDevelopmentRun
      ```

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/#compose-multiplatform),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack
channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).

# Database Setup for Queens Project

This directory contains Docker configuration for running a PostgreSQL database for the Queens project.

## Quick Start

### Start the database
```bash
cd devtools
docker-compose up -d
```

### Stop the database
```bash
docker-compose down
```

### View logs
```bash
docker-compose logs -f
```

### Connect to the database
```bash
# Using psql (if installed)
psql -h localhost -p 15432 -U queens_user -d queens_db

# Using Docker
docker-compose exec postgres psql -U queens_user -d queens_db
```

## Database Configuration

- **Database Name**: `queens_db`
- **User**: `queens_user`
- **Password**: `queens_password`
- **Port**: `15432` (mapped from internal port 5432)
- **Image**: `postgres:15-alpine`

## Database Schema

### agent_states table
Stores the state of each agent (queen) including position, color, and cost.

Columns:
- `id`: Primary key
- `agent_number`: Agent identifier (1-N)
- `row_position`: Row position on the board (0 to board_size-1)
- `col_position`: Column position on the board (0 to board_size-1)
- `color`: Color of the cell (RED, GREEN, BLUE)
- `cost`: Cost of the cell position
- `board_size`: Size of the board
- `created_at`: Timestamp when record was created
- `updated_at`: Timestamp when record was last updated

### solutions table
Stores found solutions with their configurations and total costs.

Columns:
- `id`: Primary key
- `board_size`: Size of the board
- `total_cost`: Total cost of the solution
- `solution_data`: JSONB data containing the solution configuration
- `created_at`: Timestamp when solution was found

## Default Data

The database is initialized with default data for an 8x8 board:
- Each cell has a color (RED, GREEN, or BLUE) based on position
- Each cell has a cost based on its position (row + col + 1)
- All 64 cells are pre-populated with agent states

## Connection String

For Kotlin/JDBC applications:
```
jdbc:postgresql://localhost:15432/queens_db
```

For other applications:
```
postgresql://queens_user:queens_password@localhost:15432/queens_db
```

## Troubleshooting

### Database won't start
```bash
# Check logs
docker-compose logs

# Remove and recreate volumes (WARNING: deletes all data)
docker-compose down -v
docker-compose up -d
```

### Port already in use
The database uses port 15432 to avoid conflicts. If this port is already in use, modify the port mapping in `docker-compose.yml`:
```yaml
ports:
  - "YOUR_PORT:5432"
```

### Reset database
```bash
docker-compose down -v
docker-compose up -d
```
