package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.service.GoogleMapService;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.service.TNMapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapServiceImpl implements MapService {

    private final GoogleMapService googleMapService;
    private final TNMapService tnMapService;
    private final LocalMapService localMapService;

    private static final int TIMEOUT_SECONDS = 30;

    @Override
    public LocationMarker getReverseGeocode(double lat, double lon, String language) {
        return executeWithFallback(
                "Reverse geocode",
                () -> localMapService.reverseGeocode(lat,lon, language),
                () -> tnMapService.reverseGeocode(lat, lon, language),
                () -> googleMapService.reverseGeocode(lat, lon, language)
        );
    }

    @Override
    public List<LocationMarker> getGeocode(String query, String language, int limit) {
        return executeWithFallback(
                "Geocode",
                () -> localMapService.geocode(query, language, limit),
                () -> tnMapService.geocode(query, language, limit),
                () -> googleMapService.geocode(query, language, limit)
        );
    }

    @Override
    public RouteResponseDto getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        return executeWithFallback(
                "Distance matrix details",
                () -> CompletableFuture.failedFuture(new RuntimeException("Local DB not available")),
                () -> tnMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode),
                () -> googleMapService.getDirections(fromLat, fromLon, toLat, toLon, mode)
        );
    }

    private <T> T executeWithFallback(String operationName,
                                      Supplier<CompletableFuture<T>> localDbCall,
                                      Supplier<CompletableFuture<T>> tnMapCall,
                                      Supplier<CompletableFuture<T>> googleMapCall) {
        try {
            log.info("Starting operation: {}", operationName);

            CompletableFuture<T> future = localDbCall.get()
                    .handle((localResult, localEx) -> {
                        if (localEx == null) {
                            log.info("{} succeeded via local DB", operationName);
                            return CompletableFuture.completedFuture(localResult);
                        } else {
                            log.warn("{} local DB failed, trying TNMap: {}", operationName, localEx.getMessage());
                            return tnMapCall.get()
                                    .handle((tnResult, tnEx) -> {
                                        if (tnEx == null) {
                                            log.info("{} succeeded via TNMap", operationName);
                                            return CompletableFuture.completedFuture(tnResult);
                                        } else {
                                            log.warn("{} TNMap failed, trying GoogleMap: {}", operationName, tnEx.getMessage());
                                            return googleMapCall.get();
                                        }
                                    }).thenCompose(f -> f);
                        }
                    }).thenCompose(f -> f)
                    .orTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            T result = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            log.info("{} succeeded", operationName);
            return result;

        } catch (Exception e) {
            log.error("{} failed: {}", operationName, e.getMessage(), e);
            throw new ServiceException(operationName + " failed: " + e.getMessage(), null);
        }
    }

}
