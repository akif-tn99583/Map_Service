package com.technonext.map_service.controller;

import com.technonext.map_service.common.constant.AppRoutes;
import com.technonext.map_service.common.enums.statusdict.MigrationStatusDictionary;
import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.service.DataManagementService;
import com.technonext.map_service.util.ApiResponseUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(AppRoutes.DataManageController.DATA_MANAGE_URL)
@Profile("api")
@Tag(name = "Data Manage API", description = "Endpoints for data maintenance")
public class DataManagementController {
    private final DataManagementService dataManagementService;

    @PutMapping(AppRoutes.DataManageController.MIGRATE_PLACES)
    public ResponseEntity<ApiResponse<Object>> migratePlaces(@RequestParam(required = false) Boolean whole) {
        if (Boolean.TRUE.equals(whole)) {
            dataManagementService.migrateWholeMapLocationsToElastic();
        } else {
            dataManagementService.migrateMapLocationsToElasticAsync();
        }

        return ResponseEntity.ok(ApiResponseUtil.success(MigrationStatusDictionary.PLACE_MIGRATION_COMPLETED_SUCCESS, null));
    }
}
