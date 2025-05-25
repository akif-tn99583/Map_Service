package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteDto;

import java.util.List;

/**
 * Main map service interface with generic response types
 */
public interface MapService {
    LocationMarker getReverseGeocode(double lat, double lon, String language);
    List<LocationMarker> getGeocode(String query, String language, int limit);
//    CompletableFuture<ApiResponse<?>> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode);
    List<RouteDto> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode);
}