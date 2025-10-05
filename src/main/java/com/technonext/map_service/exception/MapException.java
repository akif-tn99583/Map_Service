package com.technonext.map_service.exception;

import lombok.Getter;

@Getter
public class MapException extends CommonException {

    public MapException(String message, String errorCode) {
        super(message, errorCode);
    }
}
