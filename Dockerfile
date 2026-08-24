# ============================================================
# Dockerfile — Student Career Network
# Multi-stage build: Maven build → slim JRE image
# ============================================================

# Stage 1: Build with Maven
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app

# Copy Maven wrapper and POM first (layer caching)
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

# Download dependencies (cached layer if pom.xml unchanged)
RUN ./mvnw dependency:go-offline -B

# Copy source and build
COPY src ./src
RUN ./mvnw package -DskipTests -B

# Stage 2: Runtime with slim JRE
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app

# Non-root user for security
RUN addgroup -S careergroup && adduser -S careeruser -G careergroup
USER careeruser

# Copy the built JAR
COPY --from=builder /app/target/student-career-network-*.jar app.jar

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8080/api/health || exit 1

# Entry point
ENTRYPOINT ["java", "-jar", "-Xms256m", "-Xmx512m", "app.jar"]
