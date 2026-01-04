package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.response.RouteResponseDto;

public interface CacheService {
    RouteResponseDto getDirections(DirectionsRequest request);

    void saveDirections(DirectionsRequest request, RouteResponseDto responseDto);
}
