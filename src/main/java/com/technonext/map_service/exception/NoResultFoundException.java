package com.technonext.map_service.exception;

import com.technonext.map_service.common.enums.statusdict.MessageCodeProvider;
import lombok.Getter;

@Getter
public class NoResultFoundException extends RuntimeException {
    private String statusCode;
    public NoResultFoundException(String message) {
        super(message);
    }
    public NoResultFoundException(String message, String statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public NoResultFoundException(MessageCodeProvider provider) {
        super(provider.getMessage());
        this.statusCode = provider.getStatusCode();
    }
}
