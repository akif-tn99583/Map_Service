package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.common.constant.MessageConstants;
import com.technonext.map_service.common.enums.statusdict.PlacePopularitySyncStatusDictionary;
import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.service.PlacePopularitySyncService;
import com.technonext.map_service.util.ApiResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(AppRoutes.PlacePopularitySyncController.ROOT_URL)
@RequiredArgsConstructor
@Profile("api")
@Tag(
        name = "Place Popularity Sync API",
        description = "Admin and ops APIs for sync operations of place popularity"
)
public class PlacePopularitySyncController {

    private final PlacePopularitySyncService syncService;

    @Operation(summary = "Sync pending popularity updates")
    @PostMapping(AppRoutes.PlacePopularitySyncController.SYNC_PENDING)
    public ResponseEntity<ApiResponse<Void>> syncPending() {
        syncService.syncPending();
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        PlacePopularitySyncStatusDictionary.PLACE_POPULARITY_SYNC_SUCCESS, null
                )
        );
    }

    @Operation(summary = "Sync popularity for a single place")
    @PostMapping(AppRoutes.PlacePopularitySyncController.SYNC_BY_PLACE_ID)
    public ResponseEntity<ApiResponse<Void>> syncByPlaceId(
            @PathVariable String placeId) {
        syncService.syncByPlaceId(placeId);
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        PlacePopularitySyncStatusDictionary.PLACE_POPULARITY_SYNC_SUCCESS, null
                )
        );
    }

    @Operation(summary = "Force sync popularity for all places")
    @PostMapping(AppRoutes.PlacePopularitySyncController.SYNC_ALL)
    public ResponseEntity<ApiResponse<Void>> syncAll() {

        syncService.syncAll();
        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        PlacePopularitySyncStatusDictionary.PLACE_POPULARITY_SYNC_SUCCESS, null
                )
        );
    }
}
