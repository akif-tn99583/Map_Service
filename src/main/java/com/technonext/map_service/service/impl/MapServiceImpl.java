package com.technonext.map_service.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.common.enums.response.InternalResponseStatus;
import com.technonext.map_service.model.dto.response.ApiResponse;
import com.technonext.map_service.service.GoogleMapService;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.service.TNMapService;
import com.technonext.map_service.util.AddressProcessor;
import com.technonext.map_service.util.ApiResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapServiceImpl implements MapService {

    private final TNMapService tnMapService;
    private final GoogleMapService googleMapService;
    private final AddressProcessor addressProcessor;
    private final ObjectMapper objectMapper;

    @Override
    public CompletableFuture<ApiResponse<?>> getReverseGeocode(double lat, double lon, String language) {
        // TODO: First try local database when implemented

        return tryChain(
                () -> tnMapService.reverseGeocode(lat, lon, language),
                () -> googleMapService.reverseGeocode(lat, lon, language),
                "reverse geocode", lat, lon)
                .thenApply(this::processReverseGeocodeResponse);
    }

    /**
     * Process the reverse geocode response to generate a clean formatted address
     *
     * @param response The API response from the geocoding service
     * @return Processed API response with formatted address
     */
    private ApiResponse<?> processReverseGeocodeResponse(ApiResponse<?> response) {
//        if (response == null || !response.getStatus().equals(InternalResponseStatus.SUCCESS.name()) || response.getData() == null) {
//            return response;
//        }

        log.info("Processing reverse geocode response: {}", response);
        try {
            // Convert the response data to JSON string for processing
            String jsonResponse = objectMapper.writeValueAsString(response);

            // Process the address
            String formattedAddress = addressProcessor.processGeocodingResponse(jsonResponse);

            // Add the formatted address to the response
            JsonNode dataNode = objectMapper.valueToTree(response.getData());
            if (dataNode.has("results") && dataNode.path("results").isArray() && !dataNode.path("results").isEmpty()) {
                // Create a modified copy of the response with the formatted address
                return ApiResponseUtil.success(
                        response.getMessage() + " (formatted)",
                        objectMapper.readTree(
                                String.format(
                                        "{\"formattedAddress\":\"%s\",\"originalData\":%s}",
                                        formattedAddress,
                                        objectMapper.writeValueAsString(response.getData())
                                )
                        )
                );
                
            }

            return response;
        } catch (Exception e) {
            log.error("Error processing reverse geocode response: {}", e.getMessage());
            return response; // Return original response on error
        }
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getGeocode(String query, String language, int limit) {
        // TODO: First try local database when implemented

        return tryChain(
                () -> tnMapService.geocode(query, language, limit),
                () -> googleMapService.geocode(query, language, limit),
                "geocode", query);
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        // TODO: First try local database when implemented

        return tryChain(
                () -> tnMapService.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode),
                () -> googleMapService.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode),
                "distance matrix", fromLat, fromLon, toLat, toLon);
    }

    @Override
    public CompletableFuture<ApiResponse<?>> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        // TODO: First try local database when implemented

        return tryChain(
                () -> tnMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode),
                () -> googleMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode),
                "distance matrix details", fromLat, fromLon, toLat, toLon);
    }

    /**
     * Helper method to attempt TN Map Service, fallback to Google Map Service.
     * Logs success and failure and wraps responses using ApiResponseUtil.
     *
     * @param tnMapCall supplier for TN Map service call
     * @param googleMapCall supplier for Google Maps service call
     * @param operationName descriptive name of the operation for logging
     * @param params optional parameters for logging context
     * @return CompletableFuture with ApiResponse result
     */
    private CompletableFuture<ApiResponse<?>> tryChain(
            java.util.function.Supplier<CompletableFuture<?>> tnMapCall,
            java.util.function.Supplier<CompletableFuture<?>> googleMapCall,
            String operationName,
            Object... params) {

        CompletableFuture<?> tnFuture = googleMapCall.get();

        return tnFuture.handle((response, throwable) -> {
            if (throwable == null && response != null) {
                log.info("Successfully retrieved {} data from TN Map SDK for params={}", operationName, params);
                return ApiResponseUtil.success("Data retrieved from TN Maps", response);
            } else {
                if (throwable != null) {
                    log.warn("TN Map SDK failed for {} with params={} : {}", operationName, params, throwable.getMessage());
                } else {
                    log.warn("TN Map SDK returned null for {} with params={}", operationName, params);
                }
                return null;
            }
        }).thenCompose(tnResponse -> {
            if (tnResponse != null) {
                return CompletableFuture.completedFuture((ApiResponse<?>) tnResponse);
            }

            return googleMapCall.get().handle((response, throwable) -> {
                if (throwable != null || response == null) {
                    log.error("Google Maps failed for {} with params={} : {}", operationName, params,
                            throwable != null ? throwable.getMessage() : "null response");
                    return ApiResponseUtil.failure(operationName + " information unavailable", null);
                }
                log.info("Successfully retrieved {} data from Google Maps for params={}", operationName, params);
                return ApiResponseUtil.success("Data retrieved from Google Maps", response);
            });
        }).exceptionally(ex -> {
            log.error("Unexpected error in {} service for params={}", operationName, params, ex);
            return ApiResponseUtil.failure("An error occurred while processing your request", null);
        });
    }
}