package com.csye6225.reactive_web_service.exception;

import org.springframework.http.HttpStatus;

public class ReadOnlyFieldException extends BaseException {
    public ReadOnlyFieldException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "Bad Request");
    }
}

// Spring Exception Handling - The Big Picture
// When an exception is thrown in Spring, you have several ways to handle it:
// 1. Controller-Level (@ExceptionHandler) - Per Controller
// 2. Global Level (@RestControllerAdvice) - Across All Controllers
// 3. Reactive Error Handling (onErrorResume, onErrorMap) - In Reactive Streams