package com.csye6225.reactive_web_service.exception;

import org.springframework.http.HttpStatus;

public class CourseConflictException extends BaseException {

    public CourseConflictException(String message) {
        super(message, HttpStatus.CONFLICT, "Conflict");
    }
}
