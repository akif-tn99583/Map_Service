package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.kafka.data.PlaceData;
import com.technonext.map_service.model.params.PlaceSearchParams;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface PlaceService {
    CompletableFuture<List<LocationMarker>> geocode(PlaceSearchParams params);

    List<LocationMarker> searchPlaces(PlaceSearchParams params);

    CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request);

    LocationMarker getPlaceByLocation(ReverseGeocodeRequest request);

    void savePlaces(List<PlaceData> placesToSave);
}
