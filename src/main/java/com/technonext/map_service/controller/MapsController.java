package com.technonext.map_service.controller;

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
@RequestMapping("/api/maps")
@RequiredArgsConstructor
@Slf4j
public class MapsController {

    private final MapService mapService;

    @GetMapping("/reverse-geocode")
    public CompletableFuture<ApiResponse<?>> reverseGeocode(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "en") String language) {

        log.info("Reverse geocode request received for lat={}, lon={}, language={}", lat, lon, language);
        return mapService.getReverseGeocode(lat, lon, language);
    }
}