package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.service.MapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping(AppRoutes.MapsController.ROOT_URL)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Map Service API", description = "Endpoints for map-related services powered by TNMaps SDK with multiple provider fallbacks")
public class MapsController {

    private final MapService mapService;

    @Operation(summary = "Reverse Geocoding", description = "Convert latitude and longitude to a readable address.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful reverse geocode"),
            @ApiResponse(responseCode = "400", description = "Invalid coordinates"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    @GetMapping(AppRoutes.MapsController.REVERSE_GEOCODE)
    public CompletableFuture<com.technonext.map_service.model.dto.response.ApiResponse<?>> reverseGeocode(
            @Parameter(description = "Latitude", example = "23.8103") @RequestParam double lat,
            @Parameter(description = "Longitude", example = "90.4125") @RequestParam double lon,
            @Parameter(description = "Language code (ISO 639-1)", example = "en") @RequestParam(defaultValue = "en") String language) {

        log.info("Reverse geocode: lat={}, lon={}, language={}", lat, lon, language);
        return mapService.getReverseGeocode(lat, lon, language);
    }

    @Operation(summary = "Geocoding", description = "Convert text queries to coordinates.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful geocode"),
            @ApiResponse(responseCode = "400", description = "Invalid query"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    @GetMapping(AppRoutes.MapsController.GEOCODE)
    public CompletableFuture<com.technonext.map_service.model.dto.response.ApiResponse<?>> geocode(
            @Parameter(description = "Search query", example = "Gulshan, Dhaka") @RequestParam String query,
            @Parameter(description = "Language code", example = "en") @RequestParam(defaultValue = "en") String language,
            @Parameter(description = "Result limit", example = "5") @RequestParam(defaultValue = "5") int limit) {

        log.info("Geocode: query={}, language={}, limit={}", query, language, limit);
        return mapService.getGeocode(query, language, limit);
    }

    @Operation(summary = "Distance Matrix", description = "Calculate distance and ETA between two points.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful distance matrix"),
            @ApiResponse(responseCode = "400", description = "Invalid coordinates"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    @GetMapping(AppRoutes.MapsController.DISTANCE_MATRIX)
    public CompletableFuture<com.technonext.map_service.model.dto.response.ApiResponse<?>> getDistanceMatrix(
            @Parameter(description = "From latitude", example = "23.8100337") @RequestParam double fromLat,
            @Parameter(description = "From longitude", example = "90.4164449") @RequestParam double fromLon,
            @Parameter(description = "To latitude", example = "23.8029085") @RequestParam double toLat,
            @Parameter(description = "To longitude", example = "90.422608") @RequestParam double toLon,
            @Parameter(description = "Travel mode", example = "driving") @RequestParam(defaultValue = "driving") String mode) {

        log.info("Distance matrix: from=({}, {}), to=({}, {}), mode={}", fromLat, fromLon, toLat, toLon, mode);
        return mapService.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode);
    }

    @Operation(summary = "Distance Matrix Details", description = "Get detailed routing info between points.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful detailed matrix"),
            @ApiResponse(responseCode = "400", description = "Invalid coordinates"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    @GetMapping(AppRoutes.MapsController.DISTANCE_MATRIX_DETAILS)
    public CompletableFuture<com.technonext.map_service.model.dto.response.ApiResponse<?>> getDistanceMatrixDetails(
            @Parameter(description = "From latitude", example = "23.8100337") @RequestParam double fromLat,
            @Parameter(description = "From longitude", example = "90.4164449") @RequestParam double fromLon,
            @Parameter(description = "To latitude", example = "23.8029085") @RequestParam double toLat,
            @Parameter(description = "To longitude", example = "90.422608") @RequestParam double toLon,
            @Parameter(description = "Travel mode", example = "walking") @RequestParam(defaultValue = "driving") String mode) {

        log.info("Distance matrix details: from=({}, {}), to=({}, {}), mode={}", fromLat, fromLon, toLat, toLon, mode);
        return mapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode);
    }

    @Operation(
            summary = "Places Search",
            description = "Searches for a place (address, landmark, etc.) based on user input"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful place search"),
            @ApiResponse(responseCode = "400", description = "Invalid query parameters"),
            @ApiResponse(responseCode = "500", description = "Server error")
    })
    @GetMapping(AppRoutes.MapsController.PLACES_SEARCH)
    public CompletableFuture<com.technonext.map_service.model.dto.response.ApiResponse<?>> searchPlaces(
            @Parameter(description = "Search query text", required = true, example = "restaurant")
            @RequestParam String query,

            @Parameter(description = "Optional latitude to bias results near a location", example = "23.8103")
            @RequestParam(required = false) Double lat,

            @Parameter(description = "Optional longitude to bias results near a location", example = "90.4125")
            @RequestParam(required = false) Double lon,

            @Parameter(description = "Search radius in meters (when lat/lon provided)", example = "1000")
            @RequestParam(required = false, defaultValue = "1000") Integer radius,

            @Parameter(description = "Language code (ISO 639-1)", example = "en")
            @RequestParam(defaultValue = "en") String language,

            @Parameter(description = "Maximum results to return", example = "10")
            @RequestParam(defaultValue = "10") int limit) {

        log.info("Place search: query={}, location=({},{}), radius={}, language={}, limit={}",
                query, lat, lon, radius, language, limit);

        // If both lat and lon are provided, use location-biased search
        if (lat != null && lon != null) {
            return mapService.searchPlacesNearby(query, lat, lon, radius, language, limit);
        } else {
            // Otherwise use text-only search
            return mapService.searchPlaces(query, language, limit);
        }
    }
}
