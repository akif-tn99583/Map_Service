package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;

import java.util.List;

public interface PlaceService {
    List<LocationMarker> searchPlaces(PlaceSearchRequest request);

    LocationMarker getPlaceByLocation(ReverseGeocodeRequest request);
}
