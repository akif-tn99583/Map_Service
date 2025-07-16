package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.service.TNMapService;
import com.technonext.map_service.util.TNMapConverter;
import com.technonext.network.TNMapSDK;
import com.technonext.network.data.ApiError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Slf4j
public class TNMapServiceImpl implements TNMapService {

    private final TNMapSDK sdk;
    private final LocalMapService localMapService;
    private final TNMapConverter tnMapConverter;

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request) {
        return callSdk(callback -> sdk.reversegeocode(request.getLat(), request.getLon(), callback))
                .thenApply(jsonResponse -> tnMapConverter.fromReverseGeocodeJson((String) jsonResponse, request.getLat(), request.getLon()))
                .thenApply(locationMarker -> {
                    localMapService.saveLocationData(List.of(locationMarker))
                            .exceptionally(throwable -> {
                                log.warn("Failed to save reverse geocode result to local DB", throwable);
                                return null;
                            });
                    return locationMarker;
                });
    }

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request) {
        return callSdk(callback -> sdk.geocode(request.getQuery(), request.getLanguage(), request.getLimit(), callback))
                .thenApply(jsonResponse -> tnMapConverter.fromGeocodeJson((String) jsonResponse))
                .thenApply(locationMarkers -> {
                    localMapService.saveLocationData(locationMarkers)
                            .exceptionally(throwable -> {
                                log.warn("Failed to save geocode results to local DB", throwable);
                                return null;
                            });

                    return locationMarkers;
                });
    }

    @Override
    public CompletableFuture<RouteResponseDto> getDirections(DirectionsRequest request) {
        return callSdk(callback ->
                sdk.getDistanceMatrixDetails(
                        request.getOrigin().getLatitude(),
                        request.getOrigin().getLongitude(),
                        request.getDestination().getLatitude(),
                        request.getDestination().getLongitude(),
                        request.getMode().name(),
                        callback
                ))
                .thenApply(jsonResponse -> tnMapConverter.fromDirectionsJson((String) jsonResponse, request));
    }

    private <T> CompletableFuture<T> callSdk(Consumer<TNMapSDK.ResponseCallback<T>> sdkMethod) {
        CompletableFuture<T> future = new CompletableFuture<>();

        try {
            sdkMethod.accept(new TNMapSDK.ResponseCallback<>() {
                @Override
                public void onSuccess(T response) {
                    log.debug("TNMap SDK response received");
                    future.complete(response);
                }

                @Override
                public void onError(ApiError error) {
                    log.warn("TNMap SDK error: {}", error.getMessage());
                    future.completeExceptionally(new ServiceException("TNMap service error: " + error.getMessage()));
                }
            });
        } catch (Exception e) {
            log.error("TNMap SDK invocation failed", e);
            future.completeExceptionally(new ServiceException("TNMap service failed", e));
        }

        return future;
    }
}