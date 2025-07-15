package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface TNMapService {
    CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request);
    CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request);
    CompletableFuture<RouteResponseDto> getDirections(DirectionsRequest request);
}