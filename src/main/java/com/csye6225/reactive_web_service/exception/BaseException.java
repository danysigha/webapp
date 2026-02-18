package com.csye6225.reactive_web_service.exception;

import org.springframework.http.HttpStatus;

public abstract class BaseException extends RuntimeException {
    private final HttpStatus status;
    private final String errorType;

    public BaseException(String message, HttpStatus status, String errorType) {
        super(message);
        this.status = status;
        this.errorType = errorType;
    }

    public BaseException(String message, HttpStatus status, String errorType, Throwable cause) {
        super(message, cause);  // Throwable.cause is set here
        this.status = status;
        this.errorType = errorType;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorType() {
        return errorType;
    }
}