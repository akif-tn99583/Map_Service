package com.technonext.map_service.util;

import com.technonext.map_service.common.enums.statusdict.MapStatusDictionary;
import com.technonext.map_service.common.enums.statusdict.MessageCodeProvider;
import com.technonext.map_service.common.enums.statusdict.MigrationStatusDictionary;
import com.technonext.map_service.common.enums.response.InternalResponseStatus;
import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.model.common.MetaData;


import java.time.Instant;

public class ApiResponseUtil {

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .status(InternalResponseStatus.SUCCESS.name())
                .message(message)
                .data(data)
                .meta(buildMeta())
                .build();
    }

    public static <T> ApiResponse<T> success(MessageCodeProvider dictionary, T data) {
        return ApiResponse.<T>builder()
                .status(dictionary.getStatusCode())
                .message(dictionary.getMessage())
                .data(data)
                .meta(buildMeta())
                .build();
    }

    public static ApiResponse<Void> success(String message) {
        return success(message, null);
    }

    public static <T> ApiResponse<T> failure(String message, T data) {
        return ApiResponse.<T>builder()
                .status(InternalResponseStatus.FAILED.name())
                .message(message)
                .data(data)
                .meta(buildMeta())
                .build();
    }

    private static MetaData buildMeta() {
        return MetaData.builder()
                .timestamp(Instant.now().toString())
                .build();
    }
}
