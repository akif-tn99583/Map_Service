package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.WaypointWithOrder;
import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.service.GoogleMapService;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.service.TNMapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;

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
        return executeWithTripleFallback(
                "Reverse geocode",
                () -> localMapService.reverseGeocode(lat, lon, language),
                () -> tnMapService.reverseGeocode(lat, lon, language),
                () -> googleMapService.reverseGeocode(lat, lon, language)
        );
    }

    @Override
    public List<LocationMarker> getGeocode(String query, String language, int limit) {
        return executeWithTripleFallback(
                "Geocode",
                () -> localMapService.geocode(query, language, limit),
                () -> tnMapService.geocode(query, language, limit),
                () -> googleMapService.geocode(query, language, limit)
        );
    }

    @Override
    public RouteResponseDto getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode, List<LatLng> waypoints) {
        return executeWithTripleFallback(
                "Distance matrix details",
                () -> CompletableFuture.failedFuture(new ServiceException("Local DB does not support routing", null)),
                () -> tnMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode),
                () -> googleMapService.getDirections(fromLat, fromLon, toLat, toLon, mode, waypoints)
        );
    }

    @Override
    public RouteResponseDto getDirections(DirectionsRequest request) {
        log.info("Getting directions using request object: origin=({}, {}), destination=({}, {}), mode={}, waypoints={}",
                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                request.getMode(), request.getWaypoints() != null ? request.getWaypoints().size() : 0);

        // Extract ordered waypoints from request
        List<LatLng> orderedWaypoints = extractOrderedWaypoints(request.getWaypoints());

        // Extract coordinates from request
        double fromLat = request.getOrigin().getLatitude();
        double fromLon = request.getOrigin().getLongitude();
        double toLat = request.getDestination().getLatitude();
        double toLon = request.getDestination().getLongitude();
        String mode = request.getMode().name();

        // Execute with triple fallback for directions
        return executeWithTripleFallback(
                "Directions",
                () -> CompletableFuture.failedFuture(new ServiceException("Local DB does not support routing", null)),
                () -> tnMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode),
                () -> googleMapService.getDirections(fromLat, fromLon, toLat, toLon, mode, orderedWaypoints)
        );
    }

    private List<LatLng> extractOrderedWaypoints(List<WaypointWithOrder> waypoints) {
        if (waypoints == null || waypoints.isEmpty()) {
            return Collections.emptyList();
        }

        return waypoints.stream()
                .sorted(Comparator.comparing(WaypointWithOrder::getOrder))
                .map(WaypointWithOrder::getLocation)
                .collect(Collectors.toList());
    }

    // New triple fallback method
    private <T> T executeWithTripleFallback(String operationName,
                                            Supplier<CompletableFuture<T>> localCall,
                                            Supplier<CompletableFuture<T>> tnMapCall,
                                            Supplier<CompletableFuture<T>> googleMapCall) {
        try {
            log.info("Starting operation: {}", operationName);

            CompletableFuture<T> future = localCall.get()
                    .handle((result, ex) -> {
                        if (ex == null) {
                            log.info("{} succeeded with local DB", operationName);
                            return CompletableFuture.completedFuture(result);
                        } else {
                            log.info("{} failed with local DB, trying TN Maps", operationName);
                            return tnMapCall.get()
                                    .handle((tnResult, tnEx) -> {
                                        if (tnEx == null) {
                                            log.info("{} succeeded with TN Maps", operationName);
                                            return CompletableFuture.completedFuture(tnResult);
                                        } else {
                                            log.warn("{} failed with TN Maps, falling back to Google", operationName);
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

}
