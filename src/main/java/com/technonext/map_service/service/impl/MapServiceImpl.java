package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.dto.response.ApiResponse;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.service.TNMapService;
import com.technonext.map_service.util.ApiResponseUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapServiceImpl implements MapService {

    private final TNMapService tnMapService;

    @Override
    public CompletableFuture<ApiResponse<?>> getReverseGeocode(double lat, double lon, String language) {
        return wrapProviderResponse(
                tnMapService.reverseGeocode(lat, lon, language),
                response -> {
                    log.info("Successfully retrieved reverse geocode from TN Map SDK for lat={}, lon={}", lat, lon);
                    return ApiResponseUtil.success("Data retrieved from TN Maps", response);
                },
                ex -> {
                    log.warn("TN Map SDK failed for reverse geocoding lat={}, lon={}: {}", lat, lon, ex.getMessage());
                    return ApiResponseUtil.failure("Location information unavailable", null);
                }
        );
    }

    // Helper method to handle type conversion
    private <T> CompletableFuture<ApiResponse<?>> wrapProviderResponse(
            CompletableFuture<T> providerFuture,
            Function<T, ApiResponse<T>> successHandler,
            Function<Throwable, ApiResponse<T>> errorHandler) {

        return providerFuture
                .thenApply(successHandler)
                .exceptionally(errorHandler)
                .thenApply(response -> (ApiResponse<?>) response);
    }

    // Other methods follow the same pattern
    @Override
    public CompletableFuture<ApiResponse<?>> getGeocode(String query, String language, int limit) {
        // Will implement after confirming first method
        return CompletableFuture.completedFuture(
                (ApiResponse<?>) ApiResponseUtil.failure("Method not implemented yet", null)
        );
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        return null;
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        return null;
    }

    // Similar implementations for other methods...
}