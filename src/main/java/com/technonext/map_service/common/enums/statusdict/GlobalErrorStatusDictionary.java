package com.technonext.map_service.common.enums.statusdict;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GlobalErrorStatusDictionary implements MessageCodeProvider {

    // Error code & messages
    VALIDATION_ERROR("999-000-0001-1", "Validation error"),
    INTERNAL_SERVER_ERROR("999-000-0002-1", "Something went wrong. Please try again"),
    RATE_LIMIT_EXCEEDED("999-000-0003-1", "Too many requests. Try again later"),
    RESEND_TOO_SOON("999-000-0004-1", "Please wait before requesting a new OTP"),
    REDIS_ERROR("999-000-0005-1", "Something went wrong. Please try again"),
    DATABASE_ACCESS_ERROR("999-000-0006-1", "Something went wrong. Please try again"),
    DATA_SAVE_FAILED("999-000-0007-1", "Failed to save data"),
    DATA_UPDATE_FAILED("999-000-0008-1", "Failed to update data"),
    DATA_DELETE_FAILED("999-000-0009-1", "Failed to delete data"),
    DATA_NOT_FOUND("999-000-0010-1", "Data not found"),
    INVALID_FILE_UPLOAD("999-000-0011-1", "Could not store file. Please try again"),
    BAD_REQUEST("999-000-0012-1", "Bad Request"),
    CONFLICT("999-000-0013-1", "Conflict"),
    SERVICE_UNAVAILABLE("999-000-0014-1", "Service Unavailable"),
    UNAUTHORIZED("999-000-0015-1", "Unauthorized Access"),
    ACCESS_DENIED("999-000-0016-1", "Access denied"),
    REQUEST_SIZE_EXCEEDED("999-000-0017-1", "Request size limit exceeded"),
    FILE_SIZE_EXCEEDED("999-000-0018-1", "File size limit exceeded");

    private final String statusCode;
    private final String message;
}

