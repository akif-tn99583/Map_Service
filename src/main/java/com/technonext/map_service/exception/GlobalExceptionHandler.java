package com.technonext.map_service.exception;

import com.technonext.map_service.model.dto.response.ErrorResponse;
import com.technonext.map_service.model.dto.response.base.MetaData;
import com.technonext.map_service.util.DateTimeUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> validationErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));

        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation error", "VALIDATION_ERROR", request.getRequestURI(), validationErrors);
    }

    @ExceptionHandler(BadRequestAlertException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestAlertException(BadRequestAlertException ex, HttpServletRequest request) {
        log.warn("Bad request: {} | Entity: {} | Key: {}", ex.getMessage(), ex.getEntityName(), ex.getErrorKey());
        return buildErrorResponse(ex.getStatus(), ex.getMessage(), ex.getErrorKey(), request.getRequestURI(), null, ex.getEntityName());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.", "INTERNAL_SERVER_ERROR", request.getRequestURI(), null);
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message, String errorKey, String path, Map<String, String> errors) {
        return buildErrorResponse(status, message, errorKey, path, errors, null);
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message, String errorKey, String path, Map<String, String> errors, String entityName) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.builder()
                        .status(status.name())
                        .message(message)
                        .errorKey(errorKey)
                        .path(path)
                        .entityName(entityName)
                        .errors(errors)
                        .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                        .build());
    }
}
