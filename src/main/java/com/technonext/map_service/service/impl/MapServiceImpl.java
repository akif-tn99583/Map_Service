package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.dto.response.ApiResponse;
import com.technonext.map_service.service.GoogleMapService;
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
public class MapServiceImpl implements MapService {//Todo: move plain texts to constants file

    private final TNMapService tnMapService;

    private final GoogleMapService googleMapService;

    @Override
    public CompletableFuture<ApiResponse<?>> getReverseGeocode(double lat, double lon, String language) {
        // TODO: First try local database when implemented
        // Try to get data from local database

        // Then try TN Map SDK
        CompletableFuture<ApiResponse<?>> tnMapResult = wrapProviderResponse(
                tnMapService.reverseGeocode(lat, lon, language),
                response -> {
                    log.info("Successfully retrieved reverse geocode from TN Map SDK for lat={}, lon={}", lat, lon);
                    return ApiResponseUtil.success("Data retrieved from TN Maps", response);
                },
                ex -> {
                    log.warn("TN Map SDK failed for reverse geocoding lat={}, lon={}: {}", lat, lon, ex.getMessage());
                    // Don't return failure here, try the next provider instead
                    return null; // This will be ignored as we're handling errors in the next step
                }
        );

        // Handle the case where TN Map SDK fails
        return tnMapResult.thenCompose(result -> {
            if (result != null) {
                // TN Map SDK succeeded
                return CompletableFuture.completedFuture(result);
            }

            // TODO: Try Google Maps when implemented

            // If all providers failed or aren't implemented, return a failure response
            return CompletableFuture.completedFuture(
                    ApiResponseUtil.failure("Location information unavailable", null)
            );
        }).exceptionally(ex -> {
            log.error("Unexpected error in reverse geocode service", ex);
            return ApiResponseUtil.failure("An error occurred while processing your request", null);
        });
    }

    // Other methods follow the same pattern

    @Override
    public CompletableFuture<ApiResponse<?>> getGeocode(String query, String language, int limit) {
        // TODO: First try local database when implemented

        // Then try TN Map SDK
        CompletableFuture<ApiResponse<?>> tnMapResult = wrapProviderResponse(
                tnMapService.geocode(query, language, limit),
                response -> {
                    log.info("Successfully retrieved geocode from TN Map SDK for query={}", query);
                    return ApiResponseUtil.success("Data retrieved from TN Maps", response);
                },
                ex -> {
                    log.warn("TN Map SDK failed for geocoding query={}: {}", query, ex.getMessage());
                    // Don't return failure here, try the next provider instead
                    return null; // This will be ignored as we're handling errors in the next step
                }
        );

        // Handle the case where TN Map SDK fails
        return tnMapResult.thenCompose(result -> {
            if (result != null) {
                // TN Map SDK succeeded
                return CompletableFuture.completedFuture(result);
            }

            // TODO: Try Google Maps when implemented

            // If all providers failed or aren't implemented, return a failure response
            return CompletableFuture.completedFuture(
                    ApiResponseUtil.failure("Location information unavailable", null)
            );
        }).exceptionally(ex -> {
            log.error("Unexpected error in geocode service", ex);
            return ApiResponseUtil.failure("An error occurred while processing your request", null);
        });
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        // TODO: First try local database when implemented

        // Then try TN Map SDK
        CompletableFuture<ApiResponse<?>> tnMapResult = wrapProviderResponse(
                tnMapService.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode),
                response -> {
                    log.info("Successfully retrieved distance matrix from TN Map SDK for from=({},{}), to=({},{}), mode={}",
                            fromLat, fromLon, toLat, toLon, mode);
                    return ApiResponseUtil.success("Data retrieved from TN Maps", response);
                },
                ex -> {
                    log.warn("TN Map SDK failed for distance matrix from=({},{}), to=({},{}), mode={}: {}",
                            fromLat, fromLon, toLat, toLon, mode, ex.getMessage());
                    // Don't return failure here, try the next provider instead
                    return null; // This will be ignored as we're handling errors in the next step
                }
        );

        // Handle the case where TN Map SDK fails
        return tnMapResult.thenCompose(result -> {
            if (result != null) {
                // TN Map SDK succeeded
                return CompletableFuture.completedFuture(result);
            }

            // TODO: Try Google Maps when implemented

            // If all providers failed or aren't implemented, return a failure response
            return CompletableFuture.completedFuture(
                    ApiResponseUtil.failure("Distance information unavailable", null)
            );
        }).exceptionally(ex -> {
            log.error("Unexpected error in distance matrix service", ex);
            return ApiResponseUtil.failure("An error occurred while processing your request", null);
        });
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        // TODO: First try local database when implemented

        // Then try TN Map SDK
        CompletableFuture<ApiResponse<?>> tnMapResult = wrapProviderResponse(
                tnMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode),
                response -> {
                    log.info("Successfully retrieved distance matrix details from TN Map SDK for from=({},{}), to=({},{}), mode={}",
                            fromLat, fromLon, toLat, toLon, mode);
                    return ApiResponseUtil.success("Data retrieved from TN Maps", response);
                },
                ex -> {
                    log.warn("TN Map SDK failed for distance matrix details from=({},{}), to=({},{}), mode={}: {}",
                            fromLat, fromLon, toLat, toLon, mode, ex.getMessage());
                    // Don't return failure here, try the next provider instead
                    return null; // This will be ignored as we're handling errors in the next step
                }
        );

        // Handle the case where TN Map SDK fails
        return tnMapResult.thenCompose(result -> {
            if (result != null) {
                // TN Map SDK succeeded
                return CompletableFuture.completedFuture(result);
            }

            // TODO: Try Google Maps when implemented

            // If all providers failed or aren't implemented, return a failure response
            return CompletableFuture.completedFuture(
                    ApiResponseUtil.failure("Distance matrix details unavailable", null)
            );
        }).exceptionally(ex -> {
            log.error("Unexpected error in distance matrix details service", ex);
            return ApiResponseUtil.failure("An error occurred while processing your request", null);
        });
    }

    @Override
    public CompletableFuture<ApiResponse<?>> searchPlaces(String query, String language, int limit) {
        // TODO: First try local database when implemented
        // Local database implementation would go here

        // Try TN Map SDK (it will automatically fail with our dummy implementation)
        CompletableFuture<ApiResponse<?>> tnMapResult = wrapProviderResponse(
                tnMapService.searchPlaces(query, language, limit),
                response -> {
                    log.info("Successfully retrieved places from TN Map SDK for query={}", query);
                    return ApiResponseUtil.success("Data retrieved from TN Maps", response);
                },
                ex -> {
                    log.warn("TN Map SDK failed for places search query={}: {}", query, ex.getMessage());
                    // Don't return failure here, try the next provider instead
                    return null; // This will be ignored as we're handling errors in the next step
                }
        );

        // Handle the case where TN Map SDK fails
        return tnMapResult.thenCompose(result -> {
            if (result != null) {
                // TN Map SDK succeeded
                return CompletableFuture.completedFuture(result);
            }

            // Use Google Maps as fallback
            return googleMapService.searchPlaces(query, language, limit)
                    .handle((response, throwable) -> {
                        if (throwable != null) {
                            log.error("Google Maps failed for places search query={}: {}",
                                    query, throwable.getMessage());
                            return ApiResponseUtil.failure("Place search information unavailable", null);
                        } else {
                            log.info("Successfully retrieved places from Google Maps for query={}", query);
                            return ApiResponseUtil.success("Data retrieved from Google Maps", response);
                        }
                    });
        }).exceptionally(ex -> {
            log.error("Unexpected error in place search service", ex);
            return ApiResponseUtil.failure("An error occurred while processing your request", null);
        });
    }

    @Override
    public CompletableFuture<ApiResponse<?>> searchPlacesNearby(
            String query, double lat, double lon, int radius, String language, int limit) {
        // TODO: First try local database when implemented
        // Local database implementation would go here

        // Try TN Map SDK (it will automatically fail with our dummy implementation)
        CompletableFuture<ApiResponse<?>> tnMapResult = wrapProviderResponse(
                tnMapService.searchPlacesNearby(query, lat, lon, radius, language, limit),
                response -> {
                    log.info("Successfully retrieved nearby places from TN Map SDK for query={} near ({},{})",
                            query, lat, lon);
                    return ApiResponseUtil.success("Data retrieved from TN Maps", response);
                },
                ex -> {
                    log.warn("TN Map SDK failed for nearby places search query={} near ({},{}): {}",
                            query, lat, lon, ex.getMessage());
                    // Don't return failure here, try the next provider instead
                    return null; // This will be ignored as we're handling errors in the next step
                }
        );

        // Handle the case where TN Map SDK fails
        return tnMapResult.thenCompose(result -> {
            if (result != null) {
                // TN Map SDK succeeded
                return CompletableFuture.completedFuture(result);
            }

            // Use Google Maps as fallback
            return googleMapService.searchPlacesNearby(query, lat, lon, radius, language, limit)
                    .handle((response, throwable) -> {
                        if (throwable != null) {
                            log.error("Google Maps failed for nearby places search query={} near ({},{}): {}",
                                    query, lat, lon, throwable.getMessage());
                            return ApiResponseUtil.failure("Nearby place search information unavailable", null);
                        } else {
                            log.info("Successfully retrieved nearby places from Google Maps for query={} near ({},{})",
                                    query, lat, lon);
                            return ApiResponseUtil.success("Data retrieved from Google Maps", response);
                        }
                    });
        }).exceptionally(ex -> {
            log.error("Unexpected error in nearby place search service", ex);
            return ApiResponseUtil.failure("An error occurred while processing your request", null);
        });
    }


    // Helper method to handle type conversion
    private <T> CompletableFuture<ApiResponse<?>> wrapProviderResponse(
            CompletableFuture<T> providerFuture,
            Function<T, ApiResponse<T>> successHandler,
            Function<Throwable, ApiResponse<T>> errorHandler) {

        return providerFuture
                .thenApply(successHandler)
                .exceptionally(errorHandler)
                .thenApply(response -> response);
    }
}