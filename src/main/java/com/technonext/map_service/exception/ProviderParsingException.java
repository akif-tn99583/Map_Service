package com.technonext.map_service.exception;

public class ProviderParsingException extends RuntimeException {
    public ProviderParsingException(String message) { super(message); }
    public ProviderParsingException(String message, Throwable cause) { super(message, cause); }
}