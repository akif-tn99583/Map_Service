package com.technonext.map_service.service.impl;

import com.technonext.map_service.common.constant.CacheConstants;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.model.enums.TravelMode;
import com.technonext.map_service.service.CacheService;
import com.technonext.map_service.service.H3Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CacheServiceImpl implements CacheService {
    private CacheManager cacheManager;
    private final H3Service h3Service;

    public RouteResponseDto getDirections(DirectionsRequest request) {
        Cache cache = cacheManager.getCache(CacheConstants.DIRECTIONS);
        if (cache == null) {
            return null;
        }

        return cache.get(getDirectionsKey(request), RouteResponseDto.class);
    }

    public void saveDirections(DirectionsRequest request, RouteResponseDto responseDto) {
        Cache cache = cacheManager.getCache(CacheConstants.DIRECTIONS);
        if (cache != null) {
            cache.put(getDirectionsKey(request), responseDto);
        }
    }

    private String getDirectionsKey(DirectionsRequest request) {
        return getDirectionsKey(request.getOrigin(), request.getDestination(), request.getMode());
    }

    private String getDirectionsKey(LatLng origin, LatLng destination, TravelMode travelMode) {
        var originIndex = h3Service.getCellIndexFromLatLon(origin.getLatitude(), origin.getLongitude(),
                CacheConstants.CACHE_H3_RESOLUTION);
        var destinationIndex = h3Service.getCellIndexFromLatLon(destination.getLatitude(), destination.getLongitude(),
                CacheConstants.CACHE_H3_RESOLUTION);
        return originIndex + "-" + destinationIndex + "-" + travelMode.getTnMapsValue();
    }
}
