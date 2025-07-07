package com.technonext.map_service.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.response.*;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Converter to transform TN Map JSON responses to DTOs
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TNMapConverter {

    private final ObjectMapper objectMapper;

    /**
     * Convert TN Map reverse geocode JSON response to LocationMarker
     */
    public LocationMarker fromReverseGeocodeJson(String jsonResponse, double lat, double lon) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);

            if (!root.path("status").asBoolean()) {
                log.warn("TNMap API returned error: {}", root.path("message").asText());
                return createDefaultLocationMarker(lat, lon);
            }

            JsonNode data = root.path("data");
            if (data.isMissingNode()) {
                return createDefaultLocationMarker(lat, lon);
            }

            log.info("Reverse geocode response: {}", data);

            return LocationMarker.builder()
                    .lat(lat)
                    .lng(lon)
                    .name(data.path("display_name").asText(null))
                    .address(data.path("display_address").asText(null))
                    .category(determinePlaceCategoryFromJson(data))
                    .source(PlaceSource.MAP_PIN)
                    .placeId(data.path("place_id").asText(null))
                    .build();

        } catch (JsonProcessingException e) {
            log.error("Failed to parse reverse geocode JSON response", e);
            throw new ServiceException("Failed to parse reverse geocode response", e);
        }
    }

    /**
     * Convert TN Map geocode JSON response to a list of LocationMarker objects
     */
    public List<LocationMarker> fromGeocodeJson(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);

            if (!root.path("status").asBoolean()) {
                log.warn("TNMap API returned error: {}", root.path("message").asText());
                return Collections.emptyList();
            }

            JsonNode dataArray = root.path("data");
            if (!dataArray.isArray() || dataArray.isEmpty()) {
                return Collections.emptyList();
            }

            log.info("Geocode response: {}", dataArray);
            List<LocationMarker> markers = new ArrayList<>();

            // Process each result
            for (JsonNode result : dataArray) {
                try {
                    // Extract coordinates
                    double lat = result.path("lat").asDouble();
                    double lng = result.path("lon").asDouble();

                    // Create marker and add to list
                    LocationMarker marker = LocationMarker.builder()
                            .lat(lat)
                            .lng(lng)
                            .name(result.path("name").asText(null))
                            .address(result.path("display_name").asText(null))
                            .category(List.of(mapStringToPlaceCategory(result.path("addresstype").asText(null))))
                            .source(PlaceSource.GEOCODING)
                            .placeId(result.path("place_id").asText(null))
                            .build();

                    markers.add(marker);
                } catch (Exception e) {
                    log.warn("Skipping invalid result in geocode response: {}", e.getMessage());
                }
            }

            return markers;

        } catch (JsonProcessingException e) {
            log.error("Failed to parse geocode JSON response", e);
            throw new ServiceException("Failed to parse geocode response", e);
        }
    }

    /**
     * Convert TN Map directions JSON response to RouteResponseDto
     */
    public RouteResponseDto fromDirectionsJson(String jsonResponse, DirectionsRequest request) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);

            if (!root.path("status").asBoolean()) {
                String errorMessage = root.path("message").asText("Unknown error");
                log.warn("TNMap API returned error: {}", errorMessage);
                throw new ServiceException("TNMap API error: " + errorMessage);
            }

            JsonNode routeResponse = root.path("data").path("routeResponse");
            log.info("Route response: {}", routeResponse);

            if (routeResponse.isMissingNode()) {
                log.warn("No route response found");
                return createEmptyRouteResponse(request);
            }

            // Extract routes
            JsonNode routesArray = routeResponse.path("routes");
            if (!routesArray.isArray() || routesArray.isEmpty()) {
                log.warn("No routes found in response");
                return createEmptyRouteResponse(request);
            }

            List<RouteDto> routes = new ArrayList<>();

            // Process each route
            for (JsonNode routeNode : routesArray) {
                RouteDto route = extractRouteDto(routeNode);
                if (route != null) {
                    routes.add(route);
                }
            }

            // Extract waypoints
            List<LatLng> waypoints = extractWaypoints(routeResponse.path("waypoints"));

            // Build final response
            return RouteResponseDto.builder()
                    .startLocation(request.getOrigin())
                    .endLocation(request.getDestination())
                    .routes(routes)
                    .waypoints(waypoints)
                    .build();

        } catch (JsonProcessingException e) {
            log.error("Failed to parse directions JSON response", e);
            throw new ServiceException("Failed to parse directions response", e);
        }
    }

    // Helper method to determine place category from JSON
    private List<PlaceCategory> determinePlaceCategoryFromJson(JsonNode data) {
        List<PlaceCategory> categories = new ArrayList<>();
        JsonNode addressTypes = data.path("addresstypes");

        if (addressTypes.isArray() && !addressTypes.isEmpty()) {
            for (JsonNode type : addressTypes) {
                PlaceCategory category = mapStringToPlaceCategory(type.asText());
                categories.add(category);
            }
            return categories;
        }

        // Default to POI
        return List.of(PlaceCategory.POI);
    }

    // Helper method to map string to PlaceCategory
    private PlaceCategory mapStringToPlaceCategory(String categoryString) {
        if (categoryString == null || categoryString.isEmpty()) {
            return PlaceCategory.POI;
        }

        String normalized = categoryString.toLowerCase().trim();

        return switch (normalized) {
            case "home", "residential", "house" -> PlaceCategory.HOME;
            case "work", "office", "business" -> PlaceCategory.WORK;
            case "airport", "aerodrome" -> PlaceCategory.AIRPORT;
            case "station", "bus_station", "train_station", "railway_station" -> PlaceCategory.STATION;
            case "landmark", "monument", "building" -> PlaceCategory.LANDMARK;
            case "neighborhood", "neighbourhood", "suburb", "locality" -> PlaceCategory.NEIGHBORHOOD;
            case "poi", "amenity", "tourism", "leisure", "restaurant", "shop" -> PlaceCategory.POI;
            default -> PlaceCategory.POI;
        };
    }

    // Helper method to extract RouteDto from JSON route node
    private RouteDto extractRouteDto(JsonNode routeNode) {
        try {
            // Extract basic route information
            Double distance = routeNode.path("distance").asDouble();
            Double duration = routeNode.path("duration").asDouble();
            String geometry = routeNode.path("geometry").asText();

            // Extract segments from legs
            List<Segment> segments = new ArrayList<>();
            JsonNode legsArray = routeNode.path("legs");

            if (legsArray.isArray()) {
                for (JsonNode leg : legsArray) {
                    segments.addAll(extractSegmentsFromLeg(leg));
                }
            }

            return RouteDto.builder()
                    .distance(distance)
                    .duration(duration)
                    .polyline(geometry)
                    .segments(segments)
                    .build();

        } catch (Exception e) {
            log.warn("Failed to extract route data: {}", e.getMessage());
            return null;
        }
    }

    // Helper method to extract segments from a leg
    private List<Segment> extractSegmentsFromLeg(JsonNode leg) {
        List<Segment> segments = new ArrayList<>();

        JsonNode stepsArray = leg.path("steps");
        if (!stepsArray.isArray()) {
            return segments;
        }

        for (int i = 0; i < stepsArray.size(); i++) {
            JsonNode step = stepsArray.get(i);

            try {
                // Extract basic step information
                Double distance = step.path("distance").asDouble();
                Double duration = step.path("duration").asDouble();
                String geometry = step.path("geometry").asText();

                // Extract start location from maneuver
                LatLng startLocation = extractLocationFromManeuver(step.path("maneuver"));

                // Extract end location from next step's maneuver or last intersection
                LatLng endLocation = null;
                if (i + 1 < stepsArray.size()) {
                    // Use next step's maneuver location as end location
                    endLocation = extractLocationFromManeuver(stepsArray.get(i + 1).path("maneuver"));
                } else {
                    // For last step, use last intersection
                    endLocation = extractEndLocationFromStep(step);
                }

                Segment segment = Segment.builder()
                        .distance(distance)
                        .duration(duration)
                        .polyline(geometry)
                        .startLocation(startLocation)
                        .endLocation(endLocation)
                        .build();

                segments.add(segment);

            } catch (Exception e) {
                log.warn("Failed to extract segment from step: {}", e.getMessage());
            }
        }

        return segments;
    }

    // Helper method to extract LatLng from maneuver
    private LatLng extractLocationFromManeuver(JsonNode maneuver) {
        if (maneuver.isMissingNode()) {
            return null;
        }

        JsonNode location = maneuver.path("location");
        if (location.isArray() && location.size() >= 2) {
            return LatLng.builder()
                    .longitude(location.get(0).asDouble()) // TNMap uses [lng, lat] format
                    .latitude(location.get(1).asDouble())
                    .build();
        }

        return null;
    }

    // Helper method to extract end location from step (for last step)
    private LatLng extractEndLocationFromStep(JsonNode step) {
        // Try to get from last intersection
        JsonNode intersections = step.path("intersections");
        if (intersections.isArray() && !intersections.isEmpty()) {
            JsonNode lastIntersection = intersections.get(intersections.size() - 1);
            JsonNode location = lastIntersection.path("location");

            if (location.isArray() && location.size() >= 2) {
                return LatLng.builder()
                        .longitude(location.get(0).asDouble())
                        .latitude(location.get(1).asDouble())
                        .build();
            }
        }

        return null;
    }

    // Helper method to extract waypoints
    private List<LatLng> extractWaypoints(JsonNode waypointsArray) {
        List<LatLng> waypoints = new ArrayList<>();

        if (!waypointsArray.isArray()) {
            return waypoints;
        }

        for (JsonNode waypoint : waypointsArray) {
            try {
                JsonNode location = waypoint.path("location");
                if (location.isArray() && location.size() >= 2) {
                    LatLng waypointLocation = LatLng.builder()
                            .longitude(location.get(0).asDouble()) // TNMap uses [lng, lat]
                            .latitude(location.get(1).asDouble())
                            .build();
                    waypoints.add(waypointLocation);
                }
            } catch (Exception e) {
                log.warn("Failed to extract waypoint: {}", e.getMessage());
            }
        }

        return waypoints;
    }

    // Helper method to create default location marker
    private LocationMarker createDefaultLocationMarker(double lat, double lon) {
        return LocationMarker.builder()
                .lat(lat)
                .lng(lon)
                .address("Location at " + lat + ", " + lon)
                .category(List.of(PlaceCategory.POI))
                .source(PlaceSource.FALLBACK_STATIC)
                .build();
    }

    // Helper method to create empty route response
    private RouteResponseDto createEmptyRouteResponse(DirectionsRequest request) {
        return RouteResponseDto.builder()
                .startLocation(request.getOrigin())
                .endLocation(request.getDestination())
                .routes(new ArrayList<>())
                .waypoints(new ArrayList<>())
                .build();
    }
}