package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.ApiResponse;
import java.util.concurrent.CompletableFuture;

/**
 * Main map service interface with generic response types
 */
public interface MapService {
    CompletableFuture<ApiResponse<?>> getReverseGeocode(double lat, double lon, String language);
    CompletableFuture<ApiResponse<?>> getGeocode(String query, String language, int limit);
    CompletableFuture<ApiResponse<?>> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode);
    CompletableFuture<ApiResponse<?>> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode);
    CompletableFuture<ApiResponse<?>> searchPlaces(String query, String language, int limit);
    CompletableFuture<ApiResponse<?>> searchPlacesNearby(String query, double lat, double lon, int radius, String language, int limit);
}