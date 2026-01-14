package com.technonext.map_service.common.enums.statusdict;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PlacePopularityStatusDictionary implements MessageCodeProvider{

    PLACE_CREATED("106-003-0001-0", "Place created successfully"),
    PLACE_UPDATED("106-003-0002-0", "Place updated successfully"),
    PLACE_FETCHED("106-003-0003-0","Place fetched successfully"),
    PLACE_DELETED("106-003-0004-0","Place deleted successfully"),
    NO_SERVICE("106-003-1001-1", "No Service found"),
    OPERATION_FAILED("106-003-1002-1", "Operation failed"),
    NO_SEARCH_RESULT("106-003-1003-1", "No Results found"),;

    private final String statusCode;
    private final String message;
}
