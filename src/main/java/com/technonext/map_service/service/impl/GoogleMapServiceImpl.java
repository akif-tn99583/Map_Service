package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.googleDtos.GoogleMapDtos;
import com.technonext.map_service.service.GoogleMapService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.CompletableFuture;

@Service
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

    @Override
    public CompletableFuture<GoogleMapDtos.GeocodingResponse> geocode(String query, String language, int limit) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(PLACE_SEARCH_URL)
                        .queryParam("query", query)
                        .queryParam("language", language)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapDtos.GeocodingResponse.class)
                .map(response -> {
                    if (response.getResults() != null && response.getResults().size() > limit) {
                        response.setResults(response.getResults().subList(0, limit));
                    }
                    return response;
                })
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.GeocodingResponse> reverseGeocode(double lat, double lon, String language) {
        String latlng = lat + "," + lon;
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(GEOCODE_URL)
                        .queryParam("latlng", latlng)
                        .queryParam("language", language)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapDtos.GeocodingResponse.class)
                .toFuture();
    }

    @Override
    public CompletableFuture<GoogleMapDtos.DistanceResponse> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        String origins = fromLat + "," + fromLon;
        String destinations = toLat + "," + toLon;

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(DISTANCE_MATRIX_URL)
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
    public CompletableFuture<GoogleMapDtos.DirectionsResponse> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        String origin = fromLat + "," + fromLon;
        String destination = toLat + "," + toLon;

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(DIRECTIONS_URL)
                        .queryParam("origin", origin)
                        .queryParam("destination", destination)
                        .queryParam("mode", mode)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(GoogleMapDtos.DirectionsResponse.class)
                .toFuture();
    }
}
