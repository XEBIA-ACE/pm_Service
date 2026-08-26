# =============================================================================
# Stage 1 — Build
# Uses the official Maven + Eclipse Temurin 21 image to compile and package
# the application into a fat JAR.
# =============================================================================
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace

# Copy dependency descriptor first to leverage Docker layer caching.
# Dependencies are only re-downloaded when pom.xml changes.
COPY pom.xml .
RUN mvn dependency:go-offline -B --no-transfer-progress

# Copy the full source tree and build the application.
# Tests are skipped here; they should be run in CI before building the image.
COPY src ./src
RUN mvn package -DskipTests -B --no-transfer-progress

# =============================================================================
# Stage 2 — Runtime
# Uses a minimal JRE-only Alpine image to keep the final image small and
# reduce the attack surface.
# =============================================================================
FROM eclipse-temurin:21-jre-alpine AS runtime

# Create a non-root user and group for running the application
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy only the fat JAR produced in the build stage
COPY --from=build /workspace/target/*.jar app.jar

# Change ownership so the non-root user can read the JAR
RUN chown appuser:appgroup app.jar

USER appuser

# Expose the application port (matches SERVER_PORT / server.port in application.yml)
EXPOSE 8080

# JVM tuning flags suitable for containerised environments:
#   -XX:+UseContainerSupport          — respect cgroup CPU/memory limits
#   -XX:MaxRAMPercentage=75.0         — use up to 75 % of the container's RAM for the heap
#   -Djava.security.egd=...           — faster startup by using /dev/urandom for entropy
ENTRYPOINT ["java", \
            "-XX:+UseContainerSupport", \
            "-XX:MaxRAMPercentage=75.0", \
            "-Djava.security.egd=file:/dev/./urandom", \
            "-jar", "app.jar"]
