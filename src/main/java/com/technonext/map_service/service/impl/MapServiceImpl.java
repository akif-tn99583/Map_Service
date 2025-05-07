package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.dto.request.*;
import com.technonext.map_service.model.dto.response.*;
import com.technonext.map_service.service.MapService;
import com.technonext.network.TNMapSDK;
import com.technonext.network.data.ApiError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Slf4j
@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

    private final TNMapSDK tnMapSDK;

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
        log.info("Called reverseGeocode with request: {}", request);

        CompletableFuture<ReverseGeocodeResponse> future = new CompletableFuture<>();

        tnMapSDK.reversegeocode(request.getLat(), request.getLon(), request.getLanguage(), new TNMapSDK.ResponseCallback<com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse>() {
            @Override
            public void onSuccess(com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse sdkResponse) {
                // Mapping logic
                com.technonext.network.data.model.reversGeocode.Data data = sdkResponse.getData();
                com.technonext.network.data.model.reversGeocode.Address sdkAddress = data.getAddress();

                ReverseGeocodeResponse response = ReverseGeocodeResponse.builder()
                        .formattedAddress(data.getDisplayName())
                        .street(sdkAddress.getRoad())
                        .city(sdkAddress.getCity())
                        .state(sdkAddress.getState())
                        .country(sdkAddress.getCountry())
                        .postalCode(sdkAddress.getPostcode())
                        .build();

                future.complete(response);
            }

            @Override
            public void onError(ApiError error) {
                future.completeExceptionally(new RuntimeException("SDK Error: " + error.getMessage()));
            }
        });

        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Reverse geocoding failed: " + e.getMessage(), e);
        }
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
