package com.technonext.map_service.common.enums.statusdict;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PlacePopularityStatusDictionary implements MessageCodeProvider{

    PLACE_POPULARITY_CREATED("106-003-0001-0", "Place created successfully"),
    PLACE_POPULARITY_UPDATED("106-003-0002-0", "Place updated successfully"),
    PLACE_POPULARITY_FETCHED("106-003-0003-0","Place fetched successfully"),
    PLACE_POPULARITY_DELETED("106-003-0004-0","Place deleted successfully"),
    OPERATION_FAILED("106-003-1001-1", "Operation failed"),
    NO_PLACE_POPULARITY_FOUND("106-003-1002-1", "No Place found"),;

    private final String statusCode;
    private final String message;
}
