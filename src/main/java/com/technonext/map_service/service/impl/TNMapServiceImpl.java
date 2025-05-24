package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteDto;
import com.technonext.map_service.service.TNMapService;
import com.technonext.map_service.util.TNMapConverter;
import com.technonext.network.TNMapSDK;
import com.technonext.network.data.ApiError;
import com.technonext.network.data.model.distance.DistanceMatrixResponse;
import com.technonext.network.data.model.distanceMatrixDetails.DistanceMatrixDetailsResponse;
import com.technonext.network.data.model.geocode.GeocodeResponse;
import com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse;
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

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language) {
        CompletableFuture<ReverseGeocodeResponse> future = callSdk(callback -> sdk.reversegeocode(lat, lon, language, callback));
        return future.thenApply(tnMapConverter::fromReverseGeocode);
    }

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit) {
        CompletableFuture<GeocodeResponse> future = callSdk(callback -> sdk.geocode(query, language, limit, callback));
        return future.thenApply(tnMapConverter::fromGeocode);
    }

    @Override
    public CompletableFuture<DistanceMatrixResponse> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        return callSdk(callback -> sdk.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode, callback));
    }

    @Override
    public CompletableFuture<List<RouteDto>> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        CompletableFuture<DistanceMatrixDetailsResponse> future = callSdk(callback -> sdk.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode, callback));
        return future.thenApply(tnMapConverter::fromDistanceMatrixDetails);
    }

    private <T> CompletableFuture<T> callSdk(Consumer<TNMapSDK.ResponseCallback<T>> sdkMethod) {
        CompletableFuture<T> future = new CompletableFuture<>();

        try {
            sdkMethod.accept(new TNMapSDK.ResponseCallback<>() {
                @Override
                public void onSuccess(T response) {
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