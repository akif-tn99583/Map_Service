package com.technonext.map_service.common.constant.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Map service related status codes and messages.
 */
@Getter
@RequiredArgsConstructor
public enum MapServiceStatusDictionary {

    // =============================
    // Success Codes (103-001-000x)
    // =============================

    REVERSE_GEOCODE_SUCCESS(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-0001-0", "Reverse geocoding completed successfully"),      // GET /maps/reverse-geocode
    PLACES_SEARCH_SUCCESS(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-0002-0", "Places search completed successfully"),            // GET /maps/places/search
    SUGGESTED_LOCATIONS_SUCCESS(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-0003-0", "Suggested locations fetched successfully"),  // GET /maps/suggested-locations
    DIRECTIONS_SUCCESS(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-0004-0", "Directions calculated successfully"),                 // POST /maps/directions

    // =============================
    // Error Codes (103-001-100x, 103-001-200x, …)
    // =============================

    REVERSE_GEOCODE_FAILED(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-1001-1", "Failed to perform reverse geocoding"),
    INVALID_COORDINATES(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-1002-1", "Invalid latitude or longitude provided"),
    PLACES_SEARCH_FAILED(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-1003-1", "Failed to search places"),
    INVALID_SEARCH_QUERY(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-1004-1", "Invalid search query provided"),
    SUGGESTED_LOCATIONS_FAILED(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-1005-1", "Failed to fetch suggested locations"),
    DIRECTIONS_FAILED(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-1006-1", "Failed to calculate directions"),
    INVALID_ORIGIN_DESTINATION(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-1007-1", "Invalid origin or destination coordinates"),
    ROUTE_NOT_FOUND(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-1008-1", "No route found between origin and destination"),
    MAP_PROVIDER_ERROR(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-2001-1", "Map provider service error"),
    MAP_PROVIDER_TIMEOUT(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-2002-1", "Map provider service timeout"),
    ALL_PROVIDERS_FAILED(StatusCodePrefix.MAP_SERVICE + "-" + StatusCodePrefix.MAPS_CONTROLLER + "-2003-1", "All map providers failed to respond");

    private final String statusCode;
    private final String message;
}