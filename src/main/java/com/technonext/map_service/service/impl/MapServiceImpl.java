package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.service.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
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
        return executeWithServices(
                "Reverse geocode",
                List.of(
                        () -> localMapService.reverseGeocode(request),
                        () -> tnMapService.reverseGeocode(request),
                        () -> googleMapService.reverseGeocode(request)
                ),
                // Handler for each service result
                (currentResult, serviceResult) -> {
                    // Simple fallback logic: first valid result wins
                    if (serviceResult != null) {
                        return new ServiceExecutionResult<>(serviceResult, true); // Found, stop
                    }
                    return new ServiceExecutionResult<>(currentResult, false); // Continue
                }
        );
    }

    @Override
    public List<LocationMarker> getGeocode(PlaceSearchRequest request) {
        return executeWithServices(
                "Geocode",
                List.of(
                        () -> localMapService.geocode(request),
                        () -> tnMapService.geocode(request),
                        () -> googleMapService.geocode(request)
                ),
                // Handler for each service result - ACCUMULATIVE LOGIC
                (currentResult, serviceResult) -> {
                    List<LocationMarker> accumulated = currentResult != null ? currentResult : new ArrayList<>();

                    // Add new results if valid
                    if (serviceResult != null && !serviceResult.isEmpty()) {
                        accumulated.addAll(serviceResult);
                        log.info("Accumulated {} results, total: {}", serviceResult.size(), accumulated.size());
                    }

                    // Check if we have enough
                    if (accumulated.size() >= request.getLimit()) {
                        return new ServiceExecutionResult<>(accumulated, true); // Stop, we have enough
                    }

                    // Update request limit for next service
                    request.setLimit(request.getLimit() - accumulated.size());

                    return new ServiceExecutionResult<>(accumulated, false); // Continue
                }
        );
    }

    @Override
    public RouteResponseDto getDirections(DirectionsRequest request) {
        return executeWithServices(
                "Directions",
                List.of(
                        () -> tnMapService.getDirections(request),
                        () -> googleMapService.getDirections(request)
                ),
                // Handler for each service result
                (currentResult, serviceResult) -> {
                    // Simple fallback logic: first valid result wins
                    if (serviceResult != null && serviceResult.getRoutes() != null && !serviceResult.getRoutes().isEmpty()) {
                        return new ServiceExecutionResult<>(serviceResult, true); // Found, stop
                    }
                    return new ServiceExecutionResult<>(currentResult, false); // Continue
                }
        );
    }

    @Override
    public List<LocationMarker> getSuggestedLocations(SuggestedLocationsRequest request) {
        return localMapService.getSuggestedLocations(request);
    }

    // THE ONLY GENERIC METHOD - handles all patterns
    private <T> T executeWithServices(String operationName,
                                      List<Supplier<CompletableFuture<T>>> serviceCalls,
                                      BiFunction<T, T, ServiceExecutionResult<T>> resultHandler) {

        T currentResult = null;

        for (int i = 0; i < serviceCalls.size(); i++) {
            try {
                log.info("Trying {} with service {}", operationName, i + 1);

                T serviceResult = serviceCalls.get(i).get().get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

                // Let the handler decide what to do with this result
                ServiceExecutionResult<T> handlerResult = resultHandler.apply(currentResult, serviceResult);

                currentResult = handlerResult.result();

                if (handlerResult.shouldStop()) {
                    log.info("{} completed successfully with service {}", operationName, i + 1);
                    break;
                }

            } catch (Exception e) {
                log.warn("{} failed with service {}: {}", operationName, i + 1, e.getMessage());
            }
        }

        if (currentResult == null) {
            throw new ServiceException(operationName + " failed with all services", null);
        }

        return currentResult;
    }

    // Simple result wrapper
        private record ServiceExecutionResult<T>(@Getter T result, boolean shouldStop) {
    }
}

// FUTURE EXAMPLES:

// Want directions with retry logic?
// return executeWithServices(
//     "Directions with retry",
//     serviceCalls,
//     (currentResult, serviceResult) -> {
//         if (serviceResult != null && isValidRoute(serviceResult)) {
//             if (serviceResult.getEstimatedTime() < currentResult.getEstimatedTime()) {
//                 return new ServiceExecutionResult<>(serviceResult, false); // Better route, but keep looking
//             }
//         }
//         return new ServiceExecutionResult<>(currentResult, false);
//     }
// );

// Want reverse geocoding with confidence scoring?
// return executeWithServices(
//     "Reverse geocode with confidence",
//     serviceCalls,
//     (currentResult, serviceResult) -> {
//         if (serviceResult != null && serviceResult.getConfidence() > 0.8) {
//             return new ServiceExecutionResult<>(serviceResult, true); // High confidence, stop
//         }
//         // Keep the higher confidence result
//         LocationMarker better = (currentResult != null && currentResult.getConfidence() > serviceResult.getConfidence())
//             ? currentResult : serviceResult;
//         return new ServiceExecutionResult<>(better, false); // Continue looking
//     }
// );