package com.technonext.map_service.common.enums.statusdict;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MigrationStatusDictionary implements MessageCodeProvider {

    PLACE_MIGRATION_COMPLETED_SUCCESS("106-002-0001-0", "Place migration completed successfully");

    private final String statusCode;
    private final String message;
}
