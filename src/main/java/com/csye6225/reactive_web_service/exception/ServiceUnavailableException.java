package com.csye6225.reactive_web_service.exception;

import org.springframework.http.HttpStatus;

public class ServiceUnavailableException extends BaseException{
    public ServiceUnavailableException(String message) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable");
    }

    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", cause);
    }
}