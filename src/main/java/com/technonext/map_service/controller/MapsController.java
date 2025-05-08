package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.*;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.util.ApiResponseUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ExecutionException;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(AppRoutes.MapsController.ROOT_URL)
public class MapsController {

    private final MapService mapsService;

    @GetMapping(AppRoutes.MapsController.PLACES_SEARCH)
    public ResponseEntity<ApiResponse<PlaceSearchResponse>> searchPlace(@RequestParam String query) {
        // Dummy response
        PlaceSearchResponse response = PlaceSearchResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Place search success", response));
    }

    @GetMapping(AppRoutes.MapsController.DIRECTIONS)
    public ResponseEntity<ApiResponse<DirectionsResponse>> getDirections(@RequestParam String from, @RequestParam String to) {
        DirectionsResponse response = DirectionsResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Directions fetched", response));
    }

    @GetMapping(AppRoutes.MapsController.REVERSE_GEOCODE)
    public ResponseEntity<ApiResponse<ReverseGeocodeResponse>> reverseGeocode(@RequestParam double lat,
                                                                              @RequestParam double lon,
                                                                              @RequestParam String language) throws ExecutionException, InterruptedException {
        ReverseGeocodeResponse response = mapsService.reverseGeocode(
                ReverseGeocodeRequest.builder()
                        .lat(lat)
                        .lon(lon)
                        .language(language)
                        .build()
        );
        return ResponseEntity.ok(ApiResponseUtil.success("Reverse geocode successful", response));
    }

    @GetMapping(AppRoutes.MapsController.DISTANCE_MATRIX)
    public ResponseEntity<ApiResponse<DistanceMatrixResponse>> distanceMatrix(@RequestParam String[] origins,
                                                                              @RequestParam String[] destinations) {
        DistanceMatrixResponse response = DistanceMatrixResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Distance matrix calculated", response));
    }

    @GetMapping(AppRoutes.MapsController.TRAFFIC_DATA)
    public ResponseEntity<ApiResponse<TrafficDataResponse>> trafficData(@RequestParam String routeId) {
        TrafficDataResponse response = TrafficDataResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Traffic data retrieved", response));
    }

    @GetMapping(AppRoutes.MapsController.ROAD_RESTRICTIONS)
    public ResponseEntity<ApiResponse<RoadRestrictionsResponse>> roadRestrictions(@RequestParam String areaCode) {
        RoadRestrictionsResponse response = RoadRestrictionsResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Road restrictions loaded", response));
    }

    @GetMapping(AppRoutes.MapsController.ROUTE_OPTIMIZATION)
    public ResponseEntity<ApiResponse<RouteOptimizationResponse>> optimizeRoute(@RequestParam String[] waypoints) {
        RouteOptimizationResponse response = RouteOptimizationResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Route optimization complete", response));
    }

    @GetMapping(AppRoutes.MapsController.GEO_FENCE)
    public ResponseEntity<ApiResponse<GeoFenceResponse>> getGeoFence(@RequestParam String regionId) {
        GeoFenceResponse response = GeoFenceResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Geo-fence fetched", response));
    }

    @PatchMapping(AppRoutes.MapsController.GEO_FENCE)
    public ResponseEntity<ApiResponse<GeoFenceResponse>> updateGeoFence(@RequestBody String geoJson) {
        GeoFenceResponse response = GeoFenceResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Geo-fence updated", response));
    }

    @GetMapping(AppRoutes.MapsController.ROUTE_PROFILE)
    public ResponseEntity<ApiResponse<RouteProfileResponse>> getRouteProfile(@RequestParam String pickup,
                                                                             @RequestParam String destination) {
        RouteProfileResponse response = RouteProfileResponse.builder().build();
        return ResponseEntity.ok(ApiResponseUtil.success("Route profile generated", response));
    }
}
