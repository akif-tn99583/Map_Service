package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.LocationMarker;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface LocalMapService {
    CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit);

    CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language);

    LocationMarker saveGeoCode(double lat, double lon, String language);
    List<LocationMarker> getSuggestedGeoCodeList(String query, String language, int limit);
}
