package com.technonext.map_service.exception;

import com.technonext.map_service.model.common.ApiResponse;
import com.technonext.map_service.model.common.ErrorResponse;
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

import static com.technonext.map_service.common.enums.statusdict.GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR;
import static com.technonext.map_service.common.enums.statusdict.GlobalErrorStatusDictionary.VALIDATION_ERROR;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> validationErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));

        return buildErrorResponse(HttpStatus.BAD_REQUEST, VALIDATION_ERROR.getMessage(), VALIDATION_ERROR.getStatusCode(), request.getRequestURI(), validationErrors);
    }

    @ExceptionHandler(BadRequestAlertException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequestAlertException(BadRequestAlertException ex, HttpServletRequest request) {
        log.warn("Bad request: {} | Entity: {} | Key: {}", ex.getMessage(), ex.getEntityName(), ex.getErrorKey());
        return buildErrorResponse(ex.getStatus(), ex.getMessage(), ex.getErrorKey(), request.getRequestURI(), null, ex.getEntityName());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR.getMessage(), INTERNAL_SERVER_ERROR.getStatusCode(), request.getRequestURI(), null);
    }

    @ExceptionHandler(NoResultFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleServiceException(NoResultFoundException ex, HttpServletRequest request) {
        log.error("No Result error: {}", ex.getMessage(), ex);
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), ex.getStatusCode(), request.getRequestURI(), null);
    }


    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ApiResponse<Void>> handleServiceException(ServiceException ex, HttpServletRequest request) {
        log.error("Service error: {}", ex.getMessage(), ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex.getStatusCode(), request.getRequestURI(), null);
    }

    private ResponseEntity<ApiResponse<Void>> buildErrorResponse(HttpStatus status, String message, String statusCode, String path, Map<String, String> errors) {
        return buildErrorResponse(status, message, statusCode, path, errors, null);
    }

    private ResponseEntity<ApiResponse<Void>> buildErrorResponse(HttpStatus status, String message, String statusCode, String path, Map<String, String> errors, String entityName) {
        return ResponseEntity.status(status)
                .body(ApiResponse.<Void>builder()
                        .message(message)
                        .status(statusCode)
                        .errors(ErrorResponse.builder()
                                .path(path)
                                .fields(errors)
                                .entityName(entityName)
                                .build())
                        .build());
    }
}
