package com.technonext.map_service.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.service.TNMapService;
import com.technonext.map_service.util.TNMapConverter;
import com.technonext.network.TNMapSDK;
import com.technonext.network.data.ApiError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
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
    private final ObjectMapper objectMapper;

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(double lat, double lon, String language) {
        CompletableFuture<LocationMarker> future = new CompletableFuture<>();

        sdk.reversegeocode(lat, lon, new TNMapSDK.ResponseCallback<String>() {
            @Override
            public void onSuccess(String jsonResponse) {
                try {
                    JsonNode root = objectMapper.readTree(jsonResponse);
                    JsonNode data = root.path("data");
                    log.info("Reverse geocode response: {}", data);

                    LocationMarker locationMarker = LocationMarker.builder()
                            .lat(lat)
                            .lng(lon)
                            .name(data.path("display_name").asText(null))
                            .address(data.path("display_address").asText())
                            .category(determinePlaceCategoryFromJson(data))
                            .source(PlaceSource.MAP_PIN)
                            .placeId(data.path("place_id").asText(null))
                            .build();

                    future.complete(locationMarker);

                } catch (JsonProcessingException e) {
                    future.completeExceptionally(new ServiceException("Failed to parse JSON", e));
                }
            }

            @Override
            public void onError(ApiError apiError) {
                future.completeExceptionally(new ServiceException("TNMap error: " + apiError.getMessage()));
            }
        });

        return future;
    }

    private List<PlaceCategory> determinePlaceCategoryFromJson(JsonNode data) {

        List<PlaceCategory> categories = new ArrayList<>();
        JsonNode addressTypes = data.path("addresstypes");
        if (addressTypes.isArray() && !addressTypes.isEmpty()) {
            for (JsonNode type : addressTypes) {
                PlaceCategory category = mapStringToPlaceCategory(type.asText());
                categories.add(category);
            }
            return categories;
        }

        // Default to POI
        return List.of(PlaceCategory.POI);
    }

    private PlaceCategory mapStringToPlaceCategory(String categoryString) {
        if (categoryString == null || categoryString.isEmpty()) {
            return PlaceCategory.POI;
        }

        String normalized = categoryString.toLowerCase().trim();

        // Map common category strings to enum values
        return switch (normalized) {
            case "home", "residential", "house" -> PlaceCategory.HOME;
            case "work", "office", "business" -> PlaceCategory.WORK;
            case "airport", "aerodrome" -> PlaceCategory.AIRPORT;
            case "station", "bus_station", "train_station", "railway_station" -> PlaceCategory.STATION;
            case "landmark", "monument", "building" -> PlaceCategory.LANDMARK;
            case "neighborhood", "neighbourhood", "suburb", "locality" -> PlaceCategory.NEIGHBORHOOD;
            case "poi", "amenity", "tourism", "leisure", "restaurant", "shop" -> PlaceCategory.POI;
            default ->
                // For any unrecognized category, default to POI
                    PlaceCategory.POI;
        };
    }

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(String query, String language, int limit) {
        CompletableFuture<List<LocationMarker>> future = new CompletableFuture<>(); // Fixed: Changed to List<LocationMarker>

        sdk.geocode(query, language, limit, new TNMapSDK.ResponseCallback<String>() { // Added missing parameters
            @Override
            public void onSuccess(String jsonResponse) {
                try {
                    JsonNode root = objectMapper.readTree(jsonResponse);
                    JsonNode dataArray = root.path("data");
                    log.info("Geocode response: {}", dataArray);
                    List<LocationMarker> markers = new ArrayList<>();

                    // Process each result
                    for (JsonNode result : dataArray) {
                        try {
                            // Extract coordinates
                            double lat = result.path("lat").asDouble();
                            double lng = result.path("lon").asDouble();

                            // Create marker and add to list
                            LocationMarker marker = LocationMarker.builder()
                                    .lat(lat)
                                    .lng(lng)
                                    .name(result.path("name").asText(null))
                                    .address(result.path("display_name").asText(null))
                                    .category(List.of(mapStringToPlaceCategory(result.path("addresstype").asText(null))))
                                    .source(PlaceSource.GEOCODING)
                                    .placeId(result.path("place_id").asText(null))
                                    .build();

                            markers.add(marker);
                        } catch (Exception e) {
                            log.warn("Skipping invalid result in geocode response: {}", e.getMessage());
                        }
                    }

                    future.complete(markers); // Added: Complete the future with the markers list

                } catch (JsonProcessingException e) {
                    future.completeExceptionally(new ServiceException("Failed to parse JSON", e));
                }
            }

            @Override
            public void onError(ApiError apiError) {
                future.completeExceptionally(new ServiceException("TNMap error: " + apiError.getMessage()));
            }
        });

        return future;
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