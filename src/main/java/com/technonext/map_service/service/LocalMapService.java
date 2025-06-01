package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.GeoCoding;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface LocalMapService {
    CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit);
    CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language);
    CompletableFuture<GeoCoding> saveLocationData(LocationMarker locationMarker);
    List<LocationMarker> getSuggestedGeoCodeList(String query, String language, int limit);
}
