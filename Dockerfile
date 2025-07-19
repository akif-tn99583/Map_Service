# ---- Build Stage ----
FROM gradle:8.4-jdk21 AS builder

WORKDIR /app

# Copy source code and build files
COPY --chown=gradle:gradle . .

# Build the application (skip tests for faster build)
RUN gradle clean build -x test --no-daemon

# ---- Runtime Stage ----
FROM eclipse-temurin:21-jre-alpine AS runtime

# Install required native libraries
RUN apt-get update && apt-get install -y libstdc++6 && rm -rf /var/lib/apt/lists/*

# Create a non-root user for better security
RUN addgroup dravoogroup && adduser --ingroup dravoogroup --disabled-password dravooapp

# Set the working directory for the runtime container
WORKDIR /app

# Copy built JAR from builder
COPY --from=builder /app/build/libs/*.jar app.jar

# Create directory for any needed volume mounts with proper permissions
RUN mkdir -p /app/logs && chown -R dravooapp:dravoogroup /app

# Switch to non-root user
USER dravooapp

# Expose port
EXPOSE 8086

# Set environment variable with a default value
ENV SPRING_PROFILES_ACTIVE=dev

# Set the entrypoint to run the Spring Boot application with the environment variable
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=${SPRING_PROFILES_ACTIVE}"]
