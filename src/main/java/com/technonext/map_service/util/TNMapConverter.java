package com.technonext.map_service.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
 * Converter to transform TN Map JSON responses to LocationMarker DTOs
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TNMapConverter {

    private final AddressProcessor addressProcessor;
    private final ObjectMapper objectMapper;

    /**
     * Convert TN Map reverse geocode JSON response to LocationMarker
     */
    public LocationMarker fromReverseGeocodeJson(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);

            if (!root.path("status").asBoolean()) {
                log.warn("TNMap API returned error: {}", root.path("message").asText());
                return createDefaultMarker();
            }

            JsonNode data = root.path("data");
            if (data.isMissingNode()) {
                return createDefaultMarker();
            }

            // Extract coordinates
            double lat = data.path("lat").asDouble();
            double lng = data.path("lon").asDouble();

            // Collect all address components for processing
            List<String> addressParts = new ArrayList<>();

            // Add primary identifiers
            addIfNotNull(addressParts, data.path("display_name").asText(null));
            addIfNotNull(addressParts, data.path("display_address").asText(null));

            // Add address components if available
            JsonNode addressNode = data.path("address");
            if (!addressNode.isMissingNode()) {
                // Add all address fields if they exist
                addIfNotNull(addressParts, addressNode.path("road").asText(null));
                addIfNotNull(addressParts, addressNode.path("suburb").asText(null));
                addIfNotNull(addressParts, addressNode.path("borough").asText(null));
                addIfNotNull(addressParts, addressNode.path("city").asText(null));
                addIfNotNull(addressParts, addressNode.path("district").asText(null));
                addIfNotNull(addressParts, addressNode.path("division").asText(null));
                addIfNotNull(addressParts, addressNode.path("municipality").asText(null));
                addIfNotNull(addressParts, addressNode.path("postcode").asText(null));
                addIfNotNull(addressParts, addressNode.path("thana").asText(null));

                // Build country with code if available
                String country = addressNode.path("country").asText(null);
                String countryCode = addressNode.path("country_code").asText(null);
                if (country != null) {
                    String countryText = country;
                    if (countryCode != null) {
                        countryText += " (" + countryCode.toUpperCase() + ")";
                    }
                    addressParts.add(countryText);
                }
            }

            // Process address components using AddressProcessor
            String formattedAddress;
            if (!addressParts.isEmpty()) {
                formattedAddress = addressProcessor.processAddress(addressParts);
            } else {
                formattedAddress = "Location at " + lat + ", " + lng;
            }

            // Get category from response or use default
            PlaceCategory category = determinePlaceCategoryFromJson(data);

            return LocationMarker.builder()
                    .lat(lat)
                    .lng(lng)
                    .address(formattedAddress)
                    .category(List.of(category))
                    .source(PlaceSource.MAP_PIN)
                    .placeId(data.path("place_id").asText(null))
                    .build();

        } catch (Exception e) {
            log.error("Error converting TN reverse geocode JSON response: {}", e.getMessage(), e);
            return createDefaultMarker();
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

            List<LocationMarker> markers = new ArrayList<>();

            // Process each result
            for (JsonNode result : dataArray) {
                try {
                    // Extract coordinates
                    double lat = result.path("lat").asDouble();
                    double lng = result.path("lon").asDouble();

                    // Use display_name as primary address, fallback to display_address
                    String formattedAddress = result.path("display_name").asText(null);
                    if (formattedAddress == null || formattedAddress.isEmpty()) {
                        formattedAddress = result.path("display_address").asText(null);
                    }
                    if (formattedAddress == null || formattedAddress.isEmpty()) {
                        formattedAddress = "Location at " + lat + ", " + lng;
                    }

                    // Determine category using enum
                    PlaceCategory category = determinePlaceCategoryFromJson(result);

                    // Create marker and add to list
                    LocationMarker marker = LocationMarker.builder()
                            .lat(lat)
                            .lng(lng)
                            .address(formattedAddress)
                            .category(List.of(category))
                            .source(PlaceSource.GEOCODING)
                            .placeId(result.path("place_id").asText(null))
                            .build();

                    markers.add(marker);
                } catch (Exception e) {
                    log.warn("Skipping invalid result in geocode response: {}", e.getMessage());
                }
            }

            return markers;
        } catch (Exception e) {
            log.error("Error converting TN geocode JSON response to list: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * Convert TN Map directions JSON response to RouteResponseDto
     */
    public RouteResponseDto fromDirectionsJson(String jsonResponse, LatLng startLocation, LatLng endLocation) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);

            if (!root.path("status").asBoolean()) {
                log.warn("TNMap API returned error: {}", root.path("message").asText());
                return createEmptyRouteResponse(startLocation, endLocation);
            }

            JsonNode routeResponse = root.path("data").path("routeResponse");
            if (routeResponse.isMissingNode()) {
                return createEmptyRouteResponse(startLocation, endLocation);
            }

            JsonNode routesArray = routeResponse.path("routes");
            if (!routesArray.isArray() || routesArray.isEmpty()) {
                log.warn("No routes found in TNMap response");
                return createEmptyRouteResponse(startLocation, endLocation);
            }

            // Convert ALL routes from TNMap response
            List<RouteDto> routes = new ArrayList<>();

            for (JsonNode tnRoute : routesArray) {
                try {
                    RouteDto convertedRoute = convertJsonRouteToRouteDto(tnRoute);
                    if (convertedRoute != null) {
                        routes.add(convertedRoute);
                    }
                } catch (Exception e) {
                    log.warn("Skipping invalid route in response: {}", e.getMessage());
                }
            }

            // Build the complete response
            return RouteResponseDto.builder()
                    .startLocation(startLocation)
                    .endLocation(endLocation)
                    .routes(routes)
                    .build();

        } catch (Exception e) {
            log.error("Error converting TN directions JSON response: {}", e.getMessage(), e);
            return createEmptyRouteResponse(startLocation, endLocation);
        }
    }

    /**
     * Helper method to add non-null, non-empty strings to a list
     */
    private void addIfNotNull(List<String> list, String value) {
        if (value != null && !value.isEmpty() && !"null".equals(value)) {
            list.add(value);
        }
    }

    /**
     * Determine PlaceCategory from JSON node
     */
    private PlaceCategory determinePlaceCategoryFromJson(JsonNode data) {
        // Check category field first
        String category = data.path("category").asText(null);
        if (category != null && !category.isEmpty()) {
            return mapStringToPlaceCategory(category);
        }

        // Check type field
        String type = data.path("type").asText(null);
        if (type != null && !type.isEmpty()) {
            return mapStringToPlaceCategory(type);
        }

        // Check addresstypes array (for geocode responses)
        JsonNode addressTypes = data.path("addresstypes");
        if (addressTypes.isArray() && !addressTypes.isEmpty()) {
            return mapStringToPlaceCategory(addressTypes.get(0).asText());
        }

        // Check addresstype field (for reverse geocode responses)
        String addressType = data.path("addresstype").asText(null);
        if (addressType != null && !addressType.isEmpty()) {
            return mapStringToPlaceCategory(addressType);
        }

        // Default to POI
        return PlaceCategory.POI;
    }

    /**
     * Map string values to PlaceCategory enum
     */
    private PlaceCategory mapStringToPlaceCategory(String categoryString) {
        if (categoryString == null || categoryString.isEmpty()) {
            return PlaceCategory.POI;
        }

        String normalized = categoryString.toLowerCase().trim();

        // Map common category strings to enum values
        return switch (normalized) {
            case "home", "residential", "house" -> PlaceCategory.HOME;
            case "work", "office", "business" -> PlaceCategory.WORK;
            case "airport", "aerodrome" -> PlaceCategory.AIRPORT;
            case "station", "bus_station", "train_station", "railway_station" -> PlaceCategory.STATION;
            case "landmark", "monument", "building" -> PlaceCategory.LANDMARK;
            case "neighborhood", "neighbourhood", "suburb", "locality" -> PlaceCategory.NEIGHBORHOOD;
            case "poi", "amenity", "tourism", "leisure", "restaurant", "shop" -> PlaceCategory.POI;
            default ->
                // For any unrecognized category, default to POI
                    PlaceCategory.POI;
        };
    }

    /**
     * Convert JSON Route to our RouteDto with proper polyline handling
     */
    private RouteDto convertJsonRouteToRouteDto(JsonNode tnRoute) {
        if (tnRoute == null) {
            return null;
        }

        // Use route geometry if available
        String routePolyline = tnRoute.path("geometry").asText(null);

        RouteDto routeDto = RouteDto.builder()
                .distance(tnRoute.path("distance").asDouble())
                .duration(tnRoute.path("duration").asDouble())
                .polyline(routePolyline)
                .build();

        // Convert legs to segments
        List<Segment> segments = new ArrayList<>();

        JsonNode legsArray = tnRoute.path("legs");
        if (legsArray.isArray()) {
            for (JsonNode leg : legsArray) {
                segments.addAll(convertJsonLegToSegments(leg));
            }
        }

        routeDto.setSegments(segments);
        return routeDto;
    }

    /**
     * Convert JSON Leg to segments with proper coordinate extraction
     */
    private List<Segment> convertJsonLegToSegments(JsonNode leg) {
        List<Segment> segments = new ArrayList<>();

        JsonNode stepsArray = leg.path("steps");
        if (!stepsArray.isArray()) {
            return segments;
        }

        for (int i = 0; i < stepsArray.size(); i++) {
            try {
                JsonNode step = stepsArray.get(i);
                Segment segment = convertJsonStepToSegment(step, i, stepsArray);
                if (segment != null) {
                    segments.add(segment);
                }
            } catch (Exception e) {
                log.warn("Skipping invalid step in leg: {}", e.getMessage());
            }
        }

        return segments;
    }

    /**
     * Convert JSON Step to Segment with start/end location extraction
     */
    private Segment convertJsonStepToSegment(JsonNode step, int stepIndex, JsonNode allSteps) {
        if (step == null) {
            return null;
        }

        Segment segment = new Segment();

        // Set basic properties
        segment.setDistance(step.path("distance").asDouble());
        segment.setDuration(step.path("duration").asDouble());
        segment.setPolyline(step.path("geometry").asText(null));

        // Extract start and end locations
        segment.setStartLocation(extractJsonSegmentStart(step));
        segment.setEndLocation(extractJsonSegmentEnd(step, stepIndex, allSteps));

        return segment;
    }

    /**
     * Extract start location for a segment from JSON Step
     */
    private LatLng extractJsonSegmentStart(JsonNode step) {
        // Priority 1: Use maneuver location
        JsonNode maneuver = step.path("maneuver");
        if (!maneuver.isMissingNode()) {
            JsonNode location = maneuver.path("location");
            if (location.isArray() && location.size() >= 2) {
                return createLatLngFromJsonArray(location);
            }
        }

        // Priority 2: Use first intersection location
        JsonNode intersections = step.path("intersections");
        if (intersections.isArray() && !intersections.isEmpty()) {
            JsonNode firstIntersection = intersections.get(0);
            JsonNode location = firstIntersection.path("location");
            if (location.isArray() && location.size() >= 2) {
                return createLatLngFromJsonArray(location);
            }
        }

        return null;
    }

    /**
     * Extract end location for a segment from JSON Step
     */
    private LatLng extractJsonSegmentEnd(JsonNode step, int stepIndex, JsonNode allSteps) {
        // Priority 1: Use next step's maneuver location
        if (stepIndex + 1 < allSteps.size()) {
            JsonNode nextStep = allSteps.get(stepIndex + 1);
            JsonNode nextManeuver = nextStep.path("maneuver");
            if (!nextManeuver.isMissingNode()) {
                JsonNode location = nextManeuver.path("location");
                if (location.isArray() && location.size() >= 2) {
                    return createLatLngFromJsonArray(location);
                }
            }
        }

        // Priority 2: Use last intersection location in current step
        JsonNode intersections = step.path("intersections");
        if (intersections.isArray() && !intersections.isEmpty()) {
            JsonNode lastIntersection = intersections.get(intersections.size() - 1);
            JsonNode location = lastIntersection.path("location");
            if (location.isArray() && location.size() >= 2) {
                return createLatLngFromJsonArray(location);
            }
        }

        return null;
    }

    /**
     * Helper method to create LatLng from JSON coordinate array
     * TNMap uses [longitude, latitude] format
     */
    private LatLng createLatLngFromJsonArray(JsonNode coordinates) {
        if (coordinates == null || !coordinates.isArray() || coordinates.size() < 2) {
            return null;
        }

        // TNMap coordinate format: [longitude, latitude]
        return LatLng.builder()
                .longitude(coordinates.get(0).asDouble())  // longitude is first
                .latitude(coordinates.get(1).asDouble())   // latitude is second
                .build();
    }

    /**
     * Create a default marker when conversion fails
     */
    private LocationMarker createDefaultMarker() {
        return LocationMarker.builder()
                .lat(0)
                .lng(0)
                .address("Unknown location")
                .category(List.of(PlaceCategory.POI))
                .source(PlaceSource.FALLBACK_STATIC)
                .build();
    }

    /**
     * Create empty route response when conversion fails
     */
    private RouteResponseDto createEmptyRouteResponse(LatLng startLocation, LatLng endLocation) {
        return RouteResponseDto.builder()
                .startLocation(startLocation != null ? startLocation : createDefaultLatLng())
                .endLocation(endLocation != null ? endLocation : createDefaultLatLng())
                .routes(Collections.emptyList())
                .build();
    }

    /**
     * Create default LatLng when needed
     */
    private LatLng createDefaultLatLng() {
        return LatLng.builder()
                .latitude(0.0)
                .longitude(0.0)
                .build();
    }
}