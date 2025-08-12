package com.technonext.map_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BadRequestAlertException extends RuntimeException {
    private final String entityName;
    private final String errorKey;
    private final HttpStatus status;

    public BadRequestAlertException(String message, String entityName, String errorKey) {
        this(message, entityName, errorKey, HttpStatus.BAD_REQUEST);
    }

    public BadRequestAlertException(String message, String entityName, String errorKey, HttpStatus status) {
        super(message);
        this.entityName = entityName;
        this.errorKey = errorKey;
        this.status = status;
    }
}
