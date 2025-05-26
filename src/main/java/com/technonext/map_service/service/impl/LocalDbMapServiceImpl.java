package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.repository.GeoCodingRepository;
import com.technonext.map_service.service.LocalMapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocalDbMapServiceImpl implements LocalMapService {

    private final GeoCodingRepository geoCodingRepository;


    @Override
    public CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit) {
        return null;
    }

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language) {
        return null;
    }

    @Override
    public LocationMarker saveGeoCode(double lat, double lon, String language) {
        return null;
    }

    @Override
    public List<LocationMarker> getSuggestedGeoCodeList(String query, String language, int limit) {
        return List.of();
    }
}