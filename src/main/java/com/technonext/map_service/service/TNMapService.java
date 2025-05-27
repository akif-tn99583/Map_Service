package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.network.data.model.distance.DistanceMatrixResponse;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface TNMapService {
    CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language);
    CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit);
    CompletableFuture<DistanceMatrixResponse> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode);
    CompletableFuture<RouteResponseDto> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode);
}