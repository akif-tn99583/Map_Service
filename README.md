# TN Map Service

A robust, fault-tolerant map service API that provides geocoding, routing, and place search functionality with multiple provider fallbacks.

## Overview

The TN Map Service is a Spring Boot application that provides essential map-related services for location-based applications. It's designed with a fail-safe architecture that first tries the TN proprietary map SDK, then falls back to Google Maps if needed. This ensures high availability and reliability of map services.

## Features

* **Reverse Geocoding**: Convert latitude and longitude coordinates to human-readable addresses
* **Places Search**: Find places based on text queries
* **Distance Matrix**: Calculate distance and ETA between points
* **Detailed Routing**: Get step-by-step navigation with polylines and instructions
* **Fallback Architecture**: Automatic failover between map providers
* **Asynchronous API**: Non-blocking operations using CompletableFuture
* **Swagger Documentation**: Comprehensive API documentation

## Architecture

The service follows a multi-layered architecture with:

1. **Controller Layer**: REST endpoints with proper documentation
2. **Service Layer**: Business logic with provider orchestration
3. **Implementation Layer**: Provider-specific implementations
4. **SDK Integration**: Integration with both TN Map SDK and Google Maps API

### Provider Fallback Flow

```
Client Request → MapsController → MapService
                                     ↓
                                 TNMapService
                                     ↓
                         (If fails) GoogleMapService
                                     ↓
                              Response to Client
```

## API Endpoints

### Reverse Geocoding
```
GET /api/v1/maps/reverse-geocode?lat={latitude}&lon={longitude}&language={language}
```
Converts geographic coordinates to a readable address.

**Parameters:**
- `lat` (required): Latitude coordinate (e.g., 23.8103)
- `lon` (required): Longitude coordinate (e.g., 90.4125)
- `language` (optional, default: "en"): Language code in ISO 639-1 format

**Response Model:**
```json
{
  "success": true,
  "message": "Success message",
  "data": {
    "results": [
      {
        "placeId": "ChIJ...",
        "formattedAddress": "Full address string",
        "latitude": 23.8103,
        "longitude": 90.4125,
        "types": ["street_address", "political"],
        "addressComponents": [
          {
            "longName": "Component name",
            "shortName": "Short name",
            "types": ["component_type"]
          }
        ]
      }
    ]
  }
}
```

### Places Search
```
GET /api/v1/maps/places/search?query={searchText}&language={language}&limit={limit}
```
Searches for places based on text input. This endpoint performs a text-based search for places and returns matching locations with their details.

**Parameters:**
- `query` (required): The search query text (e.g., "restaurants in Dhaka")
- `language` (optional, default: "en"): Language code in ISO 639-1 format
- `limit` (optional, default: 10): Maximum number of results to return

**Response Model:**
```json
{
  "success": true,
  "message": "Success message",
  "data": {
    "places": [
      {
        "placeId": "ChIJ...",
        "name": "Place Name",
        "lat": 23.8103,
        "lng": 90.4125
      }
    ]
  }
}
```

### Distance Matrix
```
GET /api/v1/maps/distance-matrix?fromLat={latitude}&fromLon={longitude}&toLat={latitude}&toLon={longitude}&mode={mode}
```
Calculates distance and estimated time of arrival between two points.

**Parameters:**
- `fromLat` (required): Starting point latitude (e.g., 23.8100337)
- `fromLon` (required): Starting point longitude (e.g., 90.4164449)
- `toLat` (required): Destination latitude (e.g., 23.8029085)
- `toLon` (required): Destination longitude (e.g., 90.422608)
- `mode` (optional, default: "driving"): Travel mode (options: "driving", "walking", "bicycling", "transit")

**Response Model:**
```json
{
  "success": true,
  "message": "Success message",
  "data": {
    "success": true,
    "message": "OK",
    "distanceInMeters": 2500,
    "durationInSeconds": 420
  }
}
```

### Distance Matrix Details
```
GET /api/v1/maps/distance-matrix-details?fromLat={latitude}&fromLon={longitude}&toLat={latitude}&toLon={longitude}&mode={mode}
```
Provides detailed routing information between points including steps, polylines, and instructions.

**Parameters:**
- `fromLat` (required): Starting point latitude (e.g., 23.8100337)
- `fromLon` (required): Starting point longitude (e.g., 90.4164449)
- `toLat` (required): Destination latitude (e.g., 23.8029085)
- `toLon` (required): Destination longitude (e.g., 90.422608)
- `mode` (optional, default: "driving"): Travel mode (options: "driving", "walking", "bicycling", "transit")

**Response Model:**
```json
{
  "success": true,
  "message": "Success message",
  "data": {
    "success": true,
    "message": "OK",
    "routes": [
      {
        "summary": "Route summary",
        "distanceInMeters": 2500,
        "durationInSeconds": 420,
        "encodedPolyline": "encoded_polyline_string",
        "legs": [
          {
            "distanceInMeters": 2500,
            "durationInSeconds": 420,
            "startAddress": "Origin address",
            "endAddress": "Destination address",
            "steps": [
              {
                "distanceInMeters": 150,
                "durationInSeconds": 30,
                "instructions": "Turn right onto Main St",
                "encodedPolyline": "encoded_polyline_string",
                "travelMode": "DRIVING",
                "maneuver": "turn-right",
                "startLocation": {
                  "latitude": 23.8100337,
                  "longitude": 90.4164449
                },
                "endLocation": {
                  "latitude": 23.8095,
                  "longitude": 90.4170
                }
              }
            ]
          }
        ],
        "waypoints": [
          {
            "name": "Origin",
            "latitude": 23.8100337,
            "longitude": 90.4164449
          },
          {
            "name": "Destination",
            "latitude": 23.8029085,
            "longitude": 90.422608
          }
        ]
      }
    ]
  }
}
```

## Data Models

The service uses several data models to structure requests and responses:

### Common Response Wrapper

All API responses are wrapped in a common `ApiResponse` structure:

```java
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
}
```

### Geocoding Models

**GeocodingResponse**
```java
public class GeocodingResponse {
    private boolean success;
    private String message;
    private List<GeocodingResult> results;
    
    public static class GeocodingResult {
        private String placeId;
        private String formattedAddress;
        private double latitude;
        private double longitude;
        private List<String> types;
        private List<AddressComponent> addressComponents;
        
        public static class AddressComponent {
            private String longName;
            private String shortName;
            private List<String> types;
        }
    }
}
```

### Distance Matrix Models

**DistanceResponse**
```java
public class DistanceResponse {
    private boolean success;
    private String message;
    private int distanceInMeters;
    private int durationInSeconds;
}
```

**DirectionsResponse**
```java
public class DirectionsResponse {
    private boolean success;
    private String message;
    private List<Route> routes;
    
    public static class Route {
        private String summary;
        private int distanceInMeters;
        private int durationInSeconds;
        private String encodedPolyline;
        private List<Leg> legs;
        private List<Waypoint> waypoints;
        
        public static class Leg {
            private int distanceInMeters;
            private int durationInSeconds;
            private String startAddress;
            private String endAddress;
            private List<Step> steps;
        }
        
        public static class Step {
            private int distanceInMeters;
            private int durationInSeconds;
            private String instructions;
            private String encodedPolyline;
            private String travelMode;
            private String maneuver;
            private Location startLocation;
            private Location endLocation;
        }
        
        public static class Waypoint {
            private String name;
            private double latitude;
            private double longitude;
        }
    }
}
```

### Places Search Models

**PlaceSearchResponse**
```java
public class PlaceSearchResponse {
    private List<Place> places;
    
    public static class Place {
        private String placeId;
        private String name;
        private double lat;
        private double lng;
    }
}
```

### Location Model

```java
public class Location {
    private double latitude;
    private double longitude;
}
```

## Configuration

The service requires the following configuration properties:

```properties
# Google Maps Configuration
google.maps.api-key=YOUR_GOOGLE_MAPS_API_KEY

# TN Maps SDK Configuration (configuration is managed internally by the SDK)
```

## Dependencies

* Spring Boot
* Spring Web Reactive (WebFlux)
* Lombok
* TN Map SDK (proprietary)
* Swagger/OpenAPI

## Development

### Prerequisites

* Java 21 or higher
* Gradle 7.0 or higher
* Google Maps API key
* TN Map SDK access

### Building

```bash
./gradlew clean build
```

### Running

```bash
./gradlew bootRun
```

Or run the generated JAR file:

```bash
java -jar build/libs/map-service-0.0.1-SNAPSHOT.jar
```

### API Documentation

Swagger UI is available at: `http://localhost:8080/swagger-ui.html`