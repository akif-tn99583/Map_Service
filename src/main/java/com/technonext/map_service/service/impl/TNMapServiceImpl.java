package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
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
    public CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language) {
        return callSdk(callback -> sdk.reversegeocode(lat, lon, callback))
                .thenApply(o -> {
                    tnMapConverter.fromReverseGeocodeJson(o);
                });
    }

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit) {
        return callSdk(callback -> sdk.geocode(query, language, limit, callback))
                .thenApply(tnMapConverter::fromGeocodeJson);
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
                .thenApply(jsonResponse -> tnMapConverter.fromDirectionsJson(
                        jsonResponse,
                        request.getOrigin(),
                        request.getDestination()
                ));
    }

    private <T> CompletableFuture<T> callSdk(Consumer<TNMapSDK.ResponseCallback<T>> sdkMethod) {
        CompletableFuture<T> future = new CompletableFuture<>();

        try {
            sdkMethod.accept(new TNMapSDK.ResponseCallback<>() {
                @Override
                public void onSuccess(T response) {
                    log.info("TNMap SDK response received");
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