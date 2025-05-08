package com.technonext.map_service.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import com.technonext.map_service.model.dto.response.base.MetaData;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private String status;
    private String message;
    private T data;
    private ErrorResponse errors;
    private MetaData meta;
}