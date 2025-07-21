package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.GeoCoding;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface LocalMapService {
    CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request);
    CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request);
    CompletableFuture<List<GeoCoding>> saveLocationData(List<LocationMarker> locationMarker);
    List<LocationMarker> getSuggestedLocations(SuggestedLocationsRequest request);
    CompletableFuture<Void> writeToLocalDbAsync(List<LocationMarker> locationMarkers);
}