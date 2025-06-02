#!/bin/bash

./gradlew clean compileJava
# Define constants
CONTAINER_NAME="maps-service"
IMAGE_NAME="maps-service-container"
JAR_VERSION="0.0.1"
HOST_PORT=8086
CONTAINER_PORT=8086

# Stop and remove the currently running container if it exists
if sudo docker ps -a --format '{{.Names}}' | grep -Eq "^${CONTAINER_NAME}$"; then
    echo "Stopping the currently running container (${CONTAINER_NAME})..."
    sudo docker stop "$CONTAINER_NAME"
    echo "Removing the stopped container (${CONTAINER_NAME})..."
    sudo docker rm "$CONTAINER_NAME"
fi

# Remove the previous image if it exists
IMAGE_ID=$(sudo docker images -q "$IMAGE_NAME")
if [ -n "$IMAGE_ID" ]; then
    echo "Removing the existing Docker image..."
    sudo docker rmi -f "$IMAGE_ID"
fi

# Build the new image
echo "Building the new Docker image..."
sudo docker build --build-arg JAR_VERSION="$JAR_VERSION" -t "$IMAGE_NAME" .

# Run the new container with the specified name
echo "Running the new Docker container (${CONTAINER_NAME})..."
sudo docker run -d --network="host" -p "$HOST_PORT:$CONTAINER_PORT" --name "$CONTAINER_NAME" "$IMAGE_NAME"
