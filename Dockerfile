# =============================================================
# Multi-stage Dockerfile for Virtual Try-On (DressBlender)
# Java 21 LTS (Eclipse Temurin)
# =============================================================

# ─────────────────────────────────────────────────────────────
# Stage 1 — Build
# Uses the full JDK to compile and package the application.
# jOOQ code generation is SKIPPED here; generate sources locally
# before building the image (see README §Docker).
# ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /workspace

# Cache Maven dependencies before copying source
COPY pom.xml ./
RUN --mount=type=cache,target=/root/.m2 \
    mvn -f pom.xml dependency:go-offline -B 2>/dev/null || true

# Install Maven (Alpine doesn't include it)
RUN apk add --no-cache maven

# Copy the project and build — skip jOOQ code-gen and tests for the image
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -f pom.xml package -DskipTests -Djooq.codegen.skip=true -B

# Extract Spring Boot layered jar for optimised runtime image
RUN java -Djarmode=layertools \
    -jar target/virtual-tryon-*.jar extract \
    --destination target/extracted

# ─────────────────────────────────────────────────────────────
# Stage 2 — Runtime
# Minimal JRE image — no compiler, no build tools.
# ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

# Security: run as a non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

WORKDIR /app

# Copy layered jar slices (see Spring Boot layered jar docs)
COPY --from=builder --chown=appuser:appgroup /workspace/target/extracted/dependencies          ./
COPY --from=builder --chown=appuser:appgroup /workspace/target/extracted/spring-boot-loader    ./
COPY --from=builder --chown=appuser:appgroup /workspace/target/extracted/snapshot-dependencies ./
COPY --from=builder --chown=appuser:appgroup /workspace/target/extracted/application           ./

# Expose application port
EXPOSE 8080

# Health check — relies on Spring Actuator
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health || exit 1

# JVM tuning: container-aware memory + G1GC
ENV JAVA_OPTS="-XX:+UseContainerSupport \
    -XX:MaxRAMPercentage=75.0 \
    -XX:+UseG1GC \
    -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher"]
