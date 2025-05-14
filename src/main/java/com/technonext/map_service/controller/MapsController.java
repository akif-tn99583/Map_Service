package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.model.dto.response.ApiResponse;
import com.technonext.map_service.service.MapService;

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
public class MapsController {

    private final MapService mapService;

    @GetMapping(AppRoutes.MapsController.REVERSE_GEOCODE)
    public CompletableFuture<ApiResponse<?>> reverseGeocode(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "en") String language) {

        log.info("Reverse geocode request received for lat={}, lon={}, language={}", lat, lon, language);
        return mapService.getReverseGeocode(lat, lon, language);
    }

    @GetMapping(AppRoutes.MapsController.GEOCODE)
    public CompletableFuture<ApiResponse<?>> geocode(
            @RequestParam String query,
            @RequestParam(defaultValue = "en") String language,
            @RequestParam(defaultValue = "5") int limit) {

        log.info("Geocode request received for query={}, language={}, limit={}", query, language, limit);
        return mapService.getGeocode(query, language, limit);
    }

    @GetMapping(AppRoutes.MapsController.DISTANCE_MATRIX)
    public CompletableFuture<ApiResponse<?>> getDistanceMatrix(
            @RequestParam double fromLat,
            @RequestParam double fromLon,
            @RequestParam double toLat,
            @RequestParam double toLon,
            @RequestParam(defaultValue = "driving") String mode) {

        log.info("Distance matrix request received for from=({},{}), to=({},{}), mode={}",
                fromLat, fromLon, toLat, toLon, mode);
        return mapService.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode);
    }

    @GetMapping(AppRoutes.MapsController.DISTANCE_MATRIX_DETAILS)
    public CompletableFuture<ApiResponse<?>> getDistanceMatrixDetails(
            @RequestParam double fromLat,
            @RequestParam double fromLon,
            @RequestParam double toLat,
            @RequestParam double toLon,
            @RequestParam(defaultValue = "driving") String mode) {

        log.info("Distance matrix details request received for from=({},{}), to=({},{}), mode={}",
                fromLat, fromLon, toLat, toLon, mode);
        return mapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode);
    }
}