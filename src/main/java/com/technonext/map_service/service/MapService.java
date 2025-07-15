package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;

import java.util.List;

/**
 * Main map service interface with consistent DTO-based methods
 */
public interface MapService {

    LocationMarker getReverseGeocode(ReverseGeocodeRequest request);
    List<LocationMarker> getGeocode(PlaceSearchRequest request);
    RouteResponseDto getDirections(DirectionsRequest request);
    List<LocationMarker> getSuggestedLocations(SuggestedLocationsRequest request);
}