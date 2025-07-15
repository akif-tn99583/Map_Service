package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.common.constant.MessageConstants;
import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.util.ApiResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(AppRoutes.MapsController.ROOT_URL)
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Map Service API", description = "Endpoints for map-related services powered by TNMaps SDK with multiple provider fallbacks")
public class MapsController {

    private final MapService mapService;

    @Operation(summary = "Reverse Geocoding", description = "Convert latitude and longitude to a readable address.")
    @GetMapping(AppRoutes.MapsController.REVERSE_GEOCODE)
    public ResponseEntity<ApiResponse<LocationMarker>> reverseGeocode(
            @Valid ReverseGeocodeRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MapsController.MAP_DATA_FETCHED,
                        mapService.getReverseGeocode(request.getLat(), request.getLon(), request.getLanguage())
                )
        );
    }

    @Operation(
            summary = "Places Search",
            description = "Searches for a place (address, landmark, etc.) based on user input"
    )
    @GetMapping(AppRoutes.MapsController.PLACES_SEARCH)
    public ResponseEntity<ApiResponse<List<LocationMarker>>> searchPlaces(
            @Valid PlaceSearchRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MapsController.MAP_DATA_FETCHED,
                        mapService.getGeocode(request.getQuery(), request.getLanguage(), request.getLimit())
                )
        );
    }

    @Operation(
            summary = "Get Suggested Locations",
            description = "Returns location suggestions based on user lat long"
    )
    @GetMapping(AppRoutes.MapsController.SUGGESTED_LOCATIONS)
    public ResponseEntity<ApiResponse<List<LocationMarker>>> getSuggestedLocations(
            @Valid @RequestBody SuggestedLocationsRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MapsController.MAP_DATA_FETCHED,
                        mapService.getSuggestedLocations(request.getLat(), request.getLon(), request.getLimit())
                )
        );
    }

    @Operation(
            summary = "Get Directions",
            description = "Calculate turn-by-turn directions and route information between origin and destination with optional waypoints"
    )
    @PostMapping(AppRoutes.MapsController.DIRECTIONS)
    public ResponseEntity<ApiResponse<RouteResponseDto>> getDirections(
            @Valid @RequestBody DirectionsRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MapsController.MAP_DATA_FETCHED,
                        mapService.getDirections(request)
                )
        );
    }
}