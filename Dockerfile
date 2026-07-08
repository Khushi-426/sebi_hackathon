# =========================================================
# DRHP Automation Platform — application image
# Multi-stage build: compile with the Maven wrapper, ship only the JRE + jar.
# =========================================================

# ---- Build stage ----
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app

# Copy wrapper + POM first so dependency resolution is cached as its own layer
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

# Now copy source and build the jar (tests skipped here; run them in CI instead)
COPY src ./src
RUN ./mvnw -B -q -DskipTests clean package \
    && mv target/*.jar target/app.jar

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre-jammy AS runtime

# curl only for the container HEALTHCHECK
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Run as non-root
RUN groupadd --system spring && useradd --system --gid spring spring

WORKDIR /app
COPY --from=build /app/target/app.jar app.jar
RUN chown spring:spring app.jar
USER spring:spring

EXPOSE 8080

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0" \
    SPRING_PROFILES_ACTIVE=api

HEALTHCHECK --interval=15s --timeout=5s --start-period=45s --retries=5 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
