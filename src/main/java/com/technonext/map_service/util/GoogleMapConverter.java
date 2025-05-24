// Updated GoogleMapConverter - with clean simple DTO conversion
package com.technonext.map_service.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteDto;
import com.technonext.map_service.model.dto.response.Segment;
import com.technonext.map_service.model.google.SimpleGeocodingResponse;
import com.technonext.map_service.model.google.SimpleGeocodingResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Converter for Google Maps API responses to our DTOs
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class GoogleMapConverter {

    private final ObjectMapper objectMapper;


    private final AddressProcessor addressProcessor;

    /**
     * Convert geocoding response to a cleaned LocationMarker using AddressProcessor.
     */
    public LocationMarker fromSimpleGeocodingResponse(SimpleGeocodingResponse response) {
        try {
            if (!isSuccessfulResponse(response) || response.results == null || response.results.isEmpty()) {
                return createDefaultMarker();
            }

            List<String> addressCandidates = new ArrayList<>();
            List<String> allTypes = new ArrayList<>();

            // Collect formatted addresses + component parts from all results
            for (SimpleGeocodingResult result : response.results) {
                if (result.formatted_address != null && !result.formatted_address.isEmpty()) {
                    addressCandidates.add(result.formatted_address);
                }

                if (result.types != null) {
                    allTypes.addAll(result.types);
                }
            }

            // Clean and build readable address
            String finalAddress = addressProcessor.processAddress(addressCandidates);

            // Use first result's location
            SimpleGeocodingResult primary = response.results.getFirst();

            return LocationMarker.builder()
                    .lat(primary.geometry.location.lat)
                    .lng(primary.geometry.location.lng)
                    .address(finalAddress != null ? finalAddress : "Unknown location")
                    .category(extractCategoryFromTypes(allTypes))
                    .source("google_maps")
                    .build();

        } catch (Exception e) {
            log.error("Error converting geocoding response: {}", e.getMessage());
            return createDefaultMarker();
        }
    }


    /**
     * Extract category from list of type strings - NO ENUM ISSUES!
     */
    private String extractCategoryFromTypes(List<String> types) {
        if (types == null || types.isEmpty()) {
            return "location";
        }

        Set<String> categories = new HashSet<>();

        for (String type : types) {
            String typeStr = type.toLowerCase();
            // Filter out generic types
            if (!typeStr.equals("political") &&
                    !typeStr.equals("establishment") &&
                    !typeStr.equals("point_of_interest")) {
                categories.add(typeStr);
            }
        }

        return categories.isEmpty() ? "location" : String.join(", ", categories);
    }

    /**
     * Check if simple response indicates success
     */
    private boolean isSuccessfulResponse(SimpleGeocodingResponse response) {
        if (response == null || response.status == null) {
            return false;
        }
        return "OK".equals(response.status) || "ZERO_RESULTS".equals(response.status);
    }


    /**
     * Parse Places API response to LocationMarkers (for geocoding) - OLD METHOD
     */
    public List<LocationMarker> parseToLocationMarkers(String jsonString, int limit) {
        try {
            JsonNode root = objectMapper.readTree(jsonString);

            if (!isSuccessfulResponseJson(root)) {
                return Collections.emptyList();
            }

            JsonNode results = root.get("results");
            if (results == null || !results.isArray()) {
                return Collections.emptyList();
            }

            List<LocationMarker> markers = new ArrayList<>();
            int count = 0;

            for (JsonNode result : results) {
                if (count >= limit) break;

                try {
                    LocationMarker marker = createLocationMarkerFromJson(result);
                    if (marker != null) {
                        markers.add(marker);
                        count++;
                    }
                } catch (Exception e) {
                    log.warn("Skipping invalid result in places search: {}", e.getMessage());
                }
            }

            return markers;

        } catch (Exception e) {
            log.error("Error parsing places search response: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Parse Directions API response to RouteDtos - OLD METHOD
     */
    public List<RouteDto> parseToRouteDtos(String jsonString) {
        try {
            JsonNode root = objectMapper.readTree(jsonString);

            if (!isSuccessfulResponseJson(root)) {
                return Collections.emptyList();
            }

            JsonNode routes = root.get("routes");
            if (routes == null || !routes.isArray()) {
                return Collections.emptyList();
            }

            List<RouteDto> routeDtos = new ArrayList<>();

            for (JsonNode route : routes) {
                try {
                    RouteDto routeDto = createRouteDtoFromJson(route);
                    if (routeDto != null) {
                        routeDtos.add(routeDto);
                    }
                } catch (Exception e) {
                    log.warn("Skipping invalid route: {}", e.getMessage());
                }
            }

            return routeDtos;

        } catch (Exception e) {
            log.error("Error parsing directions response: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    // Helper methods for old JSON parsing (will remove once all APIs are converted)
    private LocationMarker createLocationMarkerFromJson(JsonNode result) {
        try {
            JsonNode geometry = result.get("geometry");
            if (geometry == null) return null;

            JsonNode location = geometry.get("location");
            if (location == null) return null;

            double lat = location.get("lat").asDouble();
            double lng = location.get("lng").asDouble();

            String address = "Unknown location";
            if (result.has("formatted_address")) {
                address = result.get("formatted_address").asText();
            } else if (result.has("name")) {
                address = result.get("name").asText();
            }

            String category = extractCategoryFromJson(result);

            return LocationMarker.builder()
                    .lat(lat)
                    .lng(lng)
                    .address(address)
                    .category(category)
                    .source("google_maps")
                    .build();

        } catch (Exception e) {
            log.warn("Error creating LocationMarker from JSON: {}", e.getMessage());
            return null;
        }
    }

    private RouteDto createRouteDtoFromJson(JsonNode route) {
        try {
            JsonNode legs = route.get("legs");
            if (legs == null || !legs.isArray() || legs.isEmpty()) {
                return null;
            }

            double totalDistance = 0;
            double totalDuration = 0;
            List<Segment> segments = new ArrayList<>();

            for (JsonNode leg : legs) {
                if (leg.has("distance")) {
                    totalDistance += leg.get("distance").get("value").asDouble();
                }
                if (leg.has("duration")) {
                    totalDuration += leg.get("duration").get("value").asDouble();
                }

                JsonNode steps = leg.get("steps");
                if (steps != null && steps.isArray()) {
                    for (JsonNode step : steps) {
                        Segment segment = createSegmentFromJson(step);
                        if (segment != null) {
                            segments.add(segment);
                        }
                    }
                }
            }

            String polyline = null;
            if (route.has("overview_polyline") && route.get("overview_polyline").has("points")) {
                polyline = route.get("overview_polyline").get("points").asText();
            }

            return RouteDto.builder()
                    .distance(totalDistance)
                    .duration(totalDuration)
                    .polyline(polyline)
                    .segments(segments)
                    .build();

        } catch (Exception e) {
            log.warn("Error creating RouteDto from JSON: {}", e.getMessage());
            return null;
        }
    }

    private Segment createSegmentFromJson(JsonNode step) {
        try {
            double distance = 0;
            double duration = 0;
            String polyline = null;

            if (step.has("distance")) {
                distance = step.get("distance").get("value").asDouble();
            }
            if (step.has("duration")) {
                duration = step.get("duration").get("value").asDouble();
            }
            if (step.has("polyline") && step.get("polyline").has("points")) {
                polyline = step.get("polyline").get("points").asText();
            }

            return Segment.builder()
                    .distance(distance)
                    .duration(duration)
                    .polyline(polyline)
                    .build();

        } catch (Exception e) {
            log.warn("Error creating Segment from JSON: {}", e.getMessage());
            return null;
        }
    }

    private String extractCategoryFromJson(JsonNode result) {
        Set<String> categories = new HashSet<>();

        if (result.has("types") && result.get("types").isArray()) {
            for (JsonNode type : result.get("types")) {
                String typeStr = type.asText().toLowerCase();
                if (!typeStr.equals("political") &&
                        !typeStr.equals("establishment") &&
                        !typeStr.equals("point_of_interest")) {
                    categories.add(typeStr);
                }
            }
        }

        return categories.isEmpty() ? "location" : String.join(", ", categories);
    }

    private boolean isSuccessfulResponseJson(JsonNode response) {
        if (response == null || !response.has("status")) {
            return false;
        }
        String status = response.get("status").asText();
        return "OK".equals(status) || "ZERO_RESULTS".equals(status);
    }

    private LocationMarker createDefaultMarker() {
        return LocationMarker.builder()
                .lat(0.0)
                .lng(0.0)
                .address("Unknown location")
                .category("unknown")
                .source("google_maps")
                .build();
    }
}