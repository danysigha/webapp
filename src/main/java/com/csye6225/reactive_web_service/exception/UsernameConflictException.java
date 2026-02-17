package com.csye6225.reactive_web_service.exception;

import org.springframework.http.HttpStatus;

public class UsernameConflictException extends BaseException {
    public UsernameConflictException(String message) {
        super(message, HttpStatus.CONFLICT, "Conflict");
    }
}