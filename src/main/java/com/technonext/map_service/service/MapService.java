package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.ApiResponse;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteDto;

import java.util.List;

/**
 * Main map service interface with generic response types
 */
public interface MapService {
    ApiResponse<LocationMarker> getReverseGeocode(double lat, double lon, String language);
    ApiResponse<List<LocationMarker>> getGeocode(String query, String language, int limit);
//    CompletableFuture<ApiResponse<?>> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode);
    ApiResponse<List<RouteDto>> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode);
}