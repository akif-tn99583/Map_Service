package com.technonext.map_service.common.enums.statusdict;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PlacePopularitySyncStatusDictionary implements MessageCodeProvider {

    PLACE_POPULARITY_SYNC_SUCCESS("106-004-0001-0", "Place popularity sync success"),
    PLACE_POPULARITY_SYNC_FAILURE("106-004-1001-1", "Place popularity sync failure");

    private final String statusCode;
    private final String message;
}
