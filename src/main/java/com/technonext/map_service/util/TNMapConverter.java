package com.technonext.map_service.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.WaypointWithOrder;
import com.technonext.map_service.model.dto.response.*;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import com.technonext.network.model.MultiStopPointsRequest;
import com.technonext.network.model.ReverseV2Request;
import com.technonext.network.model.SearchByRadiusRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.technonext.map_service.common.constant.TNMapsConstants.*;

/**
 * Converter to transform TN Map JSON responses to DTOs
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TNMapConverter {

    private final ObjectMapper objectMapper;

    public ReverseV2Request convertToReverseGeocodeRequest(ReverseGeocodeRequest request) {
        try{
            return new ReverseV2Request.Builder(request.getLat(),request.getLon())
                    .acceptLanguage(request.getLanguage())
                    .limit(REVERSE_GEOCODE_RESULT_LIMIT)
                    .page(DEFAULT_PAGE)
                    .radius(REVERSE_GEOCODE_DEFAULT_RADIUS)
                    .build();
        }catch (Exception e){
            log.error("Failed to convert reverse geocode request to TNMap request",e);
            throw new ServiceException("Failed to convert reverse geocode request to TNMap request",e);
        }
    }

    public SearchByRadiusRequest convertToSearchByRadiusRequest(PlaceSearchRequest request) {
        try {
            return new SearchByRadiusRequest.Builder(request.getQuery())
                    .acceptLanguage(request.getLanguage())
                    .lat(request.getLat())
                    .lon(request.getLon())
                    .radius(GEOCODE_SEARCH_DEFAULT_RADIUS)
                    .page(DEFAULT_PAGE)
                    .limit(request.getLimit())
                    .build();
        } catch (Exception e) {
            log.error("Failed to convert reverse geocode request to TNMap request",e);
            throw new ServiceException("Failed to convert reverse geocode request to TNMap request",e);
        }
    }

    public MultiStopPointsRequest convertToMultiStopPointsRequest(DirectionsRequest request) {

        ArrayList<MultiStopPointsRequest.StopPoint> stopPoints = new ArrayList<>();

        int id = 1;

        List<WaypointWithOrder> waypoints = request.getWaypoints();
        if (waypoints != null && !waypoints.isEmpty()) {
            for (WaypointWithOrder waypoint : waypoints) {
                if (waypoint.getStoppage() != null) {
                    stopPoints.add(new MultiStopPointsRequest.StopPoint(
                            id++,
                            waypoint.getStoppage().getLatitude(),
                            waypoint.getStoppage().getLongitude()
                    ));
                }
            }
        }

        stopPoints.add(new MultiStopPointsRequest.StopPoint(
                id,
                request.getDestination().getLatitude(),
                request.getDestination().getLongitude()
        ));

        return new MultiStopPointsRequest(
                request.getOrigin().getLatitude(),
                request.getOrigin().getLongitude(),
                stopPoints,
                request.getMode().getTnMapsValue()
        );
    }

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
            JsonNode items = data.path("items");
            JsonNode firstItem = null;

            if (items.isArray() && !items.isEmpty()) {
                firstItem = items.get(0);
            } else {
                return null;
            }

            log.info("Reverse geocode response: {}", items);

            return LocationMarker.builder()
                    .lat(lat)
                    .lng(lon)
                    .name(firstItem.path("address").asText(null))
                    .address(firstItem.path("localArea").asText(null))
                    .category(determinePlaceCategoryFromJson(data))
                    .source(PlaceSource.MAP_PIN)
                    .placeId(firstItem.path("placeId").asText(null))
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

            JsonNode data = root.path("data");
            JsonNode items = data.path("items");

            if (items.isArray() && items.isEmpty()) {
                return Collections.emptyList();
            }

            log.info("Geocode response: {}", items);
            List<LocationMarker> markers = new ArrayList<>();

            // Process each result
            for (JsonNode result : items) {
                try {
                    // Extract coordinates
                    double lat = result.path("lat").asDouble();
                    double lng = result.path("lon").asDouble();

                    // Create marker and add to list
                    LocationMarker marker = LocationMarker.builder()
                            .lat(lat)
                            .lng(lng)
                            .name(result.path("address").asText(null))
                            .address(result.path("localArea").asText(null))
                            .category(determinePlaceCategoryFromJson(data))
                            .source(PlaceSource.GEOCODING)
                            .placeId(result.path("placeId").asText(null))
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

            JsonNode routeResponse = root.path("data");
            log.info("Route response: {}", routeResponse);

            if (routeResponse.isMissingNode()) {
                log.warn("No route response found");
                return createEmptyRouteResponse(request);
            }

            // Extract routes
            JsonNode routesArray = routeResponse.path("routeSummaries");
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

            // Build final response
            return RouteResponseDto.builder()
                    .startLocation(request.getOrigin())
                    .endLocation(request.getDestination())
                    .source("TN Map")
                    .routes(routes)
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
            default -> PlaceCategory.POI;
        };
    }

    // Helper method to extract RouteDto from JSON route node
    private RouteDto extractRouteDto(JsonNode routeNode) {
        try {
            // Extract basic route information
            Double distance = routeNode.path("distanceInMeters").asDouble();
            Double duration = routeNode.path("etaInSeconds").asDouble();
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
                        .waypointOrder(i)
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

    // Helper method to create an empty route response
    private RouteResponseDto createEmptyRouteResponse(DirectionsRequest request) {
        return RouteResponseDto.builder()
                .startLocation(request.getOrigin())
                .endLocation(request.getDestination())
                .routes(new ArrayList<>())
                .build();
    }
}