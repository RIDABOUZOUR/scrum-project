# Build stage
FROM maven:3.9.6-eclipse-temurin-21-jammy AS builder
WORKDIR /app
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
COPY lombok.config .
# Pre-fetch dependencies to improve build caching
RUN ./mvnw dependency:go-offline -B
COPY src ./src
# Build the application
RUN ./mvnw clean package -DskipTests -B

# Runtime stage
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Create a non-root user to run the application
RUN groupadd -r spring && useradd -r -g spring spring

# Install curl for the HEALTHCHECK (not present in the base JRE image)
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

USER spring:spring

COPY --from=builder /app/target/*.jar app.jar

# 8080: API, 8081: actuator (management port, keep it internal)
EXPOSE 8080 8081
HEALTHCHECK --interval=30s --timeout=3s \
  CMD curl -f http://localhost:8081/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
