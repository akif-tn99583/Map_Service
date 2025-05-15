package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.response.PlaceSearchResponse;
import com.technonext.map_service.model.googleDtos.GoogleMapApiRawDtos;
import com.technonext.map_service.model.googleDtos.GoogleMapDtos;
import com.technonext.map_service.service.GoogleMapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import reactor.core.publisher.Mono;

/**
 * Implementation of the Google Maps service that handles mapping between
 * raw Google Maps API responses and our application's DTOs
 */
@Service
@Slf4j
public class GoogleMapServiceImpl implements GoogleMapService {

    private final WebClient webClient;

    @Value("${google.maps.api-key}")
    private String apiKey;

    private static final String PLACE_SEARCH_URL = "https://maps.googleapis.com/maps/api/place/textsearch/json";
    private static final String GEOCODE_URL = "https://maps.googleapis.com/maps/api/geocode/json";
    private static final String DISTANCE_MATRIX_URL = "https://maps.googleapis.com/maps/api/distancematrix/json";
    private static final String DIRECTIONS_URL = "https://maps.googleapis.com/maps/api/directions/json";

    public GoogleMapServiceImpl(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    /**
     * Forward geocoding - from text query to coordinates
     */
    @Override
    public CompletableFuture<GoogleMapDtos.GeocodingResponse> geocode(String query, String language, int limit) {
        return webClient.get()
                .uri(PLACE_SEARCH_URL, uriBuilder -> uriBuilder
                        .queryParam("query", query)
                        .queryParam("language", language)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapApiRawDtos.GeocodingRawResponse.class)
                .map(rawResponse -> {
                    GoogleMapDtos.GeocodingResponse response = new GoogleMapDtos.GeocodingResponse();
                    response.setSuccess("OK".equals(rawResponse.getStatus()));
                    response.setMessage(rawResponse.getStatus());

                    if (rawResponse.getResults() != null) {
                        List<GoogleMapDtos.GeocodingResponse.GeocodingResult> results = rawResponse.getResults().stream()
                                .map(this::convertToGeocodingResult)
                                .collect(Collectors.toList());

                        if (results.size() > limit) {
                            results = results.subList(0, limit);
                        }

                        response.setResults(results);
                    }

                    return response;
                })
                .toFuture();
    }

    /**
     * Reverse geocoding - from coordinates to address
     */
    @Override
    public CompletableFuture<GoogleMapDtos.GeocodingResponse> reverseGeocode(double lat, double lon, String language) {
        String latlng = lat + "," + lon;
        return webClient.get()
                .uri(GEOCODE_URL, uriBuilder -> uriBuilder
                        .queryParam("latlng", latlng)
                        .queryParam("language", language)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapApiRawDtos.GeocodingRawResponse.class)
                .map(rawResponse -> {
                    GoogleMapDtos.GeocodingResponse response = new GoogleMapDtos.GeocodingResponse();
                    response.setSuccess("OK".equals(rawResponse.getStatus()));
                    response.setMessage(rawResponse.getStatus());

                    if (rawResponse.getResults() != null) {
                        List<GoogleMapDtos.GeocodingResponse.GeocodingResult> results = rawResponse.getResults().stream()
                                .map(this::convertToGeocodingResult)
                                .collect(Collectors.toList());

                        response.setResults(results);
                    }

                    return response;
                })
                .toFuture();
    }

    /**
     * Get distance and duration between two points
     */
    @Override
    public CompletableFuture<GoogleMapDtos.DistanceResponse> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        String origins = fromLat + "," + fromLon;
        String destinations = toLat + "," + toLon;

        return webClient.get()
                .uri(DISTANCE_MATRIX_URL, uriBuilder -> uriBuilder
                        .queryParam("origins", origins)
                        .queryParam("destinations", destinations)
                        .queryParam("mode", mode)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapApiRawDtos.DistanceMatrixRawResponse.class)
                .map(rawResponse -> {
                    GoogleMapDtos.DistanceResponse response = new GoogleMapDtos.DistanceResponse();
                    response.setSuccess("OK".equals(rawResponse.getStatus()));
                    response.setMessage(rawResponse.getStatus());

                    if (rawResponse.getRows() != null && !rawResponse.getRows().isEmpty() &&
                            rawResponse.getRows().get(0).getElements() != null && !rawResponse.getRows().get(0).getElements().isEmpty()) {

                        GoogleMapApiRawDtos.DistanceMatrixRawResponse.Element element = rawResponse.getRows().get(0).getElements().get(0);

                        if (element.getDistance() != null) {
                            response.setDistanceInMeters(element.getDistance().getValue());
                        }

                        if (element.getDuration() != null) {
                            response.setDurationInSeconds(element.getDuration().getValue());
                        }
                    }

                    return response;
                })
                .toFuture();
    }

    /**
     * Get detailed directions between two points
     */
    @Override
    public CompletableFuture<GoogleMapDtos.DirectionsResponse> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        String origin = fromLat + "," + fromLon;
        String destination = toLat + "," + toLon;

        return webClient.get()
                .uri(DIRECTIONS_URL, uriBuilder -> uriBuilder
                        .queryParam("origin", origin)
                        .queryParam("destination", destination)
                        .queryParam("mode", mode)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapApiRawDtos.DirectionsRawResponse.class)
                .map(this::convertToDirectionsResponse)
                .toFuture();
    }

    /**
     * Helper method to convert raw Google geocoding result to our DTO
     */
    private GoogleMapDtos.GeocodingResponse.GeocodingResult convertToGeocodingResult(
            GoogleMapApiRawDtos.GeocodingRawResponse.GeocodingRawResult rawResult) {
        GoogleMapDtos.GeocodingResponse.GeocodingResult result = new GoogleMapDtos.GeocodingResponse.GeocodingResult();
        result.setPlaceId(rawResult.getPlaceId());
        result.setFormattedAddress(rawResult.getFormattedAddress());

        if (rawResult.getGeometry() != null && rawResult.getGeometry().getLocation() != null) {
            result.setLatitude(rawResult.getGeometry().getLocation().getLat());
            result.setLongitude(rawResult.getGeometry().getLocation().getLng());
        }

        result.setTypes(rawResult.getTypes());

        if (rawResult.getAddressComponents() != null) {
            result.setAddressComponents(rawResult.getAddressComponents().stream()
                    .map(this::convertToAddressComponent)
                    .collect(Collectors.toList()));
        }

        return result;
    }

    /**
     * Helper method to convert raw address component to our DTO
     */
    private GoogleMapDtos.GeocodingResponse.GeocodingResult.AddressComponent convertToAddressComponent(
            GoogleMapApiRawDtos.GeocodingRawResponse.AddressComponentRaw rawComponent) {
        return GoogleMapDtos.GeocodingResponse.GeocodingResult.AddressComponent.builder()
                .longName(rawComponent.getLongName())
                .shortName(rawComponent.getShortName())
                .types(rawComponent.getTypes())
                .build();
    }

    /**
     * Convert raw directions response to our DTO
     */
    private GoogleMapDtos.DirectionsResponse convertToDirectionsResponse(GoogleMapApiRawDtos.DirectionsRawResponse rawResponse) {
        GoogleMapDtos.DirectionsResponse response = new GoogleMapDtos.DirectionsResponse();
        response.setSuccess("OK".equals(rawResponse.getStatus()));
        response.setMessage(rawResponse.getStatus());

        if (rawResponse.getRoutes() != null && !rawResponse.getRoutes().isEmpty()) {
            List<GoogleMapDtos.DirectionsResponse.Route> routes = rawResponse.getRoutes().stream()
                    .map(this::convertToRoute)
                    .collect(Collectors.toList());

            response.setRoutes(routes);
        }

        return response;
    }

    /**
     * Convert raw route to our DTO
     */
    private GoogleMapDtos.DirectionsResponse.Route convertToRoute(GoogleMapApiRawDtos.DirectionsRawResponse.Route rawRoute) {
        GoogleMapDtos.DirectionsResponse.Route route = new GoogleMapDtos.DirectionsResponse.Route();
        route.setSummary(rawRoute.getSummary());

        if (rawRoute.getOverviewPolyline() != null) {
            route.setEncodedPolyline(rawRoute.getOverviewPolyline().getPoints());
        }

        if (rawRoute.getLegs() != null) {
            // Extract total distance and duration from first leg
            if (!rawRoute.getLegs().isEmpty()) {
                GoogleMapApiRawDtos.DirectionsRawResponse.Leg firstLeg = rawRoute.getLegs().get(0);
                if (firstLeg.getDistance() != null) {
                    route.setDistanceInMeters(firstLeg.getDistance().getValue());
                }
                if (firstLeg.getDuration() != null) {
                    route.setDurationInSeconds(firstLeg.getDuration().getValue());
                }
            }

            // Convert all legs
            List<GoogleMapDtos.DirectionsResponse.Route.Leg> legs = rawRoute.getLegs().stream()
                    .map(this::convertToLeg)
                    .collect(Collectors.toList());

            route.setLegs(legs);
        }

        // Waypoints would typically be extracted from the raw response
        // For simplicity, we'll create waypoints from the start/end of each leg
        if (rawRoute.getLegs() != null && !rawRoute.getLegs().isEmpty()) {
            List<GoogleMapDtos.DirectionsResponse.Route.Waypoint> waypoints = new ArrayList<>();

            // Add start point of first leg
            GoogleMapApiRawDtos.DirectionsRawResponse.Leg firstLeg = rawRoute.getLegs().get(0);
            if (firstLeg.getSteps() != null && !firstLeg.getSteps().isEmpty()) {
                GoogleMapApiRawDtos.DirectionsRawResponse.Step firstStep = firstLeg.getSteps().get(0);
                waypoints.add(GoogleMapDtos.DirectionsResponse.Route.Waypoint.builder()
                        .name(firstLeg.getStartAddress())
                        .latitude(firstStep.getStartLocation().getLat())
                        .longitude(firstStep.getStartLocation().getLng())
                        .build());
            }

            // Add end point of last leg
            GoogleMapApiRawDtos.DirectionsRawResponse.Leg lastLeg = rawRoute.getLegs().get(rawRoute.getLegs().size() - 1);
            if (lastLeg.getSteps() != null && !lastLeg.getSteps().isEmpty()) {
                GoogleMapApiRawDtos.DirectionsRawResponse.Step lastStep = lastLeg.getSteps().get(lastLeg.getSteps().size() - 1);
                waypoints.add(GoogleMapDtos.DirectionsResponse.Route.Waypoint.builder()
                        .name(lastLeg.getEndAddress())
                        .latitude(lastStep.getEndLocation().getLat())
                        .longitude(lastStep.getEndLocation().getLng())
                        .build());
            }

            route.setWaypoints(waypoints);
        }

        return route;
    }

    /**
     * Convert raw leg to our DTO
     */
    private GoogleMapDtos.DirectionsResponse.Route.Leg convertToLeg(GoogleMapApiRawDtos.DirectionsRawResponse.Leg rawLeg) {
        GoogleMapDtos.DirectionsResponse.Route.Leg leg = new GoogleMapDtos.DirectionsResponse.Route.Leg();

        if (rawLeg.getDistance() != null) {
            leg.setDistanceInMeters(rawLeg.getDistance().getValue());
        }

        if (rawLeg.getDuration() != null) {
            leg.setDurationInSeconds(rawLeg.getDuration().getValue());
        }

        leg.setStartAddress(rawLeg.getStartAddress());
        leg.setEndAddress(rawLeg.getEndAddress());

        if (rawLeg.getSteps() != null) {
            List<GoogleMapDtos.DirectionsResponse.Route.Step> steps = rawLeg.getSteps().stream()
                    .map(this::convertToStep)
                    .collect(Collectors.toList());

            leg.setSteps(steps);
        }

        return leg;
    }

    /**
     * Convert raw step to our DTO
     */
    private GoogleMapDtos.DirectionsResponse.Route.Step convertToStep(GoogleMapApiRawDtos.DirectionsRawResponse.Step rawStep) {
        GoogleMapDtos.DirectionsResponse.Route.Step step = new GoogleMapDtos.DirectionsResponse.Route.Step();

        if (rawStep.getDistance() != null) {
            step.setDistanceInMeters(rawStep.getDistance().getValue());
        }

        if (rawStep.getDuration() != null) {
            step.setDurationInSeconds(rawStep.getDuration().getValue());
        }

        step.setInstructions(rawStep.getHtmlInstructions());

        if (rawStep.getPolyline() != null) {
            step.setEncodedPolyline(rawStep.getPolyline().getPoints());
        }

        step.setTravelMode(rawStep.getTravelMode());
        step.setManeuver(rawStep.getManeuver());

        if (rawStep.getStartLocation() != null) {
            GoogleMapDtos.Location startLocation = new GoogleMapDtos.Location();
            startLocation.setLatitude(rawStep.getStartLocation().getLat());
            startLocation.setLongitude(rawStep.getStartLocation().getLng());
            step.setStartLocation(startLocation);
        }

        if (rawStep.getEndLocation() != null) {
            GoogleMapDtos.Location endLocation = new GoogleMapDtos.Location();
            endLocation.setLatitude(rawStep.getEndLocation().getLat());
            endLocation.setLongitude(rawStep.getEndLocation().getLng());
            step.setEndLocation(endLocation);
        }

        return step;
    }

    @Override
    public CompletableFuture<PlaceSearchResponse> searchPlaces(String query, String language, int limit) {
        log.debug("Initiating place search: query={}, language={}, limit={}", query, language, limit);

        String uri = UriComponentsBuilder.fromPath("/maps/api/place/textsearch/json")
                .queryParam("query", query)
                .queryParam("key", apiKey)
                .queryParamIfPresent("language", Optional.ofNullable(language).filter(this::isNotBlank))
                .build()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(GoogleMapApiRawDtos.PlacesSearchResponse.class)
                .map(response -> convertToPlaceSearchResponse(response, limit))
                .onErrorResume(ex -> {
                    log.error("Google Maps Places API error: {}", ex.getMessage());
                    return Mono.error(new ServiceException("Google Maps API error: " + ex.getMessage(), ex));
                })
                .toFuture();
    }

    @Override
    public CompletableFuture<PlaceSearchResponse> searchPlacesNearby(
            String query, double lat, double lon, int radius, String language, int limit) {
        log.debug("Nearby search: query={}, lat={}, lon={}, radius={}, language={}, limit={}",
                query, lat, lon, radius, language, limit);

        String uri = UriComponentsBuilder.fromPath("/maps/api/place/nearbysearch/json")
                .queryParam("location", lat + "," + lon)
                .queryParam("key", apiKey)
                .queryParamIfPresent("radius", Optional.of(radius).filter(r -> r > 0))
                .queryParamIfPresent("keyword", Optional.ofNullable(query).filter(this::isNotBlank))
                .queryParamIfPresent("language", Optional.ofNullable(language).filter(this::isNotBlank))
                .build()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(GoogleMapApiRawDtos.PlacesSearchResponse.class)
                .map(response -> convertToPlaceSearchResponse(response, limit))
                .onErrorResume(ex -> {
                    log.error("Google Maps Nearby Places API error: {}", ex.getMessage());
                    return Mono.error(new ServiceException("Google Maps API error: " + ex.getMessage(), ex));
                })
                .toFuture();
    }

    private PlaceSearchResponse convertToPlaceSearchResponse(GoogleMapApiRawDtos.PlacesSearchResponse response, int limit) {
        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            return PlaceSearchResponse.builder().places(List.of()).build();
        }

        List<PlaceSearchResponse.Place> places = response.getResults().stream()
                .limit(limit > 0 ? limit : Long.MAX_VALUE)
                .map(result -> PlaceSearchResponse.Place.builder()
                        .placeId(result.getPlace_id())
                        .name(result.getName())
                        .lat(Optional.ofNullable(result.getGeometry())
                                .map(g -> g.getLocation().getLat())
                                .orElse(0.0))
                        .lng(Optional.ofNullable(result.getGeometry())
                                .map(g -> g.getLocation().getLng())
                                .orElse(0.0))
                        .build())
                .collect(Collectors.toList());

        log.debug("Mapped {} places", places.size());
        return PlaceSearchResponse.builder().places(places).build();
    }

    private boolean isNotBlank(String str) {
        return str != null && !str.isBlank();
    }
}
