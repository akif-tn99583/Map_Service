package com.technonext.map_service.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.model.dto.response.ApiResponse;
import com.technonext.map_service.service.GoogleMapService;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.service.TNMapService;
import com.technonext.map_service.util.AddressProcessor;
import com.technonext.map_service.util.ApiResponseUtil;
import com.technonext.map_service.util.GoogleMapConverter;
import com.technonext.map_service.util.TNMapConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapServiceImpl implements MapService {

    private final TNMapService tnMapService;
    private final GoogleMapService googleMapService;

    private final TNMapConverter tnMapConverter;
    private final GoogleMapConverter googleMapConverter;

    @Override
    public CompletableFuture<ApiResponse<?>> getReverseGeocode(double lat, double lon, String language) {
        return tryChain(
                () -> tnMapService.reverseGeocode(lat, lon, language)
                        .thenApply(tnMapConverter::fromReverseGeocode),
                () -> googleMapService.reverseGeocode(lat, lon, language)
                        .thenApply(googleMapConverter::fromReverseGeocode),
                "reverse geocode", lat, lon);
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getGeocode(String query, String language, int limit) {
        return tryChain(
                () -> tnMapService.geocode(query, language, limit)
                        .thenApply(tnMapConverter::fromGeocode),
                () -> googleMapService.geocode(query, language, limit)
                        .thenApply(googleMapConverter::fromGeocode),
                "geocode", query);
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        // TODO: First try local database when implemented

        return tryChain(
                () -> tnMapService.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode),
                () -> googleMapService.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode),
                "distance matrix", fromLat, fromLon, toLat, toLon);
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        // TODO: First try local database when implemented

        return tryChain(
                () -> tnMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode),
                () -> googleMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode),
                "distance matrix details", fromLat, fromLon, toLat, toLon);
    }

    /**
     * Helper method to attempt TN Map Service, fallback to Google Map Service.
     * Logs success and failure and wraps responses using ApiResponseUtil.
     *
     * @param tnMapCall supplier for TN Map service call
     * @param googleMapCall supplier for Google Maps service call
     * @param operationName descriptive name of the operation for logging
     * @param params optional parameters for logging context
     * @return CompletableFuture with ApiResponse result
     */
    private CompletableFuture<ApiResponse<?>> tryChain(
            java.util.function.Supplier<CompletableFuture<?>> tnMapCall,
            java.util.function.Supplier<CompletableFuture<?>> googleMapCall,
            String operationName,
            Object... params) {

        CompletableFuture<?> tnFuture = tnMapCall.get();

        return tnFuture.handle((response, throwable) -> {
            if (throwable == null && response != null) {
                log.info("Successfully retrieved {} data from TN Map SDK for params={}  with response {}", operationName, params, response);
                return ApiResponseUtil.success("Data retrieved from TN Maps", response);
            } else {
                if (throwable != null) {
                    log.warn("TN Map SDK failed for {} with params={} : {}", operationName, params, throwable.getMessage());
                } else {
                    log.warn("TN Map SDK returned null for {} with params={}", operationName, params);
                }
                return null;
            }
        }).thenCompose(tnResponse -> {
            if (tnResponse != null) {
                return CompletableFuture.completedFuture((ApiResponse<?>) tnResponse);
            }

            return googleMapCall.get().handle((response, throwable) -> {
                if (throwable != null || response == null) {
                    log.error("Google Maps failed for {} with params={} : {}", operationName, params,
                            throwable != null ? throwable.getMessage() : "null response");
                    return ApiResponseUtil.failure(operationName + " information unavailable", null);
                }
                log.info("Successfully retrieved {} data from Google Maps for params={}", operationName, params);
                return ApiResponseUtil.success("Data retrieved from Google Maps", response);
            });
        }).exceptionally(ex -> {
            log.error("Unexpected error in {} service for params={}", operationName, params, ex);
            return ApiResponseUtil.failure("An error occurred while processing your request", null);
        });
    }
}