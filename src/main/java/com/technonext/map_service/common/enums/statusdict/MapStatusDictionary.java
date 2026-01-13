package com.technonext.map_service.common.enums.statusdict;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MapStatusDictionary implements MessageCodeProvider {

    // Success code & messages
    MAP_DATA_FETCH_SUCCESS("106-001-0001-0", "Map Data fetched successfully"),


    // Error code & messages
    NO_SERVICE("106-001-1001-1", "No Service found"),
    OPERATION_FAILED("106-001-1002-1", "Operation failed"),
    NO_SEARCH_RESULT("106-001-1003-1", "No Results found"),;


    private final String statusCode;
    private final String message;
}

