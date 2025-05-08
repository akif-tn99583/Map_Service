package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.BadRequestAlertException;
import com.technonext.map_service.exception.ProviderParsingException;
import com.technonext.map_service.exception.ProviderUnavailableException;
import com.technonext.map_service.model.dto.request.*;
import com.technonext.map_service.model.dto.response.*;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.service.TNMapsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Slf4j
@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

    private final TNMapsService tnMapsService;

    @Override
    public PlaceSearchResponse searchPlace(PlaceSearchRequest request) {
        log.info("Called searchPlace with request: {}", request);
        return PlaceSearchResponse.builder().build();
    }

    @Override
    public DirectionsResponse getDirections(DirectionsRequest request) {
        log.info("Called getDirections with request: {}", request);
        return DirectionsResponse.builder().build();
    }

    @Override
    public ReverseGeocodeResponse reverseGeocode(ReverseGeocodeRequest request) {
        log.info("Reverse geocode requested: {}", request);

        // 1. Check Redis (not shown)
//        Optional<ReverseGeocodeResponse> cached = cacheManager.getReverseGeocode(request);
//        if (cached.isPresent()) {
//            return cached.get();
//        }

        // 2. Try TNMaps
        Optional<ReverseGeocodeResponse> tnResult = tnMapsService.getReverseGeocode(request).join(); // You can `.get()` too
        if (tnResult.isPresent()) {
            return tnResult.get(); // optionally also cache this
        }

        // 3. Try GoogleMaps (if implemented)
//        Optional<ReverseGeocodeResponse> googleResult = googleMapsService.getReverseGeocode(request).join();
//        if (googleResult.isPresent()) {
//            return googleResult.get(); // optionally also cache this
//        }

        // 4. Return fallback response
        log.warn("No provider could reverse geocode: {}", request);
        return ReverseGeocodeResponse.builder()
                .formattedAddress("Unknown location")
                .build();
    }



    @Override
    public DistanceMatrixResponse getDistanceMatrix(DistanceMatrixRequest request) {
        log.info("Called getDistanceMatrix with request: {}", request);
        return DistanceMatrixResponse.builder().build();
    }

    @Override
    public TrafficDataResponse getTrafficData(TrafficDataRequest request) {
        log.info("Called getTrafficData with request: {}", request);
        return TrafficDataResponse.builder().build();
    }

    @Override
    public RoadRestrictionsResponse getRoadRestrictions(RoadRestrictionsRequest request) {
        log.info("Called getRoadRestrictions with request: {}", request);
        return RoadRestrictionsResponse.builder().build();
    }

    @Override
    public RouteOptimizationResponse optimizeRoute(RouteOptimizationRequest request) {
        log.info("Called optimizeRoute with request: {}", request);
        return RouteOptimizationResponse.builder().build();
    }

    @Override
    public GeoFenceResponse getGeoFence(GeoFenceRequest request) {
        log.info("Called getGeoFence with request: {}", request);
        return GeoFenceResponse.builder().build();
    }

    @Override
    public GeoFenceResponse updateGeoFence(GeoFenceUpdateRequest request) {
        log.info("Called updateGeoFence with request: {}", request);
        return GeoFenceResponse.builder().build();
    }

    @Override
    public RouteProfileResponse getRouteProfile(RouteProfileRequest request) {
        log.info("Called getRouteProfile with request: {}", request);
        return RouteProfileResponse.builder().build();
    }
}
