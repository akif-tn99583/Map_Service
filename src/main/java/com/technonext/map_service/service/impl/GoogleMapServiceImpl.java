package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.googleDtos.GoogleMapDtos;
import com.technonext.map_service.service.GoogleMapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.beans.factory.annotation.Value;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class GoogleMapServiceImpl implements GoogleMapService {

    private final WebClient webClient;

    @Value("${google.maps.api-key}")
    private String apiKey;

    private static final String GEOCODE_URL = "https://maps.googleapis.com/maps/api/geocode/json";
    private static final String PLACE_SEARCH_URL = "https://maps.googleapis.com/maps/api/place/textsearch/json";
    private static final String DISTANCE_MATRIX_URL = "https://maps.googleapis.com/maps/api/distancematrix/json";
    private static final String DIRECTIONS_URL = "https://maps.googleapis.com/maps/api/directions/json";



    @Override
    public CompletableFuture<GoogleMapDtos.GeocodingResponse> geocode(String query, String language, int limit) {
        log.info("Geocoding query: {}, language: {}, limit: {}", query, language, limit);

        return webClient.get()
                .uri(PLACE_SEARCH_URL, uriBuilder -> uriBuilder
                        .queryParam("query", query)
                        .queryParam("language", language)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapDtos.GeocodingResponse.class)
                .map(response -> {
                    // Apply limit if needed
                    if (response.getResults() != null && response.getResults().size() > limit) {
                        response.setResults(response.getResults().subList(0, limit));
                    }
                    log.info("Geocoding response: {}", response);
                    return response;
                })
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.GeocodingResponse> reverseGeocode(double lat, double lon, String language) {
        log.info("Reverse geocoding at coordinates: {},{}, language: {}", lat, lon, language);
        String latlng = lat + "," + lon;
        return webClient.get()
                .uri(GEOCODE_URL, uriBuilder -> uriBuilder
                        .queryParam("latlng", latlng)
                        .queryParam("language", language)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapDtos.GeocodingResponse.class)
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.DistanceResponse> getDistanceMatrix(
            double fromLat, double fromLon, double toLat, double toLon, String mode) {

        log.info("Getting distance matrix from {},{} to {},{}, mode: {}",
                fromLat, fromLon, toLat, toLon, mode);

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
                .bodyToMono(GoogleMapDtos.DistanceResponse.class)
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.DirectionsResponse> getDistanceMatrixDetails(
            double fromLat, double fromLon, double toLat, double toLon, String mode) {

        log.info("Getting detailed directions from {},{} to {},{}, mode: {}",
                fromLat, fromLon, toLat, toLon, mode);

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
                .bodyToMono(GoogleMapDtos.DirectionsResponse.class)
                .map(response -> {
                    // Populate derived fields like waypoints
                    if (response.getRoutes() != null) {
                        for (GoogleMapDtos.DirectionsResponse.Route route : response.getRoutes()) {
                            populateWaypoints(route);
                        }
                    }
                    return response;
                })
                .toFuture();
    }

    /**
     * Populates waypoints for a route based on the first and last points
     */
    private void populateWaypoints(GoogleMapDtos.DirectionsResponse.Route route) {
        List<GoogleMapDtos.DirectionsResponse.Route.Waypoint> waypoints = new ArrayList<>();

        if (route.getLegs() != null && !route.getLegs().isEmpty()) {
            GoogleMapDtos.DirectionsResponse.Route.Leg firstLeg = route.getLegs().get(0);
            GoogleMapDtos.DirectionsResponse.Route.Leg lastLeg = route.getLegs().get(route.getLegs().size() - 1);

            // Add start waypoint
            if (firstLeg.getSteps() != null && !firstLeg.getSteps().isEmpty()) {
                GoogleMapDtos.DirectionsResponse.Route.Step firstStep = firstLeg.getSteps().get(0);

                if (firstStep.getStartLocation() != null) {
                    waypoints.add(GoogleMapDtos.DirectionsResponse.Route.Waypoint.builder()
                            .name(firstLeg.getStartAddress())
                            .latitude(firstStep.getStartLocation().getLatitude())
                            .longitude(firstStep.getStartLocation().getLongitude())
                            .build());
                }
            }

            // Add end waypoint
            if (lastLeg.getSteps() != null && !lastLeg.getSteps().isEmpty()) {
                GoogleMapDtos.DirectionsResponse.Route.Step lastStep =
                        lastLeg.getSteps().get(lastLeg.getSteps().size() - 1);

                if (lastStep.getEndLocation() != null) {
                    waypoints.add(GoogleMapDtos.DirectionsResponse.Route.Waypoint.builder()
                            .name(lastLeg.getEndAddress())
                            .latitude(lastStep.getEndLocation().getLatitude())
                            .longitude(lastStep.getEndLocation().getLongitude())
                            .build());
                }
            }
        }

        route.setWaypoints(waypoints);
    }
}
