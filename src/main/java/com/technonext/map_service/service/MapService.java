package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;

import java.util.List;

/**
 * Main map service interface with generic response types
 */
public interface MapService {
    LocationMarker getReverseGeocode(double lat, double lon, String language);
    List<LocationMarker> getGeocode(String query, String language, int limit);
    RouteResponseDto getDirections(DirectionsRequest request);
    List<LocationMarker> getSuggestedLocations(String query, String language, int limit);
}