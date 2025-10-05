package com.technonext.map_service.service;

import com.technonext.map_service.exception.MapException;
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

    LocationMarker getReverseGeocode(ReverseGeocodeRequest request) throws MapException;
    List<LocationMarker> getGeocode(PlaceSearchRequest request) throws MapException;
    RouteResponseDto getDirections(DirectionsRequest request) throws MapException;
    List<LocationMarker> getSuggestedLocations(SuggestedLocationsRequest request) throws MapException;
}