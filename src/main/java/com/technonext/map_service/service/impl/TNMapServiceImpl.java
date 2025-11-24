package com.technonext.map_service.service.impl;

import com.technonext.map_service.configs.mapProviderConfig.MapProviderConfig;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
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
    private final TNMapConverter tnMapConverter;
    private final MapProviderConfig config;

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request) {
        if (!config.getTnMaps().isReverseGeocode()) {
            log.info("TN Maps is disabled for reverse-geocode");
            return CompletableFuture.failedFuture(new ServiceException("TN Maps disabled"));
        }

        return callSdk(callback ->
                sdk.reverseV2(tnMapConverter.convertToReverseGeocodeRequest(request), callback))
                .thenApply(jsonResponse -> tnMapConverter.fromReverseGeocodeJson(jsonResponse, request.getLat(), request.getLon()));
    }

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request) {
        if (!config.getTnMaps().isGeocode()) {
            log.info("TN Maps is disabled for geocode");
            return CompletableFuture.failedFuture(new ServiceException("TN Maps disabled"));
        }

        return callSdk(callback ->
                sdk.searchByRadius(tnMapConverter.convertToSearchByRadiusRequest(request), callback))
                .thenApply(tnMapConverter::fromGeocodeJson);
    }

    @Override
    public CompletableFuture<RouteResponseDto> getDirections(DirectionsRequest request) {
        if (!config.getTnMaps().isDirections()) {
            log.info("TN Maps is disabled for directions");
            return CompletableFuture.failedFuture(new ServiceException("TN Maps disabled"));
        }

        return callSdk(callback ->
                sdk.multiStopPoints(tnMapConverter.convertToMultiStopPointsRequest(request), callback))
                .thenApply(jsonResponse -> tnMapConverter.fromDirectionsJson(jsonResponse, request));
    }

    private CompletableFuture<String> callSdk(Consumer<TNMapSDK.ResponseCallback<String>> sdkMethod) {
        CompletableFuture<String> future = new CompletableFuture<>();

        try {
            sdkMethod.accept(new TNMapSDK.ResponseCallback<>() {
                @Override
                public void onSuccess(String response) {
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