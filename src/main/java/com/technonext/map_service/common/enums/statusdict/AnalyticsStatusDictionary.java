package com.technonext.map_service.common.enums.statusdict;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AnalyticsStatusDictionary implements MessageCodeProvider{

    TRIP_EVENT_RECORD_SUCCESS("106-005-0001-0", "Trip event recorded successfully");

    private final String statusCode;
    private final String message;
}
