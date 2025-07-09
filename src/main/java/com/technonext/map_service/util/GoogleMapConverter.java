package com.technonext.map_service.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.exception.ServiceException;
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
     * Parse Places API (New) Text Search response to LocationMarkers
     */
    public List<LocationMarker> parseNewPlacesApiToLocationMarkers(String placesApiResponse, int limit) {
        try {
            log.debug("Parsing Places API (New) response: {}", placesApiResponse);

            JsonNode rootNode = objectMapper.readTree(placesApiResponse);
            List<LocationMarker> locationMarkers = new ArrayList<>();

            JsonNode placesArray = rootNode.get("places");
            if (placesArray != null && placesArray.isArray()) {
                int count = 0;
                for (JsonNode placeNode : placesArray) {
                    if (count >= limit) break;

                    LocationMarker marker = createLocationMarkerFromNewPlacesApi(placeNode);
                    if (marker != null) {
                        locationMarkers.add(marker);
                        count++;
                    }
                }
            }

            log.debug("Successfully parsed Places API (New) response: {} location markers", locationMarkers.size());
            return locationMarkers;

        } catch (Exception e) {
            log.error("Failed to parse Places API (New) response", e);
            throw new ServiceException("Failed to parse places response: " + e.getMessage(), e);
        }
    }

    /**
     * Create LocationMarker from new Places API place node
     */
    private LocationMarker createLocationMarkerFromNewPlacesApi(JsonNode placeNode) {
        try {
            LocationMarker.LocationMarkerBuilder markerBuilder = LocationMarker.builder();

            // Extract place ID
            JsonNode idNode = placeNode.get("id");
            if (idNode != null) {
                markerBuilder.placeId(idNode.asText());
            }

            // Extract display name
            JsonNode displayNameNode = placeNode.path("displayName");
            if (displayNameNode != null && !displayNameNode.isMissingNode()) {
                JsonNode textNode = displayNameNode.get("text");
                if (textNode != null) {
                    markerBuilder.name(textNode.asText());
                }
            }

            // Extract formatted address
            JsonNode addressNode = placeNode.get("formattedAddress");
            if (addressNode != null) {
                markerBuilder.address(addressNode.asText());
            }

            // Extract location coordinates
            JsonNode locationNode = placeNode.get("location");
            if (locationNode != null) {
                JsonNode latNode = locationNode.get("latitude");
                JsonNode lngNode = locationNode.get("longitude");
                if (latNode != null && lngNode != null) {
                    markerBuilder.lat(latNode.asDouble());
                    markerBuilder.lng(lngNode.asDouble());
                }
            }

            // Extract and map place types to categories
            JsonNode typesArray = placeNode.get("types");
            List<PlaceCategory> categories = extractCategoriesFromNewPlacesApiTypes(typesArray);
            markerBuilder.category(categories);

            // Set source and defaults
            markerBuilder.source(PlaceSource.SEARCH);

            LocationMarker marker = markerBuilder.build();
            if (marker.getName() == null) {
                markerBuilder.name("Unknown Place");
            }
            if (marker.getAddress() == null) {
                markerBuilder.address("Address not available");
            }

            return markerBuilder.build();

        } catch (Exception e) {
            log.warn("Error creating LocationMarker from new Places API: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract categories from new Places API types array
     */
    private List<PlaceCategory> extractCategoriesFromNewPlacesApiTypes(JsonNode typesArray) {
        List<PlaceCategory> categories = new ArrayList<>();

        if (typesArray != null && typesArray.isArray()) {
            for (JsonNode typeNode : typesArray) {
                String googleType = typeNode.asText();
                PlaceCategory category = mapGoogleTypeToPlaceCategory(googleType);
                if (category != null && !categories.contains(category)) {
                    categories.add(category);
                }
            }
        }

        // Default to POI if no categories found
        return categories.isEmpty() ? List.of(PlaceCategory.POI) : categories;
    }

    /**
     * Parse Routes API response to RouteResponseDto
     */
    public RouteResponseDto parseRoutesApiToRouteResponseDto(String routesApiResponse) {
        try {
            log.debug("Parsing Routes API response: {}", routesApiResponse);

            JsonNode rootNode = objectMapper.readTree(routesApiResponse);
            RouteResponseDto.RouteResponseDtoBuilder responseBuilder = RouteResponseDto.builder();
            List<RouteDto> routes = new ArrayList<>();

            JsonNode routesArray = rootNode.get("routes");
            if (routesArray != null && routesArray.isArray()) {
                for (JsonNode routeNode : routesArray) {
                    RouteDto route = createRouteDtoFromRoutesApi(routeNode);
                    if (route != null) {
                        routes.add(route);
                    }
                }

                // Extract start and end locations from first route
                if (!routesArray.isEmpty()) {
                    extractStartEndLocationsFromRoutesApi(routesArray.get(0), responseBuilder);
                }
            }

            responseBuilder.routes(routes);
            responseBuilder.waypoints(new ArrayList<>()); // Routes API doesn't return waypoints same way
            responseBuilder.waypointOrder(new ArrayList<>());

            RouteResponseDto response = responseBuilder.build();
            log.debug("Successfully parsed Routes API response: {} routes with {} total segments",
                    routes.size(),
                    routes.stream().mapToInt(r -> r.getSegments() != null ? r.getSegments().size() : 0).sum());

            return response;

        } catch (Exception e) {
            log.error("Failed to parse Routes API response", e);
            throw new ServiceException("Failed to parse route response: " + e.getMessage(), e);
        }
    }

    /**
     * Create RouteDto from Routes API route node
     */
    private RouteDto createRouteDtoFromRoutesApi(JsonNode routeNode) {
        try {
            RouteDto.RouteDtoBuilder routeBuilder = RouteDto.builder();

            // Extract duration and distance
            JsonNode durationNode = routeNode.get("duration");
            if (durationNode != null) {
                routeBuilder.duration(parseDurationToSeconds(durationNode.asText()));
            }

            JsonNode distanceNode = routeNode.get("distanceMeters");
            if (distanceNode != null) {
                routeBuilder.distance(distanceNode.asDouble());
            }

            // Extract polyline
            JsonNode polylineNode = routeNode.path("polyline").get("encodedPolyline");
            if (polylineNode != null) {
                routeBuilder.polyline(polylineNode.asText());
            }

            // Extract segments from legs -> steps
            List<Segment> segments = extractSegmentsFromRoutesApi(routeNode);
            routeBuilder.segments(segments);

            return routeBuilder.build();

        } catch (Exception e) {
            log.warn("Error creating RouteDto from Routes API: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract segments from Routes API legs and steps
     */
    private List<Segment> extractSegmentsFromRoutesApi(JsonNode routeNode) {
        List<Segment> segments = new ArrayList<>();

        JsonNode legsArray = routeNode.get("legs");
        if (legsArray != null && legsArray.isArray()) {
            for (JsonNode legNode : legsArray) {
                JsonNode stepsArray = legNode.get("steps");
                if (stepsArray != null && stepsArray.isArray()) {
                    for (JsonNode stepNode : stepsArray) {
                        Segment segment = createSegmentFromRoutesApiStep(stepNode);
                        if (segment != null) {
                            segments.add(segment);
                        }
                    }
                }
            }
        }

        return segments;
    }

    /**
     * Create Segment from Routes API step
     */
    private Segment createSegmentFromRoutesApiStep(JsonNode stepNode) {
        try {
            Segment.SegmentBuilder segmentBuilder = Segment.builder();

            // Duration and distance
            JsonNode stepDurationNode = stepNode.get("staticDuration");
            if (stepDurationNode != null) {
                segmentBuilder.duration(parseDurationToSeconds(stepDurationNode.asText()));
            }

            JsonNode stepDistanceNode = stepNode.get("distanceMeters");
            if (stepDistanceNode != null) {
                segmentBuilder.distance(stepDistanceNode.asDouble());
            }

            // Start and end locations
            JsonNode stepStartLocationNode = stepNode.path("startLocation").get("latLng");
            if (stepStartLocationNode != null) {
                LatLng startLocation = createLatLngFromRoutesApi(stepStartLocationNode);
                segmentBuilder.startLocation(startLocation);
            }

            JsonNode stepEndLocationNode = stepNode.path("endLocation").get("latLng");
            if (stepEndLocationNode != null) {
                LatLng endLocation = createLatLngFromRoutesApi(stepEndLocationNode);
                segmentBuilder.endLocation(endLocation);
            }

            // Polyline
            JsonNode stepPolylineNode = stepNode.path("polyline").get("encodedPolyline");
            if (stepPolylineNode != null) {
                segmentBuilder.polyline(stepPolylineNode.asText());
            }

            return segmentBuilder.build();

        } catch (Exception e) {
            log.warn("Error creating Segment from Routes API step: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract start and end locations from Routes API route
     */
    private void extractStartEndLocationsFromRoutesApi(JsonNode routeNode, RouteResponseDto.RouteResponseDtoBuilder responseBuilder) {
        JsonNode legsArray = routeNode.get("legs");
        if (legsArray != null && legsArray.isArray() && !legsArray.isEmpty()) {
            // Start location from first leg
            JsonNode firstLeg = legsArray.get(0);
            JsonNode startLocationNode = firstLeg.path("startLocation").get("latLng");
            if (startLocationNode != null) {
                LatLng startLocation = createLatLngFromRoutesApi(startLocationNode);
                responseBuilder.startLocation(startLocation);
            }

            // End location from last leg
            JsonNode lastLeg = legsArray.get(legsArray.size() - 1);
            JsonNode endLocationNode = lastLeg.path("endLocation").get("latLng");
            if (endLocationNode != null) {
                LatLng endLocation = createLatLngFromRoutesApi(endLocationNode);
                responseBuilder.endLocation(endLocation);
            }
        }
    }

    /**
     * Create LatLng from Routes API location node
     */
    private LatLng createLatLngFromRoutesApi(JsonNode locationNode) {
        return LatLng.builder()
                .latitude(locationNode.get("latitude").asDouble())
                .longitude(locationNode.get("longitude").asDouble())
                .build();
    }

    // ===== LEGACY PLACES API (DEPRECATED - FOR BACKWARD COMPATIBILITY) =====

    /**
     * Parse legacy Places API response to LocationMarkers (kept for backward compatibility)
     * @deprecated Use parseNewPlacesApiToLocationMarkers instead
     */
    @Deprecated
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
                    LocationMarker marker = createLocationMarkerFromLegacyPlacesApi(result);
                    if (marker != null) {
                        markers.add(marker);
                        count++;
                    }
                } catch (Exception e) {
                    log.warn("Skipping invalid result in legacy places search: {}", e.getMessage());
                }
            }

            return markers;

        } catch (Exception e) {
            log.error("Error parsing legacy places search response: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Create LocationMarker from legacy Places API result
     */
    private LocationMarker createLocationMarkerFromLegacyPlacesApi(JsonNode result) {
        try {
            JsonNode geometry = result.get("geometry");
            if (geometry == null) return null;

            JsonNode location = geometry.get("location");
            if (location == null) return null;

            double lat = location.get("lat").asDouble();
            double lng = location.get("lng").asDouble();

            String address = result.has("formatted_address") ?
                    result.get("formatted_address").asText() : "Unknown location";
            String name = result.has("name") ?
                    result.get("name").asText() : "Unknown location";
            String placeId = result.has("place_id") ?
                    result.get("place_id").asText() : null;

            List<PlaceCategory> categories = extractCategoriesFromLegacyPlacesApiTypes(result);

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
            log.warn("Error creating LocationMarker from legacy Places API: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract categories from legacy Places API types
     */
    private List<PlaceCategory> extractCategoriesFromLegacyPlacesApiTypes(JsonNode result) {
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

    // ===== SHARED HELPER METHODS =====

    /**
     * Helper method to parse duration from Routes API format (e.g., "165s" to seconds as Double)
     */
    private Double parseDurationToSeconds(String durationStr) {
        try {
            return Double.parseDouble(durationStr.replace("s", ""));
        } catch (NumberFormatException e) {
            log.warn("Could not parse duration: {}", durationStr);
            return 0.0;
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

        return switch (normalized) {
            case "airport" -> PlaceCategory.AIRPORT;
            case "bus_station", "train_station", "subway_station", "transit_station" -> PlaceCategory.STATION;
            case "museum", "church", "mosque", "synagogue", "temple", "hindu_temple", "monument",
                 "tourist_attraction", "place_of_worship" -> PlaceCategory.LANDMARK;
            case "neighborhood", "sublocality", "sublocality_level_1", "sublocality_level_2",
                 "locality" -> PlaceCategory.NEIGHBORHOOD;
            case "office", "business", "corporate_office" -> PlaceCategory.WORK;
            case "premise", "street_address", "residential" -> PlaceCategory.HOME;
            default -> PlaceCategory.POI;
        };
    }

    /**
     * Check if geocoding response indicates success
     */
    private boolean isSuccessfulResponse(SimpleGeocodingResponse response) {
        if (response == null || response.status == null) {
            return false;
        }
        return "OK".equals(response.status) || "ZERO_RESULTS".equals(response.status);
    }

    /**
     * Check if response indicates failure
     */
    private boolean isFailedResponse(JsonNode response) {
        if (response == null || !response.has("status")) {
            return true;
        }
        String status = response.get("status").asText();
        return !("OK".equals(status) || "ZERO_RESULTS".equals(status));
    }

    /**
     * Create default LocationMarker for fallback cases
     */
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