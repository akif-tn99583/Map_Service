# ---- Build Stage ----
FROM gradle:8.4-jdk21 AS builder
WORKDIR /app

# Copy source code and build files
COPY --chown=gradle:gradle . .

# Build the application (skip tests for faster build)
RUN gradle clean build -x test --no-daemon

# ---- Runtime Stage ----
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# Install required native libraries
RUN apt-get update && apt-get install -y libstdc++6 && rm -rf /var/lib/apt/lists/*

# Copy built JAR from builder
COPY --from=builder /app/build/libs/*.jar ./

# Expose port
EXPOSE 8086

# Run the application
ENTRYPOINT ["java", "-jar", "/app/maps_service.0.0.1.jar"]
