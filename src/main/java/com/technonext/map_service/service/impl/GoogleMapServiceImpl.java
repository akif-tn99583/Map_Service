package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;

import com.technonext.map_service.model.dto.response.PlaceSearchResponse;
import com.technonext.map_service.model.googleDtos.GoogleApiResponses;
import com.technonext.map_service.model.googleDtos.GoogleMapDtos;
import com.technonext.map_service.service.GoogleMapService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import reactor.core.publisher.Mono;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleMapServiceImpl implements GoogleMapService {

    private final WebClient webClient;

    @Value("${google.maps.api-key}")
    private String apiKey;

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
                .bodyToMono(GoogleApiResponses.PlacesSearchResponse.class)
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
                .bodyToMono(GoogleApiResponses.PlacesSearchResponse.class)
                .map(response -> convertToPlaceSearchResponse(response, limit))
                .onErrorResume(ex -> {
                    log.error("Google Maps Nearby Places API error: {}", ex.getMessage());
                    return Mono.error(new ServiceException("Google Maps API error: " + ex.getMessage(), ex));
                })
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.GeocodingResponse> geocode(String query, String language, int limit) {
        log.debug("Geocoding: query={}, language={}, limit={}", query, language, limit);

        String uri = UriComponentsBuilder.fromPath("/maps/api/geocode/json")
                .queryParam("address", query)
                .queryParam("key", apiKey)
                .queryParamIfPresent("language", Optional.ofNullable(language).filter(this::isNotBlank))
                .build()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(GoogleApiResponses.GeocodingResponse.class)
                .map(response -> convertToGeocodingResponse(response, limit))
                .onErrorResume(ex -> {
                    log.error("Google Maps Geocoding API error: {}", ex.getMessage());
                    return Mono.just(GoogleMapDtos.GeocodingResponse.builder()
                            .success(false)
                            .message("Error: " + ex.getMessage())
                            .results(Collections.emptyList())
                            .build());
                })
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.GeocodingResponse> reverseGeocode(double lat, double lon, String language) {
        log.debug("Reverse geocoding: lat={}, lon={}, language={}", lat, lon, language);

        String uri = UriComponentsBuilder.fromPath("/maps/api/geocode/json")
                .queryParam("latlng", lat + "," + lon)
                .queryParam("key", apiKey)
                .queryParamIfPresent("language", Optional.ofNullable(language).filter(this::isNotBlank))
                .build()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(GoogleApiResponses.GeocodingResponse.class)
                .map(response -> convertToGeocodingResponse(response, 1))
                .onErrorResume(ex -> {
                    log.error("Google Maps Reverse Geocoding API error: {}", ex.getMessage());
                    return Mono.just(GoogleMapDtos.GeocodingResponse.builder()
                            .success(false)
                            .message("Error: " + ex.getMessage())
                            .results(Collections.emptyList())
                            .build());
                })
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.DistanceResponse> getDistanceMatrix(
            double fromLat, double fromLon, double toLat, double toLon, String mode) {
        log.debug("Distance matrix: from=({},{}), to=({},{}), mode={}",
                fromLat, fromLon, toLat, toLon, mode);

        String uri = UriComponentsBuilder.fromPath("/maps/api/distancematrix/json")
                .queryParam("origins", fromLat + "," + fromLon)
                .queryParam("destinations", toLat + "," + toLon)
                .queryParam("key", apiKey)
                .queryParamIfPresent("mode", Optional.ofNullable(mode).filter(this::isNotBlank))
                .build()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(GoogleApiResponses.DistanceMatrixResponse.class)
                .map(this::convertToDistanceResponse)
                .onErrorResume(ex -> {
                    log.error("Google Maps Distance Matrix API error: {}", ex.getMessage());
                    return Mono.just(GoogleMapDtos.DistanceResponse.builder()
                            .success(false)
                            .message("Error: " + ex.getMessage())
                            .distanceInMeters(0)
                            .durationInSeconds(0)
                            .build());
                })
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.DirectionsResponse> getDistanceMatrixDetails(
            double fromLat, double fromLon, double toLat, double toLon, String mode) {
        log.debug("Distance matrix details: from=({},{}), to=({},{}), mode={}",
                fromLat, fromLon, toLat, toLon, mode);

        String uri = UriComponentsBuilder.fromPath("/maps/api/directions/json")
                .queryParam("origin", fromLat + "," + fromLon)
                .queryParam("destination", toLat + "," + toLon)
                .queryParam("key", apiKey)
                .queryParamIfPresent("mode", Optional.ofNullable(mode).filter(this::isNotBlank))
                .build()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(GoogleApiResponses.DirectionsResponse.class)
                .map(response -> convertToDirectionsResponse(response, fromLat, fromLon, toLat, toLon))
                .onErrorResume(ex -> {
                    log.error("Google Maps Directions API error: {}", ex.getMessage());
                    return Mono.just(GoogleMapDtos.DirectionsResponse.builder()
                            .success(false)
                            .message("Error: " + ex.getMessage())
                            .routes(Collections.emptyList())
                            .build());
                })
                .toFuture();
    }

    // Conversion methods from Google API responses to our DTOs

    private PlaceSearchResponse convertToPlaceSearchResponse(GoogleApiResponses.PlacesSearchResponse response, int limit) {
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
//                        .address(result.getFormatted_address())
//                        .vicinity(result.getVicinity())
                        .build())
                .collect(Collectors.toList());

        log.debug("Mapped {} places", places.size());
        return PlaceSearchResponse.builder().places(places).build();
    }

    private GoogleMapDtos.GeocodingResponse convertToGeocodingResponse(
            GoogleApiResponses.GeocodingResponse response, int limit) {

        boolean success = "OK".equals(response.getStatus());

        if (!success || response.getResults() == null || response.getResults().isEmpty()) {
            return GoogleMapDtos.GeocodingResponse.builder()
                    .success(false)
                    .message("No results found: " + response.getStatus())
                    .results(Collections.emptyList())
                    .build();
        }

        int resultsToProcess = Math.min(limit, response.getResults().size());
        List<GoogleMapDtos.GeocodingResponse.GeocodingResult> customResults = new ArrayList<>();

        for (int i = 0; i < resultsToProcess; i++) {
            GoogleApiResponses.GeocodingResponse.GeocodingResult result = response.getResults().get(i);

            // Convert address components
            List<GoogleMapDtos.GeocodingResponse.GeocodingResult.AddressComponent> addressComponents =
                    result.getAddress_components().stream()
                            .map(component -> GoogleMapDtos.GeocodingResponse.GeocodingResult.AddressComponent.builder()
                                    .longName(component.getLong_name())
                                    .shortName(component.getShort_name())
                                    .types(component.getTypes())
                                    .build())
                            .collect(Collectors.toList());

            // Create a custom geocoding result
            GoogleMapDtos.GeocodingResponse.GeocodingResult customResult =
                    GoogleMapDtos.GeocodingResponse.GeocodingResult.builder()
                            .placeId(result.getPlace_id())
                            .formattedAddress(result.getFormatted_address())
                            .latitude(result.getGeometry().getLocation().getLat())
                            .longitude(result.getGeometry().getLocation().getLng())
                            .addressComponents(addressComponents)
                            .types(result.getTypes())
                            .build();

            customResults.add(customResult);
        }

        return GoogleMapDtos.GeocodingResponse.builder()
                .success(true)
                .message("OK")
                .results(customResults)
                .build();
    }

    private GoogleMapDtos.DistanceResponse convertToDistanceResponse(
            GoogleApiResponses.DistanceMatrixResponse response) {

        boolean success = "OK".equals(response.getStatus());

        if (!success || response.getRows() == null || response.getRows().isEmpty() ||
                response.getRows().getFirst().getElements() == null || response.getRows().getFirst().getElements().isEmpty() ||
                !"OK".equals(response.getRows().getFirst().getElements().getFirst().getStatus())) {

            return GoogleMapDtos.DistanceResponse.builder()
                    .success(false)
                    .message("No route found: " + response.getStatus())
                    .distanceInMeters(0)
                    .durationInSeconds(0)
                    .build();
        }

        GoogleApiResponses.DistanceMatrixResponse.Element element = response.getRows().get(0).getElements().get(0);

        return GoogleMapDtos.DistanceResponse.builder()
                .success(true)
                .message("OK")
                .distanceInMeters(element.getDistance().getValue())
                .durationInSeconds(element.getDuration().getValue())
                .build();
    }

    private GoogleMapDtos.DirectionsResponse convertToDirectionsResponse(
            GoogleApiResponses.DirectionsResponse response, double fromLat, double fromLon, double toLat, double toLon) {

        boolean success = "OK".equals(response.getStatus());

        if (!success || response.getRoutes() == null || response.getRoutes().isEmpty()) {
            return GoogleMapDtos.DirectionsResponse.builder()
                    .success(false)
                    .message("No route found: " + response.getStatus())
                    .routes(Collections.emptyList())
                    .build();
        }

        List<GoogleMapDtos.DirectionsResponse.Route> routes = new ArrayList<>();

        for (GoogleApiResponses.DirectionsResponse.Route googleRoute : response.getRoutes()) {
            // Create waypoints
            List<GoogleMapDtos.DirectionsResponse.Route.Waypoint> waypoints = new ArrayList<>();
            waypoints.add(GoogleMapDtos.DirectionsResponse.Route.Waypoint.builder()
                    .name("Origin")
                    .latitude(fromLat)
                    .longitude(fromLon)
                    .build());

            waypoints.add(GoogleMapDtos.DirectionsResponse.Route.Waypoint.builder()
                    .name("Destination")
                    .latitude(toLat)
                    .longitude(toLon)
                    .build());

            // Process legs
            List<GoogleMapDtos.DirectionsResponse.Route.Leg> legs = new ArrayList<>();

            for (GoogleApiResponses.DirectionsResponse.Leg googleLeg : googleRoute.getLegs()) {
                List<GoogleMapDtos.DirectionsResponse.Route.Step> steps = new ArrayList<>();

                for (GoogleApiResponses.DirectionsResponse.Step googleStep : googleLeg.getSteps()) {
                    GoogleMapDtos.DirectionsResponse.Route.Step step =
                            GoogleMapDtos.DirectionsResponse.Route.Step.builder()
                                    .distanceInMeters(googleStep.getDistance().getValue())
                                    .durationInSeconds(googleStep.getDuration().getValue())
                                    .instructions(googleStep.getHtml_instructions().replaceAll("<[^>]*>", ""))
                                    .encodedPolyline(googleStep.getPolyline().getPoints())
                                    .travelMode(googleStep.getTravel_mode())
                                    .maneuver(googleStep.getManeuver())
                                    .startLocation(new GoogleMapDtos.Location(
                                            googleStep.getStart_location().getLat(), googleStep.getStart_location().getLng()))
                                    .endLocation(new GoogleMapDtos.Location(
                                            googleStep.getEnd_location().getLat(), googleStep.getEnd_location().getLng()))
                                    .build();
                    steps.add(step);
                }

                GoogleMapDtos.DirectionsResponse.Route.Leg leg =
                        GoogleMapDtos.DirectionsResponse.Route.Leg.builder()
                                .distanceInMeters(googleLeg.getDistance().getValue())
                                .durationInSeconds(googleLeg.getDuration().getValue())
                                .startAddress(googleLeg.getStart_address())
                                .endAddress(googleLeg.getEnd_address())
                                .steps(steps)
                                .build();
                legs.add(leg);
            }

            GoogleMapDtos.DirectionsResponse.Route route = GoogleMapDtos.DirectionsResponse.Route.builder()
                    .distanceInMeters(googleRoute.getLegs().getFirst().getDistance().getValue())
                    .durationInSeconds(googleRoute.getLegs().getFirst().getDuration().getValue())
                    .summary(googleRoute.getSummary())
                    .encodedPolyline(googleRoute.getOverview_polyline().getPoints())
                    .legs(legs)
                    .waypoints(waypoints)
                    .build();

            routes.add(route);
        }

        return GoogleMapDtos.DirectionsResponse.builder()
                .success(true)
                .message("OK")
                .routes(routes)
                .build();
    }

    // Utility methods
    private boolean isNotBlank(String str) {
        return str != null && !str.isBlank();
    }
}