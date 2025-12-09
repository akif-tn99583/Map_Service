package com.technonext.map_service.exception;

import java.io.Serial;

public class ElasticsearchOperationException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 8035128723665183617L;

    public ElasticsearchOperationException() {
        super();
    }

    public ElasticsearchOperationException(String message) {
        super(message);
    }

    public ElasticsearchOperationException(Throwable cause) {
        super(cause);
    }

    public ElasticsearchOperationException(String message, Throwable cause) {
        super(message, cause);
    }

    public ElasticsearchOperationException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
