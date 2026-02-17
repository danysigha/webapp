package com.csye6225.reactive_web_service.handler;

import com.csye6225.reactive_web_service.exception.BaseException;
import com.csye6225.reactive_web_service.types.ErrorResponse;
import org.springframework.core.codec.CodecException;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;
import reactor.core.publisher.Mono;

import java.time.Instant;

public class ErrorHandler {

    public static Mono<ServerResponse> handleError(Throwable error, String path) {
        HttpStatus status;
        String errorType;
        String message;

        if (error instanceof BaseException) {
            BaseException baseEx = (BaseException) error;
            status = baseEx.getStatus();
            errorType = baseEx.getErrorType();
            message = baseEx.getMessage();
        } else if (error instanceof UsernameNotFoundException) {
            status = HttpStatus.UNAUTHORIZED;
            errorType = "Unauthorized";
            message = "Authentication credentials are missing or invalid";
        } else if (error instanceof ServerWebInputException) {
            status = HttpStatus.BAD_REQUEST;
            errorType = "Bad Request";
            message = "Invalid request body or malformed JSON";
        } else if (error instanceof DecodingException || error instanceof CodecException) {
            status = HttpStatus.BAD_REQUEST;
            errorType = "Bad Request";
            message = "Malformed JSON in request body";
        } else if (error instanceof UnsupportedMediaTypeStatusException) {
            status = HttpStatus.UNSUPPORTED_MEDIA_TYPE;
            errorType = "Unsupported Media Type";
            message = "Content-Type must be application/json";
        } else {
            System.err.println("=== UNHANDLED EXCEPTION ===");
            System.err.println("Exception type: " + error.getClass().getName());
            System.err.println("Message: " + error.getMessage());
            if (error.getCause() != null) {
                System.err.println("Cause: " + error.getCause().getClass().getName());
                System.err.println("Cause message: " + error.getCause().getMessage());
            }
            error.printStackTrace();
            System.err.println("===========================");

            status = HttpStatus.INTERNAL_SERVER_ERROR;
            errorType = "Internal Server Error";
            message = "An unexpected error occurred";
        }

        ErrorResponse errorResponse = new ErrorResponse(
                errorType,
                message,
                Instant.now(),
                path);

        return ServerResponse
                .status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(errorResponse);
    }
}