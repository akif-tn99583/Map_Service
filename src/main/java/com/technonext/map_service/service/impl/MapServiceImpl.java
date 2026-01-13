package com.technonext.map_service.service.impl;

import com.technonext.map_service.common.enums.statusdict.MapStatusDictionary;
import com.technonext.map_service.config.MapServiceProperties;
import com.technonext.map_service.exception.NoResultFoundException;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.service.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapServiceImpl implements MapService {

    private final GoogleMapService googleMapService;
    private final TNMapService tnMapService;
    private final LocalMapService localMapService;
    private final PlaceService placeService;
    private final MapServiceProperties mapServiceProperties;

    @Override
    public LocationMarker getReverseGeocode(ReverseGeocodeRequest request) {
        var configProviders = mapServiceProperties.getProviders();
        ResultWrapper<LocationMarker> resultWrapper = executeWithFallbacks(
                "Reverse geocode",
                ServiceCallWithInfo.of(
                        ServiceCallType.LOCAL_CACHE,
                        () -> placeService.reverseGeocode(request),
                        null,
                        Objects::nonNull),
                ServiceCallWithInfo.of(
                        ServiceCallType.TN_MAP,
                        () -> tnMapService.reverseGeocode(request),
                        configProviders.getTnMaps(),
                        Objects::nonNull),
                ServiceCallWithInfo.of(
                        ServiceCallType.GOOGLE_MAP,
                        () -> googleMapService.reverseGeocode(request),
                        configProviders.getGoogleMaps(),
                        Objects::nonNull)
        );

        if (resultWrapper.getSource() != ServiceCallType.LOCAL_CACHE) {
            localMapService.writeToLocalDbAsync(List.of(resultWrapper.getResult()));
        }

        return resultWrapper.getResult();
    }

    @Override
    public List<LocationMarker> getGeocode(PlaceSearchRequest request) {
        var configProviders = mapServiceProperties.getProviders();
        ResultWrapper<List<LocationMarker>> resultWrapper = executeWithFallbacks(
                "Geocode",
                ServiceCallWithInfo.of(
                        ServiceCallType.LOCAL_CACHE,
                        () -> placeService.geocode(request.toPlaceSearchParams()),
                        null,
                        (result) -> !CollectionUtils.isEmpty(result)),
                ServiceCallWithInfo.of(
                        ServiceCallType.TN_MAP,
                        () -> tnMapService.geocode(request),
                        configProviders.getTnMaps(),
                        (result) -> !CollectionUtils.isEmpty(result)),
                ServiceCallWithInfo.of(
                        ServiceCallType.GOOGLE_MAP,
                        () -> googleMapService.geocode(request),
                        configProviders.getGoogleMaps(),
                        (result) -> !CollectionUtils.isEmpty(result))
        );

        if (resultWrapper.getSource() != ServiceCallType.LOCAL_CACHE) {
            localMapService.writeToLocalDbAsync(resultWrapper.getResult());
        }

        return resultWrapper.getResult();
    }

    @Override
    public RouteResponseDto getDirections(DirectionsRequest request) {
        log.info("Getting directions using request object: origin=({}, {}), destination=({}, {}), mode={}, waypoints={}",
                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                request.getMode(), request.getWaypoints() != null ? request.getWaypoints().size() : 0);
        var configProviders = mapServiceProperties.getProviders();
        var resp = executeWithFallbacks(
                "Directions",
                ServiceCallWithInfo.of(ServiceCallType.TN_MAP,
                        () -> tnMapService.getDirections(request),
                        configProviders.getTnMaps(),
                        result -> result != null && result.getRoutes() != null && !result.getRoutes().isEmpty()),
                ServiceCallWithInfo.of(ServiceCallType.GOOGLE_MAP,
                        () -> googleMapService.getDirections(request),
                        configProviders.getGoogleMaps(),
                        result -> result != null && result.getRoutes() != null && !result.getRoutes().isEmpty())
        );

        return resp.getResult();
    }

    @Override
    public List<LocationMarker> getSuggestedLocations(SuggestedLocationsRequest request) {
        log.info("Getting suggested locations near lat={}, lon={} with limit={}",
                request.getLat(), request.getLon(), request.getLimit());
//        return localMapService.getSuggestedLocations(request);
        return placeService.searchPlaces(request.toPlaceSearchParams());
    }

    /**
     * Executes a dual fallback strategy: TN Maps (primary) → Google Maps (fallback)
     * Each provider has configurable timeout and retry attempts
     */
    private <T> T executeWithDualFallback(String operationName,
                                          Supplier<CompletableFuture<T>> primaryCall,
                                          Supplier<CompletableFuture<T>> fallbackCall,
                                          Function<T, Boolean> resultValidator) {
        try {
            log.info("Starting operation: {}", operationName);

            MapServiceProperties.ProviderConfig tnMapsConfig = mapServiceProperties.getProviders().getTnMaps();
            MapServiceProperties.ProviderConfig googleMapsConfig = mapServiceProperties.getProviders().getGoogleMaps();

            // Try primary provider (TN Maps) with retry logic
            if (tnMapsConfig.isEnabled()) {
                T result = executeWithRetry(
                        operationName,
                        "TN Maps",
                        primaryCall,
                        resultValidator,
                        tnMapsConfig.getTimeoutMs(),
                        tnMapsConfig.getMaxRetries()
                );

                if (result != null) {
                    return result;
                }
            } else {
                log.info("{}: TN Maps is disabled, skipping to fallback", operationName);
            }

            // Try fallback provider (Google Maps) with retry logic
            if (googleMapsConfig.isEnabled()) {
                T result = executeWithRetry(
                        operationName,
                        "Google Maps",
                        fallbackCall,
                        resultValidator,
                        googleMapsConfig.getTimeoutMs(),
                        googleMapsConfig.getMaxRetries()
                );

                if (result != null) {
                    return result;
                }
            } else {
                log.error("{}: Google Maps is disabled and TN Maps failed/disabled", operationName);
            }

            throw new ServiceException(operationName + " failed: All providers exhausted", MapStatusDictionary.OPERATION_FAILED.getStatusCode());

        } catch (Exception e) {
            log.error("{} failed: {}", operationName, e.getMessage(), e);
            throw new ServiceException(operationName + " failed: " + e.getMessage(), MapStatusDictionary.OPERATION_FAILED.getStatusCode(), e);
        }
    }

    /**
     * Executes a provider call with configurable timeout and exponential backoff retry
     *
     * @param operationName Name of the operation (for logging)
     * @param providerName Name of the provider (TN Maps / Google Maps)
     * @param providerCall The actual provider call
     * @param resultValidator Validates if result is acceptable
     * @param timeoutMs Timeout in milliseconds for each attempt
     * @param maxRetries Maximum number of retry attempts (0 means 1 total attempt)
     * @return Result if successful, null if all attempts failed
     */
    private <T> T executeWithRetry(String operationName,
                                   String providerName,
                                   Supplier<CompletableFuture<T>> providerCall,
                                   Function<T, Boolean> resultValidator,
                                   int timeoutMs,
                                   int maxRetries) {

        int totalAttempts = maxRetries + 1;

        for (int attempt = 1; attempt <= totalAttempts; attempt++) {
            try {
                log.info("{}: Attempting {} (attempt {}/{})",
                        operationName, providerName, attempt, totalAttempts);

                CompletableFuture<T> future = providerCall.get()
                        .orTimeout(timeoutMs, TimeUnit.MILLISECONDS);

                T result = future.get(timeoutMs, TimeUnit.MILLISECONDS);

                // Validate result
                if (resultValidator.apply(result)) {
                    log.info("{}: {} succeeded on attempt {}/{}",
                            operationName, providerName, attempt, totalAttempts);
                    return result;
                } else {
                    log.warn("{}: {} returned invalid result on attempt {}/{}",
                            operationName, providerName, attempt, totalAttempts);
                }

            } catch (TimeoutException e) {
                log.warn("{}: {} timed out after {}ms on attempt {}/{}",
                        operationName, providerName, timeoutMs, attempt, totalAttempts);
            } catch (Exception e) {
                log.warn("{}: {} failed on attempt {}/{}: {}",
                        operationName, providerName, attempt, totalAttempts, e.getMessage());
            }

            // Exponential backoff delay before next retry (only if not last attempt)
            if (attempt < totalAttempts) {
                int delayMs = calculateExponentialBackoff(attempt);
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    log.warn("{}: Retry interrupted for {}", operationName, providerName);
                    break;
                }
            }
        }

        log.warn("{}: {} exhausted all {} attempts", operationName, providerName, totalAttempts);
        return null;
    }

    /**
     * Calculate exponential backoff delay
     * Attempt 1→2: 100ms
     * Attempt 2→3: 200ms
     * Attempt 3→4: 400ms
     */
    private int calculateExponentialBackoff(int attempt) {
        return 100 * (int) Math.pow(2, attempt - 1);
    }

    @SafeVarargs
    private <T> ResultWrapper<T> executeWithFallbacks(String operationName,
                                                      ServiceCallWithInfo<T>... serviceCalls) {
        if (serviceCalls.length == 0) {
            throw new ServiceException("No service calls is configured for " + operationName, MapStatusDictionary.NO_SERVICE.getStatusCode());
        }

        log.debug("Starting operation: {}", operationName);
        for (ServiceCallWithInfo<T> serviceCall : serviceCalls) {
            ServiceCallType serviceCallType = serviceCall.getServiceCallType();
            try {
                MapServiceProperties.ProviderConfig config = serviceCall.getConfig();
                if (config != null) {
                    if (config.isEnabled()) {
                        T result = executeWithRetry(
                                operationName,
                                serviceCallType.getServiceName(),
                                serviceCall.getServiceCallSupplier(),
                                serviceCall.getResultValidator(),
                                config.getTimeoutMs(),
                                config.getMaxRetries()
                        );

                        if (result != null) {
                            log.debug("Data found with {} for {}", serviceCallType.getServiceName(), operationName);
                            return ResultWrapper.of(result, serviceCallType);
                        }
                    } else {
                        log.info("{}: {} is disabled, skipping!!", operationName, serviceCallType.getServiceName());
                    }
                } else {
                    T result = serviceCall.getServiceCallSupplier().get().get(5,  TimeUnit.SECONDS);
                    if (result != null && serviceCall.resultValidator.apply(result)) {
                        log.debug("Data found with {} for {}", serviceCallType.getServiceName(), operationName);
                        return ResultWrapper.of(result, serviceCallType);
                    }
                }
            } catch (Exception e) {
                log.error("{} failed: {}", operationName, e.getMessage(), e);
//                throw new ServiceException(operationName + " failed: " + e.getMessage(), e);
            }
        }

//        throw new ServiceException(operationName + " failed: All providers exhausted", MapStatusDictionary.OPERATION_FAILED.getStatusCode());
        throw new NoResultFoundException(MapStatusDictionary.NO_SEARCH_RESULT);
    }

    @Getter
    private enum ServiceCallType {
        LOCAL_CACHE("Local Database/Cache"),
        TN_MAP("TN Map"),
        GOOGLE_MAP("Google Map");

        private final String serviceName;

        ServiceCallType(String serviceName) {
            this.serviceName = serviceName;
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor(staticName = "of")
    private static class ServiceCallWithInfo<T> {
        private ServiceCallType serviceCallType;
        private Supplier<CompletableFuture<T>> serviceCallSupplier;
        private MapServiceProperties.ProviderConfig config;
        private Function<T, Boolean> resultValidator;
    }

    @Getter
    @AllArgsConstructor(staticName = "of")
    private static class ResultWrapper<T> {
        private T result;
        private ServiceCallType source;
    }
}