package com.technonext.map_service.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.common.constant.GoogleConstants;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.WaypointWithOrder;
import com.technonext.map_service.model.dto.response.*;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import com.technonext.map_service.model.enums.TravelMode;
import com.technonext.map_service.model.google.SimpleGeocodingResponse;
import com.technonext.map_service.model.google.SimpleGeocodingResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class GoogleMapConverter {

    private final ObjectMapper objectMapper;
    private final AddressProcessor addressProcessor;

    public Map<String, Object> buildPlaceSearchRequest(PlaceSearchRequest request) {
        int limit = Math.min(Math.max(request.getLimit(), GoogleConstants.MIN_SEARCH_LIMIT), GoogleConstants.MAX_SEARCH_LIMIT);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put(GoogleConstants.PARAM_TEXT_QUERY, request.getQuery());
        requestBody.put(GoogleConstants.PARAM_LANGUAGE_CODE, request.getLanguage());
        requestBody.put(GoogleConstants.PARAM_MAX_RESULT_COUNT, limit);
        requestBody.put(GoogleConstants.PARAM_REGION_CODE, GoogleConstants.REGION_CODE);
        requestBody.put(GoogleConstants.PARAM_LOCATION_BIAS, buildLocationBias(request.getLat(), request.getLon()));

        return requestBody;
    }

    private Map<String, Object> buildLocationBias(Double latitude, Double longitude) {
        Map<String, Object> center = new HashMap<>();
        center.put(GoogleConstants.PARAM_LATITUDE, latitude);
        center.put(GoogleConstants.PARAM_LONGITUDE, longitude);

        Map<String, Object> circle = new HashMap<>();
        circle.put(GoogleConstants.PARAM_CENTER, center);
        circle.put(GoogleConstants.PARAM_RADIUS, GoogleConstants.LARGE_METRO_RADIUS);

        Map<String, Object> locationBias = new HashMap<>();
        locationBias.put(GoogleConstants.PARAM_CIRCLE, circle);

        return locationBias;
    }

    public Map<String, Object> buildDirectionsRequest(DirectionsRequest request) {
        Map<String, Object> requestBody = new HashMap<>();

        requestBody.put(GoogleConstants.PARAM_ORIGIN, buildLocationMap(request.getOrigin()));
        requestBody.put(GoogleConstants.PARAM_DESTINATION, buildLocationMap(request.getDestination()));
        requestBody.put(GoogleConstants.PARAM_TRAVEL_MODE, request.getMode().toString());
        requestBody.put(GoogleConstants.PARAM_LANGUAGE_CODE, GoogleConstants.DEFAULT_LANGUAGE);
        requestBody.put(GoogleConstants.PARAM_UNITS, GoogleConstants.UNITS_METRIC);

        if (request.getWaypoints() != null && !request.getWaypoints().isEmpty()) {
            List<Map<String, Object>> intermediates = request.getWaypoints().stream()
                    .sorted(Comparator.comparing(WaypointWithOrder::getOrder))
                    .map(waypoint -> buildLocationMap(waypoint.getStoppage()))
                    .collect(Collectors.toList());
            requestBody.put(GoogleConstants.PARAM_INTERMEDIATES, intermediates);
        }

        if (request.getMode() != TravelMode.WALK) {
            requestBody.put(GoogleConstants.PARAM_ROUTING_PREFERENCE, GoogleConstants.ROUTING_PREFERENCE_TRAFFIC_AWARE);

            Map<String, Object> routeModifiers = new HashMap<>();
            routeModifiers.put(GoogleConstants.PARAM_AVOID_TOLLS, false);
            routeModifiers.put(GoogleConstants.PARAM_AVOID_HIGHWAYS, false);
            routeModifiers.put(GoogleConstants.PARAM_AVOID_FERRIES, false);
            requestBody.put(GoogleConstants.PARAM_ROUTE_MODIFIERS, routeModifiers);
        }

        return requestBody;
    }

    public LocationMarker fromSimpleGeocodingResponse(SimpleGeocodingResponse response) {
        if (!isSuccessfulGeocodingResponse(response)) {
            return createDefaultLocationMarker();
        }

        try {
            List<String> addressCandidates = response.results.stream()
                    .filter(result -> result.formatted_address != null && !result.formatted_address.isEmpty())
                    .map(result -> result.formatted_address)
                    .collect(Collectors.toList());

            List<String> allTypes = response.results.stream()
                    .filter(result -> result.types != null)
                    .flatMap(result -> result.types.stream())
                    .collect(Collectors.toList());

            String processedAddress = addressProcessor.processAddress(addressCandidates);
            SimpleGeocodingResult primaryResult = response.results.getFirst();

            return LocationMarker.builder()
                    .lat(primaryResult.geometry.location.lat)
                    .lng(primaryResult.geometry.location.lng)
                    .address(processedAddress != null ? processedAddress : GoogleConstants.UNKNOWN_LOCATION)
                    .category(mapTypesToCategories(allTypes))
                    .source(PlaceSource.GEOCODING)
                    .placeId(primaryResult.place_id)
                    .build();

        } catch (Exception e) {
            log.error("Error converting geocoding response", e);
            return createDefaultLocationMarker();
        }
    }

    public List<LocationMarker> parseNewPlacesApiToLocationMarkers(String response, int limit) {
        try {
            JsonNode rootNode = objectMapper.readTree(response);
            JsonNode placesArray = rootNode.get(GoogleConstants.NODE_PLACES);

            if (placesArray == null || !placesArray.isArray()) {
                return Collections.emptyList();
            }

            List<LocationMarker> markers = new ArrayList<>();
            int processedCount = 0;

            for (JsonNode placeNode : placesArray) {
                if (processedCount >= limit) break;

                LocationMarker marker = createLocationMarkerFromPlacesApi(placeNode);
                if (marker != null) {
                    markers.add(marker);
                    processedCount++;
                }
            }

            return markers;

        } catch (Exception e) {
            log.error("Failed to parse Places API response", e);
            throw new ServiceException("Failed to parse places response: " + e.getMessage(), e);
        }
    }

    public RouteResponseDto parseRoutesApiToRouteResponseDto(String response) {
        try {
            JsonNode rootNode = objectMapper.readTree(response);
            JsonNode routesArray = rootNode.get(GoogleConstants.NODE_ROUTES);

            if (routesArray == null || !routesArray.isArray()) {
                return RouteResponseDto.builder().routes(Collections.emptyList()).build();
            }

            List<RouteDto> routes = new ArrayList<>();
            RouteResponseDto.RouteResponseDtoBuilder responseBuilder = RouteResponseDto.builder();

            for (JsonNode routeNode : routesArray) {
                RouteDto route = createRouteFromRoutesApi(routeNode);
                if (route != null) {
                    routes.add(route);
                }
            }

            if (!routesArray.isEmpty()) {
                extractStartEndLocations(routesArray.get(0), responseBuilder);
            }

            return responseBuilder.routes(routes).build();

        } catch (Exception e) {
            log.error("Failed to parse Routes API response", e);
            throw new ServiceException("Failed to parse route response: " + e.getMessage(), e);
        }
    }

    public RouteResponseV2 parseRoutesApiToRouteResponseDtoV2(String response, TravelMode travelMode) {
        try {
            JsonNode rootNode = objectMapper.readTree(response);
            JsonNode routesArray = rootNode.get(GoogleConstants.NODE_ROUTES);

            if (routesArray == null || !routesArray.isArray()) {
                return RouteResponseV2.builder().routes(Collections.emptyList()).build();
            }

            JsonNode route = routesArray.get(0);
            List<RouteDtoV2> routes = processLegs(route);
            JsonNode startLocationNode = route.get(GoogleConstants.NODE_START_LOCATION);
            JsonNode endLocationNode = route.get(GoogleConstants.NODE_END_LOCATION);
            LatLng startLocation, endLocation;
            if (startLocationNode == null || endLocationNode == null) {
                startLocation = routes.getFirst().getStartLocation();
                endLocation = routes.getLast().getEndLocation();
            } else {
                startLocation = getLatLngFromNode(startLocationNode);
                endLocation = getLatLngFromNode(endLocationNode);
            }

            double duration, distance;
            JsonNode durationNode = route.get(GoogleConstants.NODE_DURATION);
            if (durationNode != null) {
                duration = getDuration(durationNode);
            } else {
                duration = routes.stream().mapToDouble(RouteDto::getDuration).sum();
            }

            JsonNode distanceNode = route.get(GoogleConstants.NODE_DISTANCE_METERS);
            if (distanceNode != null) {
                distance = getDistance(distanceNode);
            } else {
                distance = routes.stream().mapToDouble(RouteDto::getDistance).sum();
            }

            return RouteResponseV2.builder()
                    .routes(routes)
                    .startLocation(startLocation)
                    .endLocation(endLocation)
                    .travelMode(travelMode)
                    .duration(duration)
                    .distance(distance)
                    .polyline(getPolyline(route.get(GoogleConstants.NODE_POLYLINE)))
                    .build();
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Routes API response", e);
            throw new ServiceException("Failed to parse route response: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error parsing Routes API response", e);
            throw new ServiceException("Failed to parse route response: " + e.getMessage(), e);
        }
    }

    private List<RouteDtoV2> processLegs(JsonNode route) {
        JsonNode legsArray = route.get(GoogleConstants.NODE_LEGS);
        if (legsArray == null || !legsArray.isArray()) {
            return Collections.emptyList();
        }

        List<RouteDtoV2> routes = new ArrayList<>();

        for (JsonNode legNode : legsArray) {
            List<Segment> segments = new ArrayList<>();
            JsonNode segmentsArray = legNode.get(GoogleConstants.NODE_STEPS);
            if (segmentsArray != null && segmentsArray.isArray()) {
                for (int i = 0; i < segmentsArray.size(); i++) {
                    segments.add(createSegmentFromStep(segmentsArray.get(i), i + 1));
                }
            }
            double duration, distance, idealDuration;
            JsonNode staticDurationNode = legNode.get(GoogleConstants.NODE_STATIC_DURATION);
            if (staticDurationNode != null) {
                idealDuration = getDuration(staticDurationNode);
            } else {
                idealDuration = segments.stream().mapToDouble(Segment::getDuration).sum();
            }

            JsonNode durationNode = legNode.get(GoogleConstants.NODE_DURATION);
            if (durationNode != null) {
                duration = getDuration(durationNode);
            } else {
                duration = idealDuration;
            }


            JsonNode distanceNode = legNode.get(GoogleConstants.NODE_DISTANCE_METERS);
            if (distanceNode != null) {
                distance = getDistance(legNode.get(GoogleConstants.NODE_DISTANCE_METERS));
            } else {
                distance = segments.stream().mapToDouble(Segment::getDistance).sum();
            }

            routes.add(RouteDtoV2.builder()
                    .duration(duration)
                    .idealDuration(idealDuration)
                    .distance(distance)
                    .polyline(getPolyline(legNode.get(GoogleConstants.NODE_POLYLINE)))
                    .startLocation(getLatLngFromNode(legNode.get(GoogleConstants.NODE_START_LOCATION)))
                    .endLocation(getLatLngFromNode(legNode.get(GoogleConstants.NODE_END_LOCATION)))
                    .segments(segments)
                    .build());
        }

        return routes;
    }

    private double getDuration(JsonNode durationNode) {
        if (durationNode == null) {
            return 0;
        }

        if (durationNode.isInt()) {
            return durationNode.asDouble();
        } else if (durationNode.isTextual()) {
            var durationText = durationNode.asText().trim();
            if (durationText.matches("^\\d+(\\.\\d+)?s$")) {
                return Double.parseDouble(durationText.substring(0, durationText.length() - 1));
            } else if (durationText.matches("^\\d+(\\.\\d+)?m$")) {
                return Double.parseDouble(durationText.substring(0, durationText.length() - 1)) * 60;
            } else if (durationText.matches("^\\d+(\\.\\d+)?h$")) {
                return Double.parseDouble(durationText.substring(0, durationText.length() - 1)) * 3600;
            } else if (durationText.matches("^\\d+(\\.\\d+)?$")) {
                return Double.parseDouble(durationText);
            }
        }

        return 0;
    }

    private double getDistance(JsonNode distanceNode) {
        if (distanceNode == null) {
            return 0;
        }

        if (distanceNode.isInt()) {
            return distanceNode.asDouble();
        } else if (distanceNode.isTextual()) {
            var distanceText = distanceNode.asText().trim();
            if (distanceText.matches("^\\d+(\\.\\d+)?m$")) {
                return Double.parseDouble(distanceText.substring(0, distanceText.length() - 1));
            } else if (distanceText.matches("^\\d+(\\.\\d+)?km$")) {
                return Double.parseDouble(distanceText.substring(0, distanceText.length() - 2)) * 1000;
            } else if (distanceText.matches("^\\d+(\\.\\d+)?$")) {
                return Double.parseDouble(distanceText);
            }
        }

        return 0;
    }

    private String getPolyline(JsonNode polylineNode) {
        if (polylineNode == null) {
            return null;
        }

        var encodedPolylineNode = polylineNode.get(GoogleConstants.NODE_ENCODED_POLYLINE);
        if (encodedPolylineNode == null || !encodedPolylineNode.isTextual()) {
            return null;
        }

        return encodedPolylineNode.asText();
    }

    private Map<String, Object> buildLocationMap(LatLng coordinates) {
        Map<String, Object> latLng = new HashMap<>();
        latLng.put(GoogleConstants.PARAM_LATITUDE, coordinates.getLatitude());
        latLng.put(GoogleConstants.PARAM_LONGITUDE, coordinates.getLongitude());

        Map<String, Object> location = new HashMap<>();
        location.put(GoogleConstants.PARAM_LAT_LNG, latLng);

        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put(GoogleConstants.PARAM_LOCATION, location);

        return wrapper;
    }

    private LocationMarker createLocationMarkerFromPlacesApi(JsonNode placeNode) {
        try {
            LocationMarker.LocationMarkerBuilder builder = LocationMarker.builder();

            JsonNode idNode = placeNode.get(GoogleConstants.NODE_ID);
            if (idNode != null && !idNode.isNull()) {
                builder.placeId(idNode.asText());
            }

            JsonNode displayNameNode = placeNode.path(GoogleConstants.NODE_DISPLAY_NAME);
            if (!displayNameNode.isMissingNode()) {
                JsonNode textNode = displayNameNode.get(GoogleConstants.NODE_TEXT);
                if (textNode != null && !textNode.isNull()) {
                    builder.name(textNode.asText());
                }
            }

            JsonNode addressNode = placeNode.get(GoogleConstants.NODE_FORMATTED_ADDRESS);
            if (addressNode != null && !addressNode.isNull()) {
                builder.address(addressNode.asText());
            }

            JsonNode locationNode = placeNode.get(GoogleConstants.NODE_LOCATION);
            if (locationNode != null) {
                JsonNode latNode = locationNode.get(GoogleConstants.NODE_LATITUDE);
                JsonNode lngNode = locationNode.get(GoogleConstants.NODE_LONGITUDE);

                if (latNode != null && lngNode != null && !latNode.isNull() && !lngNode.isNull()) {
                    builder.lat(latNode.asDouble());
                    builder.lng(lngNode.asDouble());
                }
            }

            JsonNode typesArray = placeNode.get(GoogleConstants.NODE_TYPES);
            List<PlaceCategory> categories = extractCategoriesFromTypesArray(typesArray);
            builder.category(categories);

            builder.source(PlaceSource.SEARCH);

            LocationMarker marker = builder.build();
            return validateAndFixLocationMarker(marker, builder);

        } catch (Exception e) {
            log.warn("Error creating LocationMarker from Places API", e);
            return null;
        }
    }

    private RouteDto createRouteFromRoutesApi(JsonNode routeNode) {
        try {
            RouteDto.RouteDtoBuilder builder = RouteDto.builder();

            JsonNode durationNode = routeNode.get(GoogleConstants.NODE_DURATION);
            if (durationNode != null && !durationNode.isNull()) {
                builder.duration(parseDurationToSeconds(durationNode.asText()));
            } else {
                builder.duration(0.0);
            }

            JsonNode distanceNode = routeNode.get(GoogleConstants.NODE_DISTANCE_METERS);
            if (distanceNode != null && !distanceNode.isNull()) {
                builder.distance(distanceNode.asDouble());
            } else {
                builder.distance(0.0);
            }

            JsonNode polylineNode = routeNode.path(GoogleConstants.NODE_POLYLINE).get(GoogleConstants.NODE_ENCODED_POLYLINE);
            if (polylineNode != null && !polylineNode.isNull()) {
                builder.polyline(polylineNode.asText());
            }

            List<Segment> segments = extractSegmentsFromRoute(routeNode);
            builder.segments(segments);

            return builder.build();

        } catch (Exception e) {
            log.warn("Error creating RouteDto from Routes API", e);
            return null;
        }
    }

    private List<Segment> extractSegmentsFromRoute(JsonNode routeNode) {
        List<Segment> segments = new ArrayList<>();
        JsonNode legsArray = routeNode.get(GoogleConstants.NODE_LEGS);

        if (legsArray != null && legsArray.isArray()) {
            int segmentIndex = 0;

            for (JsonNode legNode : legsArray) {
                JsonNode stepsArray = legNode.get(GoogleConstants.NODE_STEPS);
                if (stepsArray != null && stepsArray.isArray()) {
                    for (JsonNode stepNode : stepsArray) {
                        Segment segment = createSegmentFromStep(stepNode, segmentIndex++);
                        if (segment != null) {
                            segments.add(segment);
                        }
                    }
                }
            }
        }

        return segments;
    }

    private Segment createSegmentFromStep(JsonNode stepNode, int waypointOrder) {
        try {
            Segment.SegmentBuilder builder = Segment.builder();
            builder.waypointOrder(waypointOrder);

            builder.duration(getDuration(stepNode.get(GoogleConstants.NODE_STATIC_DURATION)));

            builder.distance(getDistance(stepNode.get(GoogleConstants.NODE_DISTANCE_METERS)));

            JsonNode startLocationNode = stepNode.path(GoogleConstants.NODE_START_LOCATION).get(GoogleConstants.NODE_LAT_LNG);
            if (startLocationNode != null && !startLocationNode.isMissingNode()) {
                LatLng startLocation = createLatLngFromNode(startLocationNode);
                if (startLocation != null) {
                    builder.startLocation(startLocation);
                }
            }

            JsonNode endLocationNode = stepNode.path(GoogleConstants.NODE_END_LOCATION).get(GoogleConstants.NODE_LAT_LNG);
            if (endLocationNode != null && !endLocationNode.isMissingNode()) {
                LatLng endLocation = createLatLngFromNode(endLocationNode);
                if (endLocation != null) {
                    builder.endLocation(endLocation);
                }
            }

            builder.polyline(getPolyline(stepNode.get(GoogleConstants.NODE_POLYLINE)));

            return builder.build();

        } catch (Exception e) {
            log.warn("Error creating Segment from Routes API step", e);
            return null;
        }
    }

    private void extractStartEndLocations(JsonNode routeNode, RouteResponseDto.RouteResponseDtoBuilder responseBuilder) {
        JsonNode legsArray = routeNode.get(GoogleConstants.NODE_LEGS);
        if (legsArray == null || !legsArray.isArray() || legsArray.isEmpty()) {
            return;
        }

        JsonNode firstLeg = legsArray.get(0);
        JsonNode startLocationNode = firstLeg.path(GoogleConstants.NODE_START_LOCATION).get(GoogleConstants.NODE_LAT_LNG);
        if (startLocationNode != null && !startLocationNode.isMissingNode()) {
            LatLng startLocation = createLatLngFromNode(startLocationNode);
            if (startLocation != null) {
                responseBuilder.startLocation(startLocation);
            }
        }

        JsonNode lastLeg = legsArray.get(legsArray.size() - 1);
        JsonNode endLocationNode = lastLeg.path(GoogleConstants.NODE_END_LOCATION).get(GoogleConstants.NODE_LAT_LNG);
        if (endLocationNode != null && !endLocationNode.isMissingNode()) {
            LatLng endLocation = createLatLngFromNode(endLocationNode);
            if (endLocation != null) {
                responseBuilder.endLocation(endLocation);
            }
        }
    }

    private LatLng getLatLngFromNode(JsonNode node) {
        if (node == null) {
            return null;
        }

        return createLatLngFromNode(node.get(GoogleConstants.NODE_LAT_LNG));
    }

    private LatLng createLatLngFromNode(JsonNode locationNode) {
        try {
            JsonNode latNode = locationNode.get(GoogleConstants.NODE_LATITUDE);
            JsonNode lngNode = locationNode.get(GoogleConstants.NODE_LONGITUDE);

            if (latNode != null && lngNode != null && !latNode.isNull() && !lngNode.isNull()) {
                return LatLng.builder()
                        .latitude(latNode.asDouble())
                        .longitude(lngNode.asDouble())
                        .build();
            }
        } catch (Exception e) {
            log.warn("Error creating LatLng from node", e);
        }

        return null;
    }

    private List<PlaceCategory> extractCategoriesFromTypesArray(JsonNode typesArray) {
        if (typesArray == null || !typesArray.isArray()) {
            return List.of(PlaceCategory.POI);
        }

        List<String> types = new ArrayList<>();
        for (JsonNode typeNode : typesArray) {
            types.add(typeNode.asText());
        }

        return mapTypesToCategories(types);
    }

    private List<PlaceCategory> mapTypesToCategories(List<String> types) {
        if (types == null || types.isEmpty()) {
            return List.of(PlaceCategory.POI);
        }

        Set<PlaceCategory> categories = types.stream()
                .map(this::mapGoogleTypeToPlaceCategory)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return categories.isEmpty() ? List.of(PlaceCategory.POI) : new ArrayList<>(categories);
    }

    private PlaceCategory mapGoogleTypeToPlaceCategory(String googleType) {
        if (googleType == null || googleType.trim().isEmpty()) {
            return null;
        }

        String normalized = googleType.toLowerCase().trim();

        // Skip generic types
        for (String genericType : GoogleConstants.GENERIC_PLACE_TYPES) {
            if (genericType.equals(normalized)) {
                return null;
            }
        }

        return switch (normalized) {
            case "airport" -> PlaceCategory.AIRPORT;
            case "bus_station", "train_station", "subway_station", "transit_station" -> PlaceCategory.STATION;
            case "museum", "church", "mosque", "synagogue", "temple", "hindu_temple",
                 "monument", "tourist_attraction", "place_of_worship" -> PlaceCategory.LANDMARK;
            case "neighborhood", "sublocality", "sublocality_level_1", "sublocality_level_2",
                 "locality" -> PlaceCategory.NEIGHBORHOOD;
            case "office", "business", "corporate_office" -> PlaceCategory.WORK;
            case "premise", "street_address", "residential" -> PlaceCategory.HOME;
            default -> PlaceCategory.POI;
        };
    }

    private LocationMarker validateAndFixLocationMarker(LocationMarker marker, LocationMarker.LocationMarkerBuilder builder) {
        boolean needsRebuild = false;

        if (marker.getName() == null || marker.getName().trim().isEmpty()) {
            builder.name(GoogleConstants.UNKNOWN_PLACE);
            needsRebuild = true;
        }

        if (marker.getAddress() == null || marker.getAddress().trim().isEmpty()) {
            builder.address(GoogleConstants.ADDRESS_NOT_AVAILABLE);
            needsRebuild = true;
        }

        return needsRebuild ? builder.build() : marker;
    }

    private Double parseDurationToSeconds(String durationStr) {
        if (durationStr == null || durationStr.trim().isEmpty()) {
            return 0.0;
        }

        try {
            return Double.parseDouble(durationStr.replace(GoogleConstants.DURATION_SUFFIX, ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private LocationMarker createDefaultLocationMarker() {
        return LocationMarker.builder()
                .lat(0.0)
                .lng(0.0)
                .address(GoogleConstants.UNKNOWN_LOCATION)
                .category(List.of(PlaceCategory.POI))
                .source(PlaceSource.FALLBACK_STATIC)
                .build();
    }

    private boolean isSuccessfulGeocodingResponse(SimpleGeocodingResponse response) {
        return response != null &&
                response.results != null &&
                !response.results.isEmpty() &&
                (GoogleConstants.STATUS_OK.equals(response.status) || GoogleConstants.STATUS_ZERO_RESULTS.equals(response.status));
    }
}