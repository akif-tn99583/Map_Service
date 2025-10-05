package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;

import com.technonext.map_service.common.constant.status_dictionary.GlobalErrorStatusDictionary;
import com.technonext.map_service.common.constant.status_dictionary.MapServiceStatusDictionary;
import com.technonext.map_service.exception.BadRequestAlertException;
import com.technonext.map_service.exception.MapException;
import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.model.common.MetaData;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(AppRoutes.MapsController.ROOT_URL)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Map Service API", description = "Endpoints for map-related services powered by TNMaps SDK with multiple provider fallbacks")
public class MapsController {

    public static final String ENTITY_NAME = "MAP_SERVICE";
    private final MapService mapService;

    @Operation(summary = "Reverse Geocoding", description = "Convert latitude and longitude to a readable address.")
    @GetMapping(AppRoutes.MapsController.REVERSE_GEOCODE)
    public ResponseEntity<ApiResponse<LocationMarker>> reverseGeocode(
            @Valid ReverseGeocodeRequest request) {
        try {
            LocationMarker response = mapService.getReverseGeocode(request);
            return ResponseEntity.ok(
                    ApiResponse.<LocationMarker>builder()
                            .status(MapServiceStatusDictionary.REVERSE_GEOCODE_SUCCESS.getStatusCode())
                            .message(MapServiceStatusDictionary.REVERSE_GEOCODE_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (MapException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, GlobalErrorStatusDictionary.BAD_REQUEST.getStatusCode()
            );
        }
    }

    @Operation(
            summary = "Places Search",
            description = "Searches for a place (address, landmark, etc.) based on user input"
    )
    @GetMapping(AppRoutes.MapsController.PLACES_SEARCH)
    public ResponseEntity<ApiResponse<List<LocationMarker>>> searchPlaces(
            @Valid PlaceSearchRequest request) {
        try {
            List<LocationMarker> response = mapService.getGeocode(request);
            return ResponseEntity.ok(
                    ApiResponse.<List<LocationMarker>>builder()
                            .status(MapServiceStatusDictionary.PLACES_SEARCH_SUCCESS.getStatusCode())
                            .message(MapServiceStatusDictionary.PLACES_SEARCH_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (MapException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, GlobalErrorStatusDictionary.BAD_REQUEST.getStatusCode()
            );
        }
    }

    @Operation(
            summary = "Get Suggested Locations",
            description = "Returns location suggestions based on user lat long"
    )
    @GetMapping(AppRoutes.MapsController.SUGGESTED_LOCATIONS)
    public ResponseEntity<ApiResponse<List<LocationMarker>>> getSuggestedLocations(
            @Valid SuggestedLocationsRequest request) {
        try {
            List<LocationMarker> response = mapService.getSuggestedLocations(request);
            return ResponseEntity.ok(
                    ApiResponse.<List<LocationMarker>>builder()
                            .status(MapServiceStatusDictionary.SUGGESTED_LOCATIONS_SUCCESS.getStatusCode())
                            .message(MapServiceStatusDictionary.SUGGESTED_LOCATIONS_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (MapException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, GlobalErrorStatusDictionary.BAD_REQUEST.getStatusCode()
            );
        }
    }

    @Operation(
            summary = "Get Directions",
            description = "Calculate turn-by-turn directions and route information between origin and destination with optional waypoints"
    )
    @PostMapping(AppRoutes.MapsController.DIRECTIONS)
    public ResponseEntity<ApiResponse<RouteResponseDto>> getDirections(
            @Valid @RequestBody DirectionsRequest request) {
        try {
            RouteResponseDto response = mapService.getDirections(request);
            return ResponseEntity.ok(
                    ApiResponse.<RouteResponseDto>builder()
                            .status(MapServiceStatusDictionary.DIRECTIONS_SUCCESS.getStatusCode())
                            .message(MapServiceStatusDictionary.DIRECTIONS_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (MapException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, GlobalErrorStatusDictionary.BAD_REQUEST.getStatusCode()
            );
        }
    }
}