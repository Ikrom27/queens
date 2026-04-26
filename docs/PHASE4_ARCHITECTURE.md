# Phase 4: Distributed Multi-Agent Architecture

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────┐
│  JVM Process 1: UI (composeApp jvmMain)                              │
│  RemoteGameViewModel ──HTTP/WS──► EnvironmentService (port 8080)    │
│             ▲ WebSocket UiEventDto stream                            │
└─────────────────────────────────────────────────────────────────────┘
                          │ (embedded in same JVM, separate thread)
                          ▼
┌─────────────────────────────────────────────────────────────────────┐
│  EnvironmentService (Ktor HTTP on :8080)                             │
│  - Receives UiCommand from UI (start/stop/config/reset)              │
│  - Loads board config from PostgreSQL via data-access                │
│  - Computes interaction order (pinned first, sorted by priority)     │
│  - Launches N QueenAgent JVM processes via ProcessBuilder            │
│  - Receives AgentEventDto from agents (POST /api/env/event)          │
│  - Aggregates state in GameStateAggregator                           │
│  - Streams UiEventDto to UI via WebSocket /ws/updates                │
│  - Persists game runs and solutions to DB                            │
└─────────────────────────────────────────────────────────────────────┘
        │  ProcessBuilder × N agents                    ▲ HTTP events
        ▼                                               │
┌──────────────┐  Forward (HTTP)   ┌──────────────┐
│ Agent 0      │ ─────────────────► │ Agent 1      │ ──► ... ──► Agent N-1
│ port: 8190   │ ◄──────────────── │ port: 8191   │
│ (response =  │   Backtrack        │              │
│  backtrack)  │   (implicit via    └──────────────┘
└──────────────┘   HTTP response)
```

## Module Structure

| Module | Type | Purpose |
|--------|------|---------|
| `shared-domain` | Kotlin JVM | Pure domain model: Agent, Queen, IRepository, AgentColor (no Compose deps) |
| `shared-protocol` | Kotlin JVM + serialization | HTTP DTOs: UiCommand, AgentEventDto, UiEventDto, ForwardMessage, AgentInitConfig |
| `data-access` | Kotlin JVM | PostgreSQL JDBC: RepositoryJvm, DatabaseConnection, SqlQueries |
| `environment-service` | Kotlin JVM (Ktor server) | Orchestration layer: process lifecycle, state aggregation, WebSocket broadcast |
| `queen-agent-service` | Kotlin JVM (Ktor server) | Per-agent runtime: backtracking logic, inter-agent communication, event reporting |
| `composeApp` | Kotlin Multiplatform | UI client (JVM desktop uses RemoteGameViewModel; web targets use local GameViewModel unchanged) |

## Communication Model

### Bidirectional Agent Chain (Forward + Backward)

Agents form a logical chain: `agent[0] → agent[1] → ... → agent[N-1]`

**Forward channel:** `POST /api/forward` from agent[i] to agent[i+1]  
**Backward channel (implicit):** The HTTP POST **blocks synchronously** until agent[i+1]'s entire subtree is exhausted. When the response returns, it is the backtrack signal — agent[i] continues its loop.

This satisfies the bidirectionality requirement without a separate `/backtrack` endpoint. The request-response cycle IS the two-way channel.

### Agent Validation (Stale Message Protection)

Every inter-agent and agent-environment message carries:
- `gameId` — unique per logical game
- `runId` — unique per search run (changes on restart/config change)

Agents and aggregator **drop messages with mismatched runId/gameId**, protecting against:
- Old processes still publishing from a previous run
- Race conditions during topology rebuild
- Duplicate or delayed messages

## How to Run

### Prerequisites
- Java 21 at `/Users/hasanbaev/jdk` (configured in `gradle.properties`)
- Docker + Docker Compose

### Start everything (recommended)
```bash
# Using Colima + Docker (СИБ-compatible)
# Colima must be running: colima start

# One-command setup from project root:
make up       # builds JARs + starts Docker stack
make logs     # watch environment logs
make ui       # start the Compose Desktop UI
make status   # verify health

# Or manually:
./gradlew :environment-service:shadowJar :queen-agent-service:shadowJar
cd devtools && docker-compose up --build -d
cd .. && ./gradlew :composeApp:run
```

> **Note on Colima**: The project uses `docker context use colima`. Ensure Colima is running before `docker-compose`. The build step (`shadowJar`) runs on the host JVM and JARs are simply `COPY`-d into the image — no Gradle inside Docker.

### Custom environment URL
```bash
QUEENS_ENVIRONMENT_URL=http://my-server:8080 ./gradlew :composeApp:run
# or via system property:
./gradlew :composeApp:run -Dqueens.environment.url=http://my-server:8080
```

### Run Environment standalone (without Docker)
```bash
./gradlew :environment-service:shadowJar :queen-agent-service:shadowJar
java -jar environment-service/build/libs/environment-1.0.0.jar --port=8080
```

### Web Target (unchanged — Phase 1-3 local mode)
```bash
./gradlew :composeApp:jsBrowserDevelopmentRun
```

## Key Design Decisions

1. **Environment embedded in UI JVM**: Satisfies "separate backend component" requirement while avoiding JAR distribution complexity for demo. Can be extracted to its own process trivially by running `EnvironmentServer` standalone.

2. **Queen agents as truly separate JVM processes**: Each agent is launched via `ProcessBuilder` with the same classpath. True process isolation. Ready to point to remote hosts.

3. **Synchronous HTTP as backtrack channel**: `POST /api/forward` blocks until the subtree is exhausted. This is clean, debuggable, and maps directly to the recursive backtracking algorithm. Timeout set to 30 minutes.

4. **No agent logic in Environment**: Environment only orchestrates lifecycle and aggregates events. The actual validation (`isValidPlacement`) and search logic live in `AgentRuntime`.

5. **Web targets unchanged**: `composeApp/commonMain` domain classes and `GameViewModel` are untouched (except minor accessibility changes). Web builds still use local in-memory backtracking.

## Edge Cases Handled

| Scenario | Handling |
|----------|---------|
| Config change during search | New `runId` generated; agents check runId on every message |
| N queens changed | `stopCurrentRun()` kills all agents; new run starts fresh |
| Agent crash | HTTP call from prev agent fails; exception caught; search terminates |
| Agent timeout/hang | 30-min HTTP timeout; stop command sent to all processes |
| UI reconnect mid-search | WebSocket reconnects; snapshot sent on connect |
| Stale events from old runId | Aggregator drops them (runId mismatch) |
| Multiple simultaneous commands | Only latest startGame wins; previous run stopped first |
| UI not rendering fast enough | SharedFlow with `extraBufferCapacity=256` absorbs bursts |
| Duplicate messages | Idempotent state updates (placed[col] = latest) |
