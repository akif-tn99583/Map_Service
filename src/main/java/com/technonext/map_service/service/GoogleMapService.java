package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface GoogleMapService {

    CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit);

    CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language);

    CompletableFuture<RouteResponseDto> getDirections(double fromLat, double fromLon, double toLat, double toLon, String mode, List<LatLng> waypoints);
}