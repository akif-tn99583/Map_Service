// AnalyticsController.java
package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.common.enums.statusdict.AnalyticsStatusDictionary;
import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.model.dto.request.TripEventRequest;
import com.technonext.map_service.service.AnalyticsService;
import com.technonext.map_service.util.ApiResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping(AppRoutes.AnalyticsController.ROOT_URL)
@RequiredArgsConstructor
@Profile("api")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @PostMapping(AppRoutes.AnalyticsController.TRIP_EVENT)
    public ResponseEntity<ApiResponse<Void>> recordTripEvent(@Valid @RequestBody TripEventRequest request) {

        log.debug("Received trip event request");

        analyticsService.recordTripEvent(request);

        return ResponseEntity.ok(
                ApiResponseUtil.success(AnalyticsStatusDictionary.TRIP_EVENT_RECORD_SUCCESS, null)
        );
    }
}