# Queens Project — convenience targets for Phase 4 distributed setup
#
# Usage:
#   make up     — build JARs + start Docker stack + show logs
#   make down   — stop Docker stack
#   make ui     — run the Compose Desktop UI
#   make logs   — tail environment logs
#   make build  — rebuild JARs only
#   make status — show container status

COMPOSE = docker-compose -f devtools/docker-compose.yml
GRADLE  = ./gradlew --no-daemon

.PHONY: up down ui logs build status

## Build JARs + start Docker stack
up: build
	$(COMPOSE) up --build -d
	@echo ""
	@echo "✅ Stack is up. Environment: http://localhost:8080/api/health"
	@echo "   Run UI: make ui"

## Stop Docker stack
down:
	$(COMPOSE) down

## Build fat JARs on host (required before Docker build)
build:
	$(GRADLE) :environment-service:shadowJar :queen-agent-service:shadowJar

## Run the Compose Desktop UI
ui:
	$(GRADLE) :composeApp:run

## Tail environment service logs
logs:
	$(COMPOSE) logs -f environment

## Show container status
status:
	$(COMPOSE) ps
	@echo ""
	@curl -s http://localhost:8080/api/health 2>/dev/null | python3 -m json.tool || echo "Environment not reachable"
