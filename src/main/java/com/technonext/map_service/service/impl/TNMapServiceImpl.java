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
    private final LocalMapService localMapService;

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language) {
        CompletableFuture<ReverseGeocodeResponse> future = callSdk(callback -> sdk.reversegeocode(lat, lon, language, callback));
        return future.thenApply(tnMapConverter::fromReverseGeocode)
                .thenApply(locationMarker -> {
                    // Save to local DB asynchronously without blocking the response
                    localMapService.saveLocationData(List.of(locationMarker))
                            .exceptionally(throwable -> {
                                log.warn("Failed to save reverse geocode result to local DB", throwable);
                                return null; // Don't fail the main flow
                            });

                    return locationMarker; // Return the original data unchanged
                });
    }

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit) {
        CompletableFuture<GeocodeResponse> future = callSdk(callback -> sdk.geocode(query, language, limit, callback));
        return future.thenApply(tnMapConverter::fromGeocode)
                .thenApply(locationMarkers -> {
                    // Save to local DB asynchronously without blocking the response
                    localMapService.saveLocationData(locationMarkers)
                            .exceptionally(throwable -> {
                                log.warn("Failed to save geocode results to local DB", throwable);
                                return null; // Don't fail the main flow
                            });

                    return locationMarkers; // Return the original data unchanged
                });
    }



    @Override
    public CompletableFuture<RouteResponseDto> getDirections(DirectionsRequest request) {
        // Always force fallback to Google Maps for distance matrix details
        CompletableFuture<RouteResponseDto> future = new CompletableFuture<>();
        future.completeExceptionally(new ServiceException("TNMap distance matrix details disabled - using Google fallback"));
        return future;
    }

    //Todo: Uncomment this method if TN Maps supports directions in the future
//    @Override
//    public CompletableFuture<RouteResponseDto> getDirections(DirectionsRequest request) {
//        log.info("TN Maps: Processing directions request from ({}, {}) to ({}, {}), mode: {}",
//                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
//                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
//                request.getMode());
//
//        // TN Maps doesn't support waypoints, so we log a warning if they exist
//        if (request.getWaypoints() != null && !request.getWaypoints().isEmpty()) {
//            log.warn("TN Maps does not support waypoints, ignoring {} waypoints", request.getWaypoints().size());
//        }
//
//        // Deconstruct request object for SDK call
//        double fromLat = request.getOrigin().getLatitude();
//        double fromLon = request.getOrigin().getLongitude();
//        double toLat = request.getDestination().getLatitude();
//        double toLon = request.getDestination().getLongitude();
//        String mode = request.getMode().name();
//
//        CompletableFuture<DistanceMatrixDetailsResponse> future = callSdk(callback -> sdk.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode, callback));
//        return future.thenApply(distanceMatrixDetailsResponse -> tnMapConverter.fromDistanceMatrixDetails(distanceMatrixDetailsResponse,
//                LatLng.builder()
//                        .latitude(fromLat)
//                        .longitude(fromLon)
//                        .build(),
//                LatLng.builder()
//                        .latitude(toLat)
//                        .longitude(toLon)
//                        .build()));
//
//    }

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