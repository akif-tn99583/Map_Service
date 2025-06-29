package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.common.constant.MessageConstants;
import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.WaypointWithOrder;
import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.model.enums.TravelMode;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.util.ApiResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(AppRoutes.MapsController.ROOT_URL)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Map Service API", description = "Endpoints for map-related services powered by TNMaps SDK with multiple provider fallbacks")
public class MapsController {

    private final MapService mapService;

    @Operation(summary = "Reverse Geocoding", description = "Convert latitude and longitude to a readable address.")
    @GetMapping(AppRoutes.MapsController.REVERSE_GEOCODE)
    public ResponseEntity<ApiResponse<LocationMarker>> reverseGeocode(
            @Parameter(description = "Latitude", example = "23.748376") @RequestParam double lat,
            @Parameter(description = "Longitude", example = "90.384253") @RequestParam double lon,
            @Parameter(description = "Language code (ISO 639-1)", example = "en") @RequestParam(defaultValue = "en") String language) {

        log.info("Reverse geocode: lat={}, lon={}, language={}", lat, lon, language);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MapsController.MAP_DATA_FETCHED,
                        mapService.getReverseGeocode(lat, lon, language)
                )
        );
    }

    @Operation(
            summary = "Places Search",
            description = "Searches for a place (address, landmark, etc.) based on user input"
    )
    @GetMapping(AppRoutes.MapsController.PLACES_SEARCH)
    public ResponseEntity<ApiResponse<List<LocationMarker>>> searchPlaces(
            @Parameter(description = "Search query text", required = true, example = "restaurant")
            @RequestParam String query,

            @Parameter(description = "Language code (ISO 639-1)", example = "en")
            @RequestParam(defaultValue = "en") String language,

            @Parameter(description = "Maximum results to return", example = "10")
            @RequestParam(defaultValue = "10") int limit) {

        log.info("Place search: query={}, language={}, limit={}",
                query, language, limit);
        // Call a dedicated place search method in MapService (should be implemented)
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MapsController.MAP_DATA_FETCHED,
                        mapService.getGeocode(query, language, limit)
                )
        );
    }

    @PostMapping(AppRoutes.MapsController.DIRECTIONS)
    public ResponseEntity<ApiResponse<RouteResponseDto>> getDirections(
            @Valid @RequestBody DirectionsRequest request) {

        log.info("Getting directions: from=({}, {}), to=({}, {}), mode={}, waypoints={}",
                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                request.getMode(), request.getWaypoints() != null ? request.getWaypoints().size() : 0);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        MessageConstants.MapsController.MAP_DATA_FETCHED,
                        mapService.getDistanceMatrixDetails(
                                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                                request.getMode().name(),
                                extractOrderedWaypoints(request.getWaypoints()))
                )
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

}