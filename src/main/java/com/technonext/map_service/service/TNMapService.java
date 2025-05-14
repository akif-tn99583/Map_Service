package com.technonext.map_service.service;

import com.technonext.network.data.model.distance.DistanceMatrixResponse;
import com.technonext.network.data.model.distanceMatrixDetails.DistanceMatrixDetailsResponse;
import com.technonext.network.data.model.geocode.GeocodeResponse;
import com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface TNMapService {
    CompletableFuture<ReverseGeocodeResponse> reverseGeocode(double lat, double lon, String language);
    CompletableFuture<GeocodeResponse> geocode(String query, String language, int limit);
    CompletableFuture<DistanceMatrixResponse> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode);
    CompletableFuture<DistanceMatrixDetailsResponse> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode);
}

