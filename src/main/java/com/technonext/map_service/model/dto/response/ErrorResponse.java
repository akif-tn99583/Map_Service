package com.technonext.map_service.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import com.technonext.map_service.model.dto.response.base.MetaData;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    // Status/identification information
    private String status;
    private String errorKey;

    // Primary error information
    private String message;

    // Context information
    private String path;
    private String entityName;

    // Detailed/nested information
    private Map<String, String> errors;
    private MetaData meta;
}