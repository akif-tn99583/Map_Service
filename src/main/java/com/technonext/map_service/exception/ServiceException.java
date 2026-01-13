package com.technonext.map_service.exception;

import com.technonext.map_service.common.enums.statusdict.MessageCodeProvider;
import lombok.Getter;

@Getter
public class ServiceException extends RuntimeException {
    private String statusCode;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public ServiceException(String message, String statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public ServiceException(String message, String statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public ServiceException(MessageCodeProvider messageCodeProvider) {
        super(messageCodeProvider.getMessage());
        this.statusCode = messageCodeProvider.getStatusCode();
    }
}