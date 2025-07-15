package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.WaypointWithOrder;
import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.model.enums.TravelMode;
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

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.IntStream;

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
    private static final String PLACES_TEXT_SEARCH_URL = "https://places.googleapis.com/v1/places:searchText";
    private static final String ROUTES_API_URL = "https://routes.googleapis.com/directions/v2:computeRoutes";

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request) {
        log.info("Places Text Search: Processing query: {}, language: {}, limit: {}", request.getQuery(), request.getLanguage(), request.getLimit());

        return callGoogleMaps(client -> {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("textQuery", request.getQuery());
            requestBody.put("languageCode", request.getLanguage());
            requestBody.put("maxResultCount", Math.min(Math.max(request.getLimit(), 1), 20));

            return client.post()
                    .uri(PLACES_TEXT_SEARCH_URL)
                    .header("Content-Type", "application/json")
                    .header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", "places.id,places.displayName,places.formattedAddress,places.location,places.types")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .map(response -> googleMapConverter.parseNewPlacesApiToLocationMarkers(response, request.getLimit()))
                    .doOnSuccess(list -> log.info("Places Text Search successful: {} results", list.size()))
                    .doOnError(err -> log.error("Places Text Search failed for query: {}", request.getQuery(), err));
        }).thenApply(locationMarkers -> {
            saveToLocalDbAsync(locationMarkers);
            return locationMarkers;
        });
    }

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request) {
        log.info("Reverse geocoding at coordinates: {},{}, language: {}", request.getLat(), request.getLon(), request.getLanguage());

        return callGoogleMaps(client ->
                client.get()
                        .uri(GEOCODE_URL, uriBuilder -> uriBuilder
                                .queryParam("latlng", request.getLat() + "," + request.getLon())
                                .queryParam("language", request.getLanguage())
                                .queryParam("key", apiKey)
                                .build())
                        .retrieve()
                        .bodyToMono(SimpleGeocodingResponse.class)
                        .map(googleMapConverter::fromSimpleGeocodingResponse)
                        .doOnSuccess(marker -> log.info("Reverse geocoding successful: {}", marker.getAddress()))
                        .doOnError(error -> log.error("Reverse geocoding failed for coordinates: {},{}", request.getLat(), request.getLon(), error))
        ).thenApply(locationMarker -> {
            saveToLocalDbAsync(List.of(locationMarker));
            return locationMarker;
        });
    }

    @Override
    public CompletableFuture<RouteResponseDto> getDirections(DirectionsRequest request) {
        log.info("Routes API: Processing directions from ({}, {}) to ({}, {}), mode: {}, waypoints: {}",
                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                request.getMode(), request.getWaypoints() != null ? request.getWaypoints().size() : 0);

        return callGoogleMaps(client -> {
            Map<String, Object> requestBody = buildRoutesRequestBody(request);

            return client.post()
                    .uri(ROUTES_API_URL)
                    .header("Content-Type", "application/json")
                    .header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", "routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline," +
                            "routes.legs.startLocation,routes.legs.endLocation," +
                            "routes.legs.steps.staticDuration,routes.legs.steps.distanceMeters,routes.legs.steps.polyline.encodedPolyline,routes.legs.steps.startLocation,routes.legs.steps.endLocation")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .map(googleMapConverter::parseRoutesApiToRouteResponseDto)
                    .doOnSuccess(routes -> log.info("Routes API successful: {} route(s)",
                            routes.getRoutes() != null ? routes.getRoutes().size() : 0))
                    .doOnError(error -> log.error("Routes API failed for route: ({},{}) to ({},{})",
                            request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                            request.getDestination().getLatitude(), request.getDestination().getLongitude(), error));
        }).thenApply(routeResponse -> {
            if (request.getWaypoints() != null && !request.getWaypoints().isEmpty()) {
                List<LatLng> waypoints = request.getWaypoints().stream()
                        .sorted(Comparator.comparing(WaypointWithOrder::getOrder))
                        .map(WaypointWithOrder::getStoppage)
                        .toList();

                List<Integer> waypointOrder = IntStream.range(0, waypoints.size())
                        .boxed()
                        .toList();

                routeResponse.setWaypoints(waypoints);
                routeResponse.setWaypointOrder(waypointOrder);
            }
            return routeResponse;
        });
    }

    private Map<String, Object> buildRoutesRequestBody(DirectionsRequest request) {
        Map<String, Object> requestBody = new HashMap<>();

        requestBody.put("origin", buildLocationMap(request.getOrigin()));
        requestBody.put("destination", buildLocationMap(request.getDestination()));
        requestBody.put("travelMode", request.getMode());

        if (request.getWaypoints() != null && !request.getWaypoints().isEmpty()) {
            List<LatLng> orderedWaypoints = request.getWaypoints().stream()
                    .sorted(Comparator.comparing(WaypointWithOrder::getOrder))
                    .map(WaypointWithOrder::getStoppage)
                    .toList();

            List<Map<String, Object>> intermediates = new ArrayList<>();
            for (LatLng waypoint : orderedWaypoints) {
                intermediates.add(buildLocationMap(waypoint));
            }
            requestBody.put("intermediates", intermediates);
        }

        requestBody.put("languageCode", "en-US");
        requestBody.put("units", "METRIC");
        Map<String, Object> routeModifiers = new HashMap<>();
        if (!request.getMode().equals(TravelMode.WALK)) {
            requestBody.put("routingPreference", "TRAFFIC_AWARE");
            routeModifiers.put("avoidTolls", false);
            routeModifiers.put("avoidHighways", false);
            routeModifiers.put("avoidFerries", false);
            requestBody.put("routeModifiers", routeModifiers);
        }

        return requestBody;
    }

    private Map<String, Object> buildLocationMap(LatLng coordinates) {
        Map<String, Object> location = new HashMap<>();
        Map<String, Object> locationObj = new HashMap<>();
        Map<String, Object> latLng = new HashMap<>();

        latLng.put("latitude", coordinates.getLatitude());
        latLng.put("longitude", coordinates.getLongitude());
        locationObj.put("latLng", latLng);
        location.put("location", locationObj);

        return location;
    }

    private void saveToLocalDbAsync(List<LocationMarker> locationMarkers) {
        localMapService.saveLocationData(locationMarkers)
                .exceptionally(throwable -> {
                    log.warn("Failed to save location data to local DB", throwable);
                    return null;
                });
    }

    private <T> CompletableFuture<T> callGoogleMaps(Function<WebClient, Mono<T>> apiCall) {
        CompletableFuture<T> future = new CompletableFuture<>();

        try {
            apiCall.apply(webClient)
                    .doOnSuccess(future::complete)
                    .doOnError(error -> future.completeExceptionally(mapToServiceException(error)))
                    .onErrorMap(this::mapToServiceException)
                    .subscribe(result -> {
                    }, error -> {
                    });
        } catch (Exception e) {
            log.error("Failed to initiate Google Maps API call", e);
            future.completeExceptionally(new ServiceException("Google Maps API call failed", e));
        }

        return future;
    }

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