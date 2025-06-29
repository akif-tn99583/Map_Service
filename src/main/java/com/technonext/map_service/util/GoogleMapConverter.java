package com.technonext.map_service.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteDto;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.model.dto.response.Segment;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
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
                    .category(extractCategoriesFromTypes(allTypes))
                    .source(PlaceSource.GEOCODING)
                    .build();

        } catch (Exception e) {
            log.error("Error converting geocoding response: {}", e.getMessage());
            return createDefaultMarker();
        }
    }

    /**
     * Extract categories from list of type strings and map to PlaceCategory enums
     */
    private List<PlaceCategory> extractCategoriesFromTypes(List<String> types) {
        if (types == null || types.isEmpty()) {
            return List.of(PlaceCategory.POI);
        }

        Set<PlaceCategory> categories = new HashSet<>();

        for (String type : types) {
            PlaceCategory category = mapGoogleTypeToPlaceCategory(type);
            if (category != null) {
                categories.add(category);
            }
        }

        // If no valid categories found, default to POI
        return categories.isEmpty() ? List.of(PlaceCategory.POI) : new ArrayList<>(categories);
    }

    /**
     * Map Google Maps type strings to PlaceCategory enum
     */
    private PlaceCategory mapGoogleTypeToPlaceCategory(String googleType) {
        if (googleType == null || googleType.isEmpty()) {
            return null;
        }

        String normalized = googleType.toLowerCase().trim();

        // Skip generic/non-specific types
        if (normalized.equals("political") ||
                normalized.equals("establishment") ||
                normalized.equals("point_of_interest") ||
                normalized.equals("geocode")) {
            return null;
        }

        // Map Google types to our categories
        return switch (normalized) {
            // Airport related
            case "airport" -> PlaceCategory.AIRPORT;

            // Transportation stations
            case "bus_station", "train_station", "subway_station", "transit_station" -> PlaceCategory.STATION;

            // Landmarks and notable places
            case "museum", "church", "mosque", "synagogue", "temple", "hindu_temple", "monument", "tourist_attraction",
                 "place_of_worship" -> PlaceCategory.LANDMARK;

            // Neighborhoods and localities
            case "neighborhood", "sublocality", "sublocality_level_1", "sublocality_level_2", "locality" ->
                    PlaceCategory.NEIGHBORHOOD;

            // Business/work related
            case "office", "business", "corporate_office" -> PlaceCategory.WORK;

            // Residential
            case "premise", "street_address", "residential" -> PlaceCategory.HOME;

            // Default to POI for other amenities and services
            default -> PlaceCategory.POI;
        };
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
     * Parse Places API response to LocationMarkers (for geocoding)
     */
    public List<LocationMarker> parseToLocationMarkers(String jsonString, int limit) {
        try {
            JsonNode root = objectMapper.readTree(jsonString);

            if (isFailedResponse(root)) {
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
     * Parse Directions API response to RouteResponseDto with start/end coordinates
     */
    public RouteResponseDto parseToRouteResponseDto(String jsonString) {
        try {
            JsonNode root = objectMapper.readTree(jsonString);

            if (isFailedResponse(root)) {
                return createEmptyRouteResponse();
            }

            JsonNode routes = root.get("routes");
            if (routes == null || !routes.isArray() || routes.isEmpty()) {
                return createEmptyRouteResponse();
            }

            // EXISTING CODE - keep as is
            LatLng startLocation = null;
            LatLng endLocation = null;

            JsonNode firstRoute = routes.get(0);

            // NEW - Extract waypoint locations (end of each leg except last)
            List<LatLng> waypointLocations = new ArrayList<>();
            if (firstRoute.has("legs") && firstRoute.get("legs").isArray()) {
                JsonNode legs = firstRoute.get("legs");
                if (!legs.isEmpty()) {
                    // EXISTING - Start location from first leg
                    JsonNode firstLeg = legs.get(0);
                    if (firstLeg.has("start_location")) {
                        String startAddress = firstLeg.has("start_address") ?
                                firstLeg.get("start_address").asText() : "";
                        startLocation = createLatLngFromJson(firstLeg.get("start_location"), startAddress);
                    }

                    // EXISTING - End location from last leg
                    JsonNode lastLeg = legs.get(legs.size() - 1);
                    if (lastLeg.has("end_location")) {
                        String endAddress = lastLeg.has("end_address") ?
                                lastLeg.get("end_address").asText() : "";
                        endLocation = createLatLngFromJson(lastLeg.get("end_location"), endAddress);
                    }


                    for (int i = 0; i < legs.size() - 1; i++) {
                        JsonNode leg = legs.get(i);
                        if (leg.has("end_location")) {
                            String waypointAddress = leg.has("end_address") ?
                                    leg.get("end_address").asText() : "";
                            LatLng waypoint = createLatLngFromJson(leg.get("end_location"), waypointAddress);
                            if (waypoint != null) {
                                waypointLocations.add(waypoint);
                            }
                        }
                    }
                }
            }

            // NEW - Extract waypoint order
            List<Integer> waypointOrder = extractWaypointOrder(firstRoute);

            // EXISTING CODE - Route parsing stays the same
            List<RouteDto> routeDtos = new ArrayList<>();
            for (JsonNode route : routes) {
                try {
                    RouteDto routeDto = createRouteDtoFromJson(route); // UNCHANGED
                    if (routeDto != null) {
                        routeDtos.add(routeDto);
                    }
                } catch (Exception e) {
                    log.warn("Skipping invalid route: {}", e.getMessage());
                }
            }

            return RouteResponseDto.builder()
                    .startLocation(startLocation != null ? startLocation : createDefaultLatLng())
                    .endLocation(endLocation != null ? endLocation : createDefaultLatLng())
                    .routes(routeDtos)
                    .waypoints(waypointLocations)      // NEW
                    .waypointOrder(waypointOrder)      // NEW
                    .build();

        } catch (Exception e) {
            log.error("Error parsing directions response: {}", e.getMessage());
            return createEmptyRouteResponse();
        }
    }

    // NEW HELPER METHOD
    private List<Integer> extractWaypointOrder(JsonNode route) {
        List<Integer> order = new ArrayList<>();
        if (route.has("waypoint_order") && route.get("waypoint_order").isArray()) {
            for (JsonNode orderNode : route.get("waypoint_order")) {
                order.add(orderNode.asInt());
            }
        }
        return order;
    }

    // Helper methods for JSON parsing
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
            }
            String name = "Unknown location";
            if (result.has("name")) {
                name = result.get("name").asText();
            }
            String placeId = "Unknown location";
            if (result.has("place_id")) {
                placeId = result.get("place_id").asText();
            }

            List<PlaceCategory> categories = extractCategoriesFromJson(result);

            return LocationMarker.builder()
                    .lat(lat)
                    .lng(lng)
                    .placeId(placeId)
                    .name(name)
                    .address(address)
                    .category(categories)
                    .source(PlaceSource.SEARCH)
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

    /**
     * Create segment from Google Directions API step with start/end locations
     */
    private Segment createSegmentFromJson(JsonNode step) {
        try {
            double distance = 0;
            double duration = 0;
            String polyline = null;
            LatLng startLocation = null;
            LatLng endLocation = null;

            // Extract distance
            if (step.has("distance")) {
                distance = step.get("distance").get("value").asDouble();
            }

            // Extract duration
            if (step.has("duration")) {
                duration = step.get("duration").get("value").asDouble();
            }

            // Extract polyline
            if (step.has("polyline") && step.get("polyline").has("points")) {
                polyline = step.get("polyline").get("points").asText();
            }

            // Extract start location
            if (step.has("start_location")) {
                startLocation = createLatLngFromJson(step.get("start_location"), "");
            }

            // Extract end location
            if (step.has("end_location")) {
                endLocation = createLatLngFromJson(step.get("end_location"), "");
            }

            return Segment.builder()
                    .distance(distance)
                    .duration(duration)
                    .polyline(polyline)
                    .startLocation(startLocation)
                    .endLocation(endLocation)
                    .build();

        } catch (Exception e) {
            log.warn("Error creating Segment from JSON: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Helper method to create LatLng from JSON location node
     */
    private LatLng createLatLngFromJson(JsonNode locationNode, String name) {
        if (locationNode == null || !locationNode.has("lat") || !locationNode.has("lng")) {
            return null;
        }

        return LatLng.builder()
                .latitude(locationNode.get("lat").asDouble())
                .longitude(locationNode.get("lng").asDouble())
                .build();
    }

    /**
     * Create empty route response when conversion fails
     */
    private RouteResponseDto createEmptyRouteResponse() {
        return RouteResponseDto.builder()
                .startLocation(createDefaultLatLng())
                .endLocation(createDefaultLatLng())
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

    private List<PlaceCategory> extractCategoriesFromJson(JsonNode result) {
        Set<PlaceCategory> categories = new HashSet<>();

        if (result.has("types") && result.get("types").isArray()) {
            for (JsonNode type : result.get("types")) {
                PlaceCategory category = mapGoogleTypeToPlaceCategory(type.asText());
                if (category != null) {
                    categories.add(category);
                }
            }
        }

        return categories.isEmpty() ? List.of(PlaceCategory.POI) : new ArrayList<>(categories);
    }

    private boolean isFailedResponse(JsonNode response) {
        if (response == null || !response.has("status")) {
            return true;  // Failed - no response or status
        }
        String status = response.get("status").asText();
        return !("OK".equals(status) || "ZERO_RESULTS".equals(status));
    }

    private LocationMarker createDefaultMarker() {
        return LocationMarker.builder()
                .lat(0.0)
                .lng(0.0)
                .address("Unknown location")
                .category(List.of(PlaceCategory.POI))
                .source(PlaceSource.FALLBACK_STATIC)
                .build();
    }
}