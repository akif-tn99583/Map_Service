// Updated GoogleMapServiceImpl - using simple DTO for reverse geocoding only
package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.WaypointWithOrder;
import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.model.google.SimpleGeocodingResponse;
import com.technonext.map_service.service.GoogleMapService;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.util.GoogleMapConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class GoogleMapServiceImpl implements GoogleMapService {

    private final WebClient webClient;
    private final GoogleMapConverter googleMapConverter;
    private final LocalMapService localMapService;

    @Value("${google.maps.api-key}")
    private String apiKey;

    private static final String GEOCODE_URL = "https://maps.googleapis.com/maps/api/geocode/json";
    private static final String PLACE_SEARCH_URL = "https://maps.googleapis.com/maps/api/place/textsearch/json";
    private static final String DIRECTIONS_URL = "https://maps.googleapis.com/maps/api/directions/json";

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit) {
        log.info("Places search (geocode) query: {}, language: {}, limit: {}", query, language, limit);

        return callGoogleMaps(client ->
                client.get()
                        .uri(PLACE_SEARCH_URL, uriBuilder -> uriBuilder
                                .queryParam("query", query)
                                .queryParam("language", language)
                                .queryParam("key", apiKey)
                                .build())
                        .retrieve()
                        .bodyToMono(String.class)  // deserialize whole response
                        .map(response ->
                                // map array to list of your DTOs
                                googleMapConverter.parseToLocationMarkers(response, limit)
                        )
                        .doOnSuccess(list -> log.info("Places search successful: {} results", list.size()))
                        .doOnError(err -> log.error("Places search failed for query: {}", query, err))
        ).thenApply(locationMarkers -> {
            // Save to local DB asynchronously without blocking the response
            localMapService.saveLocationData(locationMarkers)
                    .exceptionally(throwable -> {
                        log.warn("Failed to save geocode results to local DB", throwable);
                        return null; // Don't fail the main flow
                    });

            return locationMarkers; // Return the original data unchanged
        });
    }

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language) {
        log.info("Reverse geocoding at coordinates: {},{}, language: {}", lat, lon, language);

        return callGoogleMaps(client ->
                client.get()
                        .uri(GEOCODE_URL, uriBuilder -> uriBuilder
                                .queryParam("latlng", lat + "," + lon)
                                .queryParam("language", language)
                                .queryParam("key", apiKey)
                                .build())
                        .retrieve()
                        .bodyToMono(SimpleGeocodingResponse.class)
                        .map(googleMapConverter::fromSimpleGeocodingResponse)
                        .doOnSuccess(marker -> log.info("Reverse geocoding successful: {}", marker.getAddress()))
                        .doOnError(error -> log.error("Reverse geocoding failed for coordinates: {},{}", lat, lon, error))
        ).thenApply(locationMarker -> {
            // Save to local DB asynchronously without blocking the response
            localMapService.saveLocationData(List.of(locationMarker))
                    .exceptionally(throwable -> {
                        log.warn("Failed to save reverse geocode result to local DB", throwable);
                        return null; // Don't fail the main flow
                    });

            return locationMarker; // Return the original data unchanged
        });
    }

    @Override
    public CompletableFuture<RouteResponseDto> getDirections(DirectionsRequest request) {
        log.info("Google Maps: Processing directions request from ({}, {}) to ({}, {}), mode: {}, waypoints: {}",
                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                request.getMode(), request.getWaypoints() != null ? request.getWaypoints().size() : 0);


        return callGoogleMaps(client -> {
            List<LatLng> orderedWaypoints = Collections.emptyList();
            if (request.getWaypoints() != null && !request.getWaypoints().isEmpty()) {
                orderedWaypoints = request.getWaypoints().stream()
                        .sorted(Comparator.comparing(WaypointWithOrder::getOrder))
                        .map(WaypointWithOrder::getLocation)
                        .collect(Collectors.toList());
            }

            StringBuilder urlBuilder = new StringBuilder(DIRECTIONS_URL);
            urlBuilder.append("?origin=").append(request.getOrigin().getLatitude()).append(",").append(request.getOrigin().getLongitude());
            urlBuilder.append("&destination=").append(request.getDestination().getLatitude()).append(",").append(request.getDestination().getLongitude());
            urlBuilder.append("&mode=").append(request.getMode().name());
            urlBuilder.append("&key=").append(apiKey);

            if (!orderedWaypoints.isEmpty()) {
                String waypointString = buildWaypointString(orderedWaypoints, false);
                urlBuilder.append("&waypoints=").append(waypointString);
            }

            return client.get()
                    .uri(urlBuilder.toString())
                    .retrieve()
                    .bodyToMono(String.class)
                    .map(googleMapConverter::parseToRouteResponseDto)
                    .doOnSuccess(routes -> log.info("Google directions successful: {} route(s)", routes.getRoutes().size()))
                    .doOnError(error -> log.error("Google directions failed for route: ({},{}) to ({},{})",
                            request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                            request.getDestination().getLatitude(), request.getDestination().getLongitude(), error));
        });
    }

    private String buildWaypointString(List<LatLng> waypoints, boolean optimizeOrder) {
        StringBuilder waypointBuilder = new StringBuilder();
        if (optimizeOrder) {
            waypointBuilder.append("optimize:true|");
        }
        String waypointCoordinates = waypoints.stream()
                .map(waypoint -> waypoint.getLatitude() + "," + waypoint.getLongitude())
                .collect(Collectors.joining("|"));
        waypointBuilder.append(waypointCoordinates);
        return waypointBuilder.toString();
    }

    /**
     * Generic method to handle all Google Maps API calls with functional programming
     */
    private <T> CompletableFuture<T> callGoogleMaps(Function<WebClient, Mono<T>> apiCall) {
        CompletableFuture<T> future = new CompletableFuture<>();

        try {
            apiCall.apply(webClient)
                    .doOnSubscribe(subscription -> log.debug("Initiating Google Maps API request"))
                    .doOnSuccess(result -> {
                        log.debug("Google Maps API request completed successfully");
                        future.complete(result);
                    })
                    .doOnError(error -> {
                        log.debug("Google Maps API request failed");
                        ServiceException serviceException = mapToServiceException(error);
                        future.completeExceptionally(serviceException);
                    })
                    .onErrorMap(this::mapToServiceException)
                    .subscribe(
                            result -> {
                            }, // Success handled in doOnSuccess
                            error -> {
                            }   // Error handled in doOnError
                    );

        } catch (Exception e) {
            log.error("Failed to initiate Google Maps API call", e);
            future.completeExceptionally(new ServiceException("Google Maps API call failed", e));
        }

        return future;
    }

    /**
     * Map exceptions to ServiceException
     */
    private ServiceException mapToServiceException(Throwable error) {
        if (error instanceof WebClientResponseException webError) {
            return switch (webError.getStatusCode().value()) {
                case 400 -> new ServiceException("Invalid request parameters");
                case 401, 403 -> new ServiceException("Authentication failed - check API key");
                case 429 -> new ServiceException("Rate limit exceeded");
                case 500, 502, 503 -> new ServiceException("Google Maps service temporarily unavailable");
                default -> new ServiceException("Google Maps API error (HTTP " + webError.getStatusCode() + ")");
            };
        }

        if (error instanceof ServiceException serviceError) {
            return serviceError;
        }

        return new ServiceException("Unexpected Google Maps error: " + error.getMessage(), error);
    }
}