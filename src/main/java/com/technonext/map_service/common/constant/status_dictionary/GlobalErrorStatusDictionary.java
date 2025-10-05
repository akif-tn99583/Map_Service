package com.technonext.map_service.common.constant.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Global error related status codes & messages.
 */
@Getter
@RequiredArgsConstructor
public enum GlobalErrorStatusDictionary {

    // Success code & messages
    // (None defined for global errors)

    // Error code & messages
    VALIDATION_ERROR(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0000-1", "Validation error"),
    INTERNAL_SERVER_ERROR(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0001-1", "Unexpected error for data processing."),
    RATE_LIMIT_EXCEEDED(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0002-1", "Too many requests. Try again later"),
    RESEND_TOO_SOON(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0003-1", "Please wait before requesting a new OTP"),
    REDIS_ERROR(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0004-1", "Something went wrong. Please try again"),
    DATABASE_ACCESS_ERROR(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0005-1", "Something went wrong. Please try again"),
    ENTITY_NOT_FOUND(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0006-1", "Record not found"),
    INVALID_ARGUMENT(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0007-1", "Method Arguments are invalid"),
    BAD_REQUEST(StatusCodePrefix.GLOBAL_ERROR + "-" + StatusCodePrefix.COMMON + "-0008-1", "Bad Request");

    private final String statusCode;
    private final String message;
}