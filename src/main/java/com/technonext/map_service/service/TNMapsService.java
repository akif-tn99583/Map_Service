package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.ReverseGeocodeResponse;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface TNMapsService {
    CompletableFuture<Optional<ReverseGeocodeResponse>> getReverseGeocode(ReverseGeocodeRequest request);
}
