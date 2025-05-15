package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.PlaceSearchResponse;
import com.technonext.map_service.model.googleDtos.GoogleMapDtos;

import java.util.concurrent.CompletableFuture;

/**
 * Interface for Google Maps service with custom DTOs
 */
public interface GoogleMapService {
    /**
     * Reverse geocode a location using Google Maps
     */
    CompletableFuture<com.technonext.map_service.model.googleDtos.GoogleMapDtos.GeocodingResponse> reverseGeocode(double lat, double lon, String language);

    /**
     * Geocode a query string using Google Maps
     */
    CompletableFuture<com.technonext.map_service.model.googleDtos.GoogleMapDtos.GeocodingResponse> geocode(String query, String language, int limit);

    /**
     * Get distance matrix between two points using Google Maps
     */
    CompletableFuture<com.technonext.map_service.model.googleDtos.GoogleMapDtos.DistanceResponse> getDistanceMatrix(
            double fromLat, double fromLon, double toLat, double toLon, String mode);

    /**
     * Get detailed distance matrix between two points using Google Maps
     */
    CompletableFuture<com.technonext.map_service.model.googleDtos.GoogleMapDtos.DirectionsResponse> getDistanceMatrixDetails(
            double fromLat, double fromLon, double toLat, double toLon, String mode);

    /**
     * Search for places using text query
     */
    CompletableFuture<PlaceSearchResponse> searchPlaces(String query, String language, int limit);

    /**
     * Search for places using text query with location bias
     */
    CompletableFuture<PlaceSearchResponse> searchPlacesNearby(
            String query, double lat, double lon, int radius, String language, int limit);
}