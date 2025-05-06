package com.technonext.map_service.controller;

import com.technonext.map_service.constant.AppRoutes;
import com.technonext.map_service.dto.response.*;
import com.technonext.map_service.service.MapService;
import lombok.RequiredArgsConstructor;
import com.technonext.map_service.service.MapsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(AppRoutes.ROOT_URL)
@RequiredArgsConstructor
@RequestMapping(AppRoutes.MapsController.ROOT_URL)
public class MapsController {

//    private final MapService mapService;

    @GetMapping(AppRoutes.MapsController.PLACES_SEARCH)
    public PlaceSearchResponse searchPlace(@RequestParam String query) {
        // Dummy response
        return PlaceSearchResponse.builder().build();
    }

    @GetMapping(AppRoutes.MapsController.DIRECTIONS)
    public DirectionsResponse getDirections(@RequestParam String from, @RequestParam String to) {
        // Dummy response
        return DirectionsResponse.builder().build();
    }

    @GetMapping(AppRoutes.MapsController.REVERSE_GEOCODE)
    public ReverseGeocodeResponse reverseGeocode(@RequestParam double lat, @RequestParam double lon) {
        // Dummy response
        return ReverseGeocodeResponse.builder().build();
    }

    @GetMapping(AppRoutes.MapsController.DISTANCE_MATRIX)
    public DistanceMatrixResponse distanceMatrix(@RequestParam String[] origins, @RequestParam String[] destinations) {
        // Dummy response
        return DistanceMatrixResponse.builder().build();
    }

    @GetMapping(AppRoutes.MapsController.TRAFFIC_DATA)
    public TrafficDataResponse trafficData(@RequestParam String routeId) {
        // Dummy response
        return TrafficDataResponse.builder().build();
    }

    @GetMapping(AppRoutes.MapsController.ROAD_RESTRICTIONS)
    public RoadRestrictionsResponse roadRestrictions(@RequestParam String areaCode) {
        // Dummy response
        return RoadRestrictionsResponse.builder().build();
    }

    @GetMapping(AppRoutes.MapsController.ROUTE_OPTIMIZATION)
    public RouteOptimizationResponse optimizeRoute(@RequestParam String[] waypoints) {
        // Dummy response
        return RouteOptimizationResponse.builder().build();
    }

    @GetMapping(AppRoutes.MapsController.GEO_FENCE)
    public GeoFenceResponse getGeoFence(@RequestParam String regionId) {
        // Dummy response
        return GeoFenceResponse.builder().build();
    }

    @PatchMapping(AppRoutes.MapsController.GEO_FENCE)
    public GeoFenceResponse updateGeoFence(@RequestBody String geoJson) {
        // Dummy response
        return GeoFenceResponse.builder().build();
    }

    @GetMapping(AppRoutes.MapsController.ROUTE_PROFILE)
    public RouteProfileResponse getRouteProfile(@RequestParam String pickup, @RequestParam String destination) {
        // Dummy response
        return RouteProfileResponse.builder().build();
    }
    private final MapsService mapsService;
}
