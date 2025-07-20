package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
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
        LocationMarker result = executeWithTripleFallback(
                "Reverse geocode",
                () -> localMapService.reverseGeocode(request),
                () -> tnMapService.reverseGeocode(request),
                () -> googleMapService.reverseGeocode(request),
                Objects::nonNull // Single result validation
        );

        // Cache the result if it came from external services (not local)
        if (result != null) {
            cacheLocationData(List.of(result));
        }

        return result;
    }

    @Override
    public List<LocationMarker> getGeocode(PlaceSearchRequest request) {
        List<LocationMarker> results = executeWithTripleFallback(
                "Geocode",
                () -> localMapService.geocode(request),
                () -> tnMapService.geocode(request),
                () -> googleMapService.geocode(request),
                res -> res != null && res.size() >= request.getLimit()
        );

        // Cache the results if they came from external services (not local)
        if (results != null && !results.isEmpty()) {
            cacheLocationData(results);
        }

        return results;
    }

    @Override
    public RouteResponseDto getDirections(DirectionsRequest request) {
        log.info("Getting directions using request object: origin=({}, {}), destination=({}, {}), mode={}, waypoints={}",
                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                request.getMode(), request.getWaypoints() != null ? request.getWaypoints().size() : 0);

        return executeWithTripleFallback(
                "Directions",
                () -> CompletableFuture.failedFuture(new ServiceException("Local DB does not support routing", null)),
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

    private <T> T executeWithTripleFallback(String operationName,
                                            Supplier<CompletableFuture<T>> localCall,
                                            Supplier<CompletableFuture<T>> tnMapCall,
                                            Supplier<CompletableFuture<T>> googleMapCall,
                                            Function<T, Boolean> resultValidator) {
        try {
            log.info("Starting operation: {}", operationName);

            CompletableFuture<T> future = localCall.get()
                    .handle((result, ex) -> {
                        if (ex == null && resultValidator.apply(result)) {
                            log.info("{} succeeded with local DB", operationName);
                            return CompletableFuture.completedFuture(result);
                        } else {
                            if (ex == null) {
                                log.info("{} from local DB didn't meet requirements, trying TN Maps", operationName);
                            } else {
                                log.info("{} failed with local DB, trying TN Maps", operationName);
                            }

                            return tnMapCall.get()
                                    .handle((tnResult, tnEx) -> {
                                        if (tnEx == null && resultValidator.apply(tnResult)) {
                                            log.info("{} succeeded with TN Maps", operationName);
                                            return CompletableFuture.completedFuture(tnResult);
                                        } else {
                                            if (tnEx == null) {
                                                log.warn("{} from TN Maps didn't meet requirements (insufficient results), falling back to Google", operationName);
                                            } else {
                                                log.warn("{} failed with TN Maps, falling back to Google", operationName);
                                            }
                                            return googleMapCall.get();
                                        }
                                    })
                                    .thenCompose(googleFuture -> googleFuture);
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

    private void cacheLocationData(List<LocationMarker> locationMarkers) {
        try {
            localMapService.saveLocationData(locationMarkers)
                    .whenComplete((saved, ex) -> {
                        if (ex != null) {
                            log.warn("Failed to cache location data: {}", ex.getMessage());
                        } else {
                            log.debug("Successfully cached {} location markers", saved.size());
                        }
                    });
        } catch (Exception e) {
            log.warn("Error while caching location data: {}", e.getMessage());
        }
    }
}