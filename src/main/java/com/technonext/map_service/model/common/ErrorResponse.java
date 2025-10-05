package com.technonext.map_service.model.common;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ErrorResponse {
    private String path;
    private String entityName;

    // Detailed/nested information
    private Map<String, String> fields;
}