package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.common.constant.MessageConstants;
import com.technonext.map_service.common.enums.statusdict.PlacePopularityStatusDictionary;
import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.model.common.PaginatedResponse;
import com.technonext.map_service.model.dto.request.PlaceCreateRequest;
import com.technonext.map_service.model.dto.request.PlaceUpdateRequest;
import com.technonext.map_service.model.dto.response.PlaceResponse;
import com.technonext.map_service.service.PlacePopularityService;
import com.technonext.map_service.util.ApiResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Slf4j
@Profile("api")
@Tag(
        name = "Place Management API",
        description = "Admin and ops APIs for managing places"
)
public class PlacePopularityController {

    private final PlacePopularityService placeManagementService;

    @Operation(summary = "Create Place")
    @PostMapping(AppRoutes.PlaceManagementController.CREATE)
    public ResponseEntity<ApiResponse<PlaceResponse>> create(
            @Valid @RequestBody PlaceCreateRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        PlacePopularityStatusDictionary.PLACE_CREATED,
                        placeManagementService.create(request)
                )
        );
    }

    @Operation(summary = "Update Place")
    @PutMapping(AppRoutes.PlaceManagementController.UPDATE)
    public ResponseEntity<ApiResponse<PlaceResponse>> update(
            @PathVariable String placeId,
            @Valid @RequestBody PlaceUpdateRequest request) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        PlacePopularityStatusDictionary.PLACE_UPDATED,
                        placeManagementService.update(placeId, request)
                )
        );
    }

    @Operation(summary = "Get Place By PlaceId")
    @GetMapping(AppRoutes.PlaceManagementController.GET_BY_PLACE_ID)
    public ResponseEntity<ApiResponse<PlaceResponse>> getByPlaceId(
            @PathVariable String placeId) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        PlacePopularityStatusDictionary.PLACE_FETCHED,
                        placeManagementService.getByPlaceId(placeId)
                )
        );
    }

    @Operation(summary = "Get All Places")
    @GetMapping(AppRoutes.PlaceManagementController.GET_ALL)
    public ResponseEntity<ApiResponse<PaginatedResponse<PlaceResponse>>> getAll(
            @RequestParam(required = false) String query,
            @PageableDefault Pageable pageable) {

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        PlacePopularityStatusDictionary.PLACE_FETCHED,
                        placeManagementService.getAll(pageable, query)
                )
        );
    }

    @Operation(summary = "Delete Place By PlaceId")
    @DeleteMapping(AppRoutes.PlaceManagementController.DELETE_BY_PLACE_ID)
    public ResponseEntity<ApiResponse<Void>> deleteByPlaceId(
            @PathVariable String placeId) {

        placeManagementService.deleteByPlaceId(placeId);

        return ResponseEntity.ok(
                ApiResponseUtil.success(
                        PlacePopularityStatusDictionary.PLACE_DELETED,
                        null
                )
        );
    }
}
