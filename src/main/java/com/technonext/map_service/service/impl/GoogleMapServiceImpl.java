package com.technonext.map_service.service.impl;

import com.google.maps.GeoApiContext;
import com.google.maps.PlacesApi;
import com.google.maps.model.LatLng;
import com.google.maps.model.PlacesSearchResponse;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.response.PlaceSearchResponse;
import com.technonext.map_service.service.GoogleMapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleMapServiceImpl implements GoogleMapService {

    private final GeoApiContext geoApiContext;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    @Override
    public CompletableFuture<PlaceSearchResponse> searchPlaces(String query, String language, int limit) {
        log.debug("Initiating place search: query={}, language={}, limit={}", query, language, limit);
        return executeAsync(() -> {
            var request = PlacesApi.textSearchQuery(geoApiContext, query);
            if (isNotBlank(language)) request.language(language);
            return toSimplifiedResponse(request.await(), limit);
        });
    }

    @Override
    public CompletableFuture<PlaceSearchResponse> searchPlacesNearby(
            String query, double lat, double lon, int radius, String language, int limit) {
        log.debug("Nearby search: query={}, lat={}, lon={}, radius={}, language={}, limit={}",
                query, lat, lon, radius, language, limit);

        return executeAsync(() -> {
            var request = PlacesApi.nearbySearchQuery(geoApiContext, new LatLng(lat, lon));
            if (radius > 0) request.radius(radius);
            if (isNotBlank(query)) request.keyword(query);
            if (isNotBlank(language)) request.language(language);
            return toSimplifiedResponse(request.await(), limit);
        });
    }

    private <T> CompletableFuture<T> executeAsync(Callable<T> task) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return task.call();
            } catch (Exception e) {
                log.error("Google Maps API error", e);
                throw new ServiceException("Google Maps API error: " + e.getMessage(), e);
            }
        }, executor);
    }

    private PlaceSearchResponse toSimplifiedResponse(PlacesSearchResponse response, int limit) {
        if (response == null || response.results == null) {
            return PlaceSearchResponse.builder().places(List.of()).build();
        }

        List<PlaceSearchResponse.Place> places = Arrays.stream(response.results)
                .limit(limit > 0 ? limit : Long.MAX_VALUE)
                .map(result -> PlaceSearchResponse.Place.builder()
                        .placeId(result.placeId)
                        .name(result.name)
                        .lat(Optional.ofNullable(result.geometry)
                                .map(g -> g.location.lat)
                                .orElse(0.0))
                        .lng(Optional.ofNullable(result.geometry)
                                .map(g -> g.location.lng)
                                .orElse(0.0))
                        .build())
                .collect(Collectors.toList());

        log.debug("Mapped {} results", places.size());
        return PlaceSearchResponse.builder().places(places).build();
    }

    private boolean isNotBlank(String str) {
        return str != null && !str.isBlank();
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down executor");
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) executor.shutdownNow();
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
}
