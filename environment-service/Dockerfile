# ─────────────────────────────────────────────────────────────────────────────
# Pre-built JARs are expected at build time.
# Run before building this image:
#   ./gradlew :environment-service:shadowJar :queen-agent-service:shadowJar
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy pre-built fat JARs (built on host via Gradle shadowJar)
COPY environment-service/build/libs/environment-1.0.0.jar environment.jar
COPY queen-agent-service/build/libs/queen-agent-1.0.0.jar queen-agent.jar

# ── Database ──────────────────────────────────────────────────────────────────
ENV QUEENS_DB_URL=jdbc:postgresql://postgres:5432/queens_db
ENV QUEENS_DB_USER=queens_user
ENV QUEENS_DB_PASSWORD=queens_password

# ── Agent launcher ────────────────────────────────────────────────────────────
ENV QUEEN_AGENT_JAR=/app/queen-agent.jar

# ── Callback URL ──────────────────────────────────────────────────────────────
ENV QUEENS_ENV_CALLBACK_URL=http://environment:8080

EXPOSE 8080

ENTRYPOINT ["java", \
    "--add-opens=java.base/java.lang=ALL-UNNAMED", \
    "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED", \
    "-jar", "environment.jar"]
CMD ["--port=8080"]
