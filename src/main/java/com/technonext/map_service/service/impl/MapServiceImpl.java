package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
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
    public LocationMarker getReverseGeocode(ReverseGeocodeRequest request) {
        LocationMarker results = executeWithDualFallback(
                "Reverse geocode",
//                () -> CompletableFuture.failedFuture(new ServiceException("TN MAPS IS DOWN")),
                () -> tnMapService.reverseGeocode(request),
                () -> googleMapService.reverseGeocode(request),
                Objects::nonNull // Single result validation
        );

        // Cache the result for future use
        if (results != null) {
            localMapService.writeToLocalDbAsync(List.of(results));
        }

        return results;
    }

    @Override
    public List<LocationMarker> getGeocode(PlaceSearchRequest request) {
        List<LocationMarker> results = executeWithDualFallback(
                "Geocode",
//                () -> CompletableFuture.failedFuture(new ServiceException("TN MAPS IS DOWN")),
                () -> tnMapService.geocode(request),
                () -> googleMapService.geocode(request),
                res -> res != null && res.size() >= request.getLimit()
        );

        // Cache the results for future use
        if (results != null && !results.isEmpty()) {
            localMapService.writeToLocalDbAsync(results);
        }

        return results;
    }

    @Override
    public RouteResponseDto getDirections(DirectionsRequest request) {
        log.info("Getting directions using request object: origin=({}, {}), destination=({}, {}), mode={}, waypoints={}",
                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                request.getMode(), request.getWaypoints() != null ? request.getWaypoints().size() : 0);

        return executeWithDualFallback(
                "Directions",
//                () -> CompletableFuture.failedFuture(new ServiceException("TN MAPS IS DOWN")),
                () -> tnMapService.getDirections(request),
                () -> googleMapService.getDirections(request),
                result -> result != null && result.getRoutes() != null && !result.getRoutes().isEmpty()
        );
    }

    @Override
    public List<LocationMarker> getSuggestedLocations(SuggestedLocationsRequest request) {
        log.info("Getting suggested locations near lat={}, lon={} with limit={}", request.getLat(), request.getLon(), request.getLimit());
        return localMapService.getSuggestedLocations(request);
    }

    private <T> T executeWithDualFallback(String operationName,
                                          Supplier<CompletableFuture<T>> primaryCall,
                                          Supplier<CompletableFuture<T>> fallbackCall,
                                          Function<T, Boolean> resultValidator) {
        try {
            log.info("Starting operation: {}", operationName);

            CompletableFuture<T> future = primaryCall.get()
                    .handle((result, ex) -> {
                        if (ex == null && resultValidator.apply(result)) {
                            log.info("{} succeeded with primary service (TN Maps)", operationName);
                            return CompletableFuture.completedFuture(result);
                        } else {
                            if (ex == null) {
                                log.info("{} from primary service didn't meet requirements, trying fallback service (Google Maps)", operationName);
                            } else {
                                log.info("{} failed with primary service, trying fallback service (Google Maps)", operationName);
                            }
                            return fallbackCall.get();
                        }
                    })
                    .thenCompose(fallbackFuture -> fallbackFuture)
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