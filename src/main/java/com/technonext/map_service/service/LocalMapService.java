package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.LocationMarker;

import java.util.List;

public interface LocalMapService {
    void writeToLocalDbAsync(List<LocationMarker> locationMarkers);
}