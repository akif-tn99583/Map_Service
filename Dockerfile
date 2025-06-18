# Multi-stage build
FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /build

# Copy build files
COPY gradlew build.gradle settings.gradle ./
COPY gradle/ gradle/
COPY libs/ libs/

# Download dependencies
RUN ./gradlew dependencies --no-daemon

# Copy source and build
COPY src/ src/
RUN ./gradlew build --no-daemon -x test

# Runtime stage
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Install utilities using apt (not apk)
RUN apt-get update && apt-get install -y \
    curl \
    && rm -rf /var/lib/apt/lists/*

# Copy application
COPY --from=builder /build/build/libs/*.jar app.jar

# Set timezone
ARG TIMEZONE=UTC
ENV TZ=$TIMEZONE
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]