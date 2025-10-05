package com.technonext.map_service.exception;

import lombok.Getter;

@Getter
public abstract class CommonException extends Exception implements ErrorCodeProvider {
    private final String errorCode;

    protected CommonException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    protected CommonException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}