# Use an official OpenJDK image as the base image
FROM eclipse-temurin:17-jre-alpine

#Arguments declare
ARG JAR_VERSION

# Copy the JAR file into the container
COPY /build/libs/maps_service-${JAR_VERSION}.jar /app.jar

# Expose the application port (replace 8080 with your app's port if different)
EXPOSE 8081

# Define the command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
