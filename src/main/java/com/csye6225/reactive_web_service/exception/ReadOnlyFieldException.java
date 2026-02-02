package com.csye6225.reactive_web_service.exception;

public class ReadOnlyFieldException extends RuntimeException {
    public ReadOnlyFieldException(String message) {
        super(message);
    }
}
