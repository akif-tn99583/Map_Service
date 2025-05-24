package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.dto.response.ApiResponse;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteDto;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.service.TNMapService;
import com.technonext.map_service.util.ApiResponseUtil;
import com.technonext.map_service.util.TNMapConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapServiceImpl implements MapService {

    private final TNMapService tnMapService;
    private final TNMapConverter tnMapConverter;

    private static final int TIMEOUT_SECONDS = 30;

    @Override
    public ApiResponse<LocationMarker> getReverseGeocode(double lat, double lon, String language) {
        try {
            log.info("Getting reverse geocode for lat={}, lon={}, language={}", lat, lon, language);

            CompletableFuture<LocationMarker> future = tnMapService.reverseGeocode(lat, lon, language)
                    .thenApply(tnMapConverter::fromReverseGeocode);

            LocationMarker result = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            log.info("Successfully retrieved reverse geocode data for lat={}, lon={}", lat, lon);
            return ApiResponseUtil.success("success", result);

        } catch (Exception e) {
            log.error("Error in getReverseGeocode for lat={}, lon={}: {}", lat, lon, e.getMessage(), e);
            throw new RuntimeException("Failed to get reverse geocode information", e);
        }
    }

    @Override
    public ApiResponse<List<LocationMarker>> getGeocode(String query, String language, int limit) {
        try {
            log.info("Getting geocode for query={}, language={}, limit={}", query, language, limit);

            CompletableFuture<List<LocationMarker>> future = tnMapService.geocode(query, language, limit)
                    .thenApply(tnMapConverter::fromGeocode);

            List<LocationMarker> result = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            log.info("Successfully retrieved geocode data for query={}", query);
            return ApiResponseUtil.success("success", result);

        } catch (Exception e) {
            log.error("Error in getGeocode for query={}: {}", query, e.getMessage(), e);
            throw new RuntimeException("Failed to get geocode information", e);
        }
    }

    @Override
    public ApiResponse<List<RouteDto>> getDistanceMatrixDetails(double fromLat, double fromLon, double toLat, double toLon, String mode) {
        try {
            log.info("Getting distance matrix details from lat={}, lon={} to lat={}, lon={}, mode={}",
                    fromLat, fromLon, toLat, toLon, mode);

            CompletableFuture<List<RouteDto>> future = tnMapService.getDistanceMatrixDetails(fromLat, fromLon, toLat, toLon, mode)
                    .thenApply(tnMapConverter::fromDistanceMatrixDetails);

            List<RouteDto> result = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            log.info("Successfully retrieved and converted {} route(s)", result.size());
            return ApiResponseUtil.success("success", result);

        } catch (Exception e) {
            log.error("Error in getDistanceMatrixDetails: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get distance matrix details", e);
        }
    }

//    @Override
//    public DistanceMatrixResult getDistanceMatrix(double fromLat, double fromLon, double toLat, double toLon, String mode) {
//        try {
//            log.info("Getting distance matrix from lat={}, lon={} to lat={}, lon={}, mode={}",
//                    fromLat, fromLon, toLat, toLon, mode);
//
//            CompletableFuture<DistanceMatrixResult> future = tnMapService.getDistanceMatrix(fromLat, fromLon, toLat, toLon, mode);
//
//            DistanceMatrixResult result = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
//
//            log.info("Successfully retrieved distance matrix data");
//            return result;
//
//        } catch (Exception e) {
//            log.error("Error in getDistanceMatrix: {}", e.getMessage(), e);
//            throw new RuntimeException("Failed to get distance matrix information", e);
//        }
//    }
}