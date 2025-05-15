package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.PlaceSearchResponse;
import com.technonext.network.data.model.geocode.GeocodeResponse;
import com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse;
import com.technonext.network.data.model.distance.DistanceMatrixResponse;
import com.technonext.network.data.model.distanceMatrixDetails.DistanceMatrixDetailsResponse;

import java.util.concurrent.CompletableFuture;

public interface TNMapService {
    CompletableFuture<ReverseGeocodeResponse> reverseGeocode(double lat, double lon, String language);
    CompletableFuture<GeocodeResponse> geocode(String query, String language, int limit);
    CompletableFuture<DistanceMatrixResponse> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode);
    CompletableFuture<DistanceMatrixDetailsResponse> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode);

    // Add the new methods for place search
    CompletableFuture<PlaceSearchResponse> searchPlaces(String query, String language, int limit);
    CompletableFuture<PlaceSearchResponse> searchPlacesNearby(String query, double lat, double lon, int radius, String language, int limit);
}