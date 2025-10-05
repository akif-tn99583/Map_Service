package com.technonext.map_service.model.common;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponse<T> {
    private String status;
    private String message;
    private T data;
    private ErrorResponse errors;
    private MetaData meta;
}