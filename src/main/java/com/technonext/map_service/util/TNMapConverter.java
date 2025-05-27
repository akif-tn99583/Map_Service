package com.technonext.map_service.util;

import com.technonext.map_service.model.dto.response.*;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import com.technonext.network.data.model.distanceMatrixDetails.*;
import com.technonext.network.data.model.geocode.GeocodeData;
import com.technonext.network.data.model.geocode.GeocodeResponse;
import com.technonext.network.data.model.reversGeocode.Address;
import com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Converter to transform TN Map service responses to LocationMarker DTOs
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TNMapConverter {

    private final AddressProcessor addressProcessor;

    /**
     * Convert TN Map reverse geocode response to LocationMarker
     */
    public LocationMarker fromReverseGeocode(ReverseGeocodeResponse response) {
        try {
            if (response == null || !response.getStatus() || response.getData() == null) {
                return createDefaultMarker();
            }

            // Extract coordinates from response (stored as strings)
            double lat = Double.parseDouble(response.getData().getLat());
            double lng = Double.parseDouble(response.getData().getLon());

            // Collect all address components for processing
            List<String> addressParts = new ArrayList<>();

            // Add primary identifiers
            if (response.getData().getDisplayName() != null) {
                addressParts.add(response.getData().getDisplayName());
            }

            if (response.getData().getName() != null) {
                addressParts.add(response.getData().getName());
            }

            // Add address components if available
            if (response.getData().getAddress() != null) {
                Address addr = response.getData().getAddress();

                // Add all address fields if they exist
                addIfNotNull(addressParts, addr.getRoad());
                addIfNotNull(addressParts, addr.getSuburb());
                addIfNotNull(addressParts, addr.getBorough());
                addIfNotNull(addressParts, addr.getCity());
                addIfNotNull(addressParts, addr.getStateDistrict());
                addIfNotNull(addressParts, addr.getState());
                addIfNotNull(addressParts, addr.getMunicipality());
                addIfNotNull(addressParts, addr.getPostcode());

                // Build country with code if available
                if (addr.getCountry() != null) {
                    String countryText = addr.getCountry();
                    if (addr.getCountryCode() != null) {
                        countryText += " (" + addr.getCountryCode() + ")";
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
            PlaceCategory category = determinePlaceCategory(response.getData());

            return LocationMarker.builder()
                    .lat(lat)
                    .lng(lng)
                    .address(formattedAddress)
                    .category(List.of(category))
                    .source(PlaceSource.MAP_PIN)
                    .build();
        } catch (Exception e) {
            log.error("Error converting TN reverse geocode response: {}", e.getMessage());
            return createDefaultMarker();
        }
    }

    /**
     * Helper method to add non-null, non-empty strings to a list
     */
    private void addIfNotNull(List<String> list, String value) {
        if (value != null && !value.isEmpty()) {
            list.add(value);
        }
    }

    /**
     * Convert TN Map geocode response to a list of LocationMarker objects
     */
    public List<LocationMarker> fromGeocode(GeocodeResponse response) {
        try {
            if (response == null || !response.isStatus() ||
                    response.getData() == null || response.getData().isEmpty()) {
                return Collections.emptyList();
            }

            List<LocationMarker> markers = new ArrayList<>();

            // Process each result
            for (GeocodeData result : response.getData()) {
                try {
                    // Extract coordinates
                    double lat = Double.parseDouble(result.getLat());
                    double lng = Double.parseDouble(result.getLon());

                    // Use display_name as primary address, fallback to name if not available
                    String formattedAddress;
                    if (result.getDisplay_name() != null && !result.getDisplay_name().isEmpty()) {
                        formattedAddress = result.getDisplay_name();
                    } else if (result.getName() != null && !result.getName().isEmpty()) {
                        formattedAddress = result.getName();
                    } else {
                        formattedAddress = "Location at " + lat + ", " + lng;
                    }

                    // Determine category using enum
                    PlaceCategory category = determinePlaceCategory(result);

                    // Create marker and add to list
                    LocationMarker marker = LocationMarker.builder()
                            .lat(lat)
                            .lng(lng)
                            .address(formattedAddress)
                            .category(List.of(category))
                            .source(PlaceSource.GEOCODING)
                            .build();

                    markers.add(marker);
                } catch (NumberFormatException e) {
                    log.warn("Invalid coordinates in geocode result - lat: {}, lon: {}",
                            result.getLat(), result.getLon());
                } catch (Exception e) {
                    log.warn("Skipping invalid result in geocode response: {}", e.getMessage());
                }
            }

            return markers;
        } catch (Exception e) {
            log.error("Error converting TN geocode response to list: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Determine PlaceCategory from reverse geocode response data
     */
    private PlaceCategory determinePlaceCategory(com.technonext.network.data.model.reversGeocode.Data data) {
        // Check category field first
        if (data.getCategory() != null && !data.getCategory().isEmpty()) {
            return mapStringToPlaceCategory(data.getCategory());
        }

        // Check type field
        if (data.getType() != null && !data.getType().isEmpty()) {
            return mapStringToPlaceCategory(data.getType());
        }

        // Check addresstype field
        if (data.getAddresstype() != null && !data.getAddresstype().isEmpty()) {
            return mapStringToPlaceCategory(data.getAddresstype());
        }

        // Default to POI
        return PlaceCategory.POI;
    }

    /**
     * Determine PlaceCategory from geocode data
     */
    private PlaceCategory determinePlaceCategory(GeocodeData data) {
        // Check category field first
        if (data.getCategory() != null && !data.getCategory().isEmpty()) {
            return mapStringToPlaceCategory(data.getCategory());
        }

        // Check type field
        if (data.getType() != null && !data.getType().isEmpty()) {
            return mapStringToPlaceCategory(data.getType());
        }

        // Check addressType field
        if (data.getAddressType() != null && !data.getAddressType().isEmpty()) {
            return mapStringToPlaceCategory(data.getAddressType());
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
            case "home", "residential" -> PlaceCategory.HOME;
            case "work", "office", "business" -> PlaceCategory.WORK;
            case "airport", "aerodrome" -> PlaceCategory.AIRPORT;
            case "station", "bus_station", "train_station", "railway_station" -> PlaceCategory.STATION;
            case "landmark", "monument", "building" -> PlaceCategory.LANDMARK;
            case "neighborhood", "neighbourhood", "suburb", "locality" -> PlaceCategory.NEIGHBORHOOD;
            case "poi", "amenity", "tourism", "leisure" -> PlaceCategory.POI;
            default ->
                // For any unrecognized category, default to POI
                    PlaceCategory.POI;
        };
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
     * Convert TN Map distance matrix details response to RouteResponseDto
     */
    public RouteResponseDto fromDistanceMatrixDetails(DistanceMatrixDetailsResponse response, LatLng startLocation, LatLng endLocation) {
        try {
            if (response == null || !response.getStatus() ||
                    response.getData() == null || response.getData().getRouteResponse() == null) {
                log.warn("Empty or invalid distance matrix details response from TNMap");
                return createEmptyRouteResponse(startLocation, endLocation);
            }

            RouteResponse routeResponse = response.getData().getRouteResponse();

            // Check if routes are available
            if (routeResponse.getRoutes() == null || routeResponse.getRoutes().isEmpty()) {
                log.warn("No routes found in TNMap response");
                return createEmptyRouteResponse(startLocation, endLocation);
            }

            // Convert ALL routes from TNMap response
            List<RouteDto> routes = new ArrayList<>();

            for (Route tnRoute : routeResponse.getRoutes()) {
                try {
                    RouteDto convertedRoute = convertTNRouteToRouteDto(tnRoute);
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
            log.error("Error converting TN distance matrix details response: {}", e.getMessage());
            return createEmptyRouteResponse(startLocation, endLocation);
        }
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
                .name("")
                .build();
    }

    /**
     * Convert TNMap Route to our RouteDto with proper polyline handling
     */
    private RouteDto convertTNRouteToRouteDto(Route tnRoute) {
        if (tnRoute == null) {
            return null;
        }

        // Use route geometry if available, otherwise build from steps
        String routePolyline = tnRoute.getGeometry();
        if (routePolyline == null || routePolyline.isEmpty()) {
            routePolyline = buildRoutePolyline(tnRoute.getLegs());
        }

        RouteDto routeDto = RouteDto.builder()
                .distance(tnRoute.getDistance())
                .duration(tnRoute.getDuration())
                .polyline(routePolyline)
                .build();

        // Convert legs to segments
        List<Segment> segments = new ArrayList<>();

        if (tnRoute.getLegs() != null) {
            for (Leg leg : tnRoute.getLegs()) {
                segments.addAll(convertLegToSegments(leg));
            }
        }

        routeDto.setSegments(segments);
        return routeDto;
    }

    /**
     * Convert TNMap Leg to segments with proper coordinate extraction
     */
    private List<Segment> convertLegToSegments(Leg leg) {
        List<Segment> segments = new ArrayList<>();

        if (leg == null || leg.getSteps() == null) {
            return segments;
        }

        List<Step> steps = leg.getSteps();
        for (int i = 0; i < steps.size(); i++) {
            try {
                Segment segment = convertStepToSegment(steps.get(i), i, steps);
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
     * Convert TNMap Step to Segment with start/end location extraction
     */
    private Segment convertStepToSegment(Step step, int stepIndex, List<Step> allSteps) {
        if (step == null) {
            return null;
        }

        Segment segment = new Segment();

        // Set basic properties
        segment.setDistance(step.getDistance());
        segment.setDuration(step.getDuration());
        segment.setPolyline(step.getGeometry());

        // Extract start and end locations
        segment.setStartLocation(extractSegmentStart(step, stepIndex));
        segment.setEndLocation(extractSegmentEnd(step, stepIndex, allSteps));

        return segment;
    }

    /**
     * Extract start location for a segment from TNMap Step
     */
    private LatLng extractSegmentStart(Step step, int stepIndex) {

        // Priority 1: Use maneuver location (most accurate for instruction point)
        if (step.getManeuver() != null && step.getManeuver().getLocation() != null) {
            return createLatLng(step.getManeuver().getLocation());
        }

        // Priority 2: Use first intersection location - look for entry point (in: null)
        if (step.getIntersections() != null && !step.getIntersections().isEmpty()) {
            // Look for intersection with in=null (entry point) first
            for (Intersection intersection : step.getIntersections()) {
                if (intersection.getIn() == null && intersection.getLocation() != null) {
                    return createLatLng(intersection.getLocation());
                }
            }
            // Fallback to first intersection if no entry point found
            if (step.getIntersections().getFirst().getLocation() != null) {
                return createLatLng(step.getIntersections().getFirst().getLocation());
            }
        }

        // If all else fails, return null - avoid polyline decoding for performance
        log.debug("Could not extract start location for step at index {}", stepIndex);
        return null;
    }

    /**
     * Extract end location for a segment from TNMap Step
     */
    private LatLng extractSegmentEnd(Step step, int stepIndex, List<Step> allSteps) {

        // Priority 1: Use next step's maneuver location (most accurate)
        if (stepIndex + 1 < allSteps.size()) {
            Step nextStep = allSteps.get(stepIndex + 1);
            if (nextStep.getManeuver() != null && nextStep.getManeuver().getLocation() != null) {
                return createLatLng(nextStep.getManeuver().getLocation());
            }
        }

        // Priority 2: Use last intersection location in current step
        if (step.getIntersections() != null && !step.getIntersections().isEmpty()) {
            List<Intersection> intersections = step.getIntersections();
            Intersection lastIntersection = intersections.getLast();
            if (lastIntersection.getLocation() != null) {
                return createLatLng(lastIntersection.getLocation());
            }
        }

        // If all else fails, return null - avoid polyline decoding for performance
        log.debug("Could not extract end location for step at index {}", stepIndex);
        return null;
    }

    /**
     * Helper method to create LatLng from TNMap coordinate array
     * TNMap uses [longitude, latitude] format
     */
    private LatLng createLatLng(List<Double> coordinates) {
        if (coordinates == null || coordinates.size() < 2) {
            return null;
        }

        // TNMap coordinate format: [longitude, latitude]
        return LatLng.builder()
                .longitude(coordinates.getFirst())  // longitude is first
                .latitude(coordinates.getLast())   // latitude is second
                .name("")  // Default empty name
                .build();
    }

    /**
     * Build complete route polyline from all step polylines
     * Since TNMap may return empty route geometry, combine all step geometries
     */
    private String buildRoutePolyline(List<Leg> legs) {
        if (legs == null || legs.isEmpty()) {
            return "";
        }

        List<String> allPolylines = new ArrayList<>();

        // Collect all step polylines from all legs
        for (Leg leg : legs) {
            if (leg.getSteps() != null) {
                for (Step step : leg.getSteps()) {
                    if (step.getGeometry() != null && !step.getGeometry().isEmpty()) {
                        allPolylines.add(step.getGeometry());
                    }
                }
            }
        }

        // If we have polylines to combine, use the first one as base
        // In production, you might want to properly combine them by decoding/encoding
        // but for now, return the first step's geometry as a fallback
        return allPolylines.isEmpty() ? "" : allPolylines.getFirst();
    }
}