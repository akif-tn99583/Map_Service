package com.technonext.map_service.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FieldError {
    private String code;
    private String message;
    private Object rejectedValue;
    private String location;
    private String errorCategory;
    private String resourceType;
    private String resourceId;
    private String errorLevel;
    private String developerMessage;
}
