package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.PlaceSearchResponse;

import java.util.concurrent.CompletableFuture;

public interface GoogleMapService {
    CompletableFuture<PlaceSearchResponse> searchPlaces(String query, String language, int limit);
    CompletableFuture<PlaceSearchResponse> searchPlacesNearby(String query, double lat, double lon, int radius, String language, int limit);
}