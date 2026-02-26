package com.csye6225.reactive_web_service.handler;

import com.csye6225.reactive_web_service.exception.BaseException;
import com.csye6225.reactive_web_service.types.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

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

@Slf4j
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
            log.error("Cloud instance metadata retrieval failed, returning 503: {}",
                    error.getMessage(), error); // add the error as the third arg to get stack trace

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
            log.error("=== UNHANDLED EXCEPTION ===");
            log.error("Exception type: " + error.getClass().getName());
            log.error("Message: " + error.getMessage());
            if (error.getCause() != null) {
                log.error("Cause: " + error.getCause().getClass().getName());
                log.error("Cause message: " + error.getCause().getMessage());
            }

            status = HttpStatus.INTERNAL_SERVER_ERROR;
            errorType = "Internal Server Error";
            message = "An unexpected error occurred";
        }

        ErrorResponse errorResponse = new ErrorResponse(
                errorType,
                message,
                Instant.now(),
                path);

        var responseSpec = ServerResponse
                .status(status)
                .contentType(MediaType.APPLICATION_JSON);
        
        // Add WWW-Authenticate header for 401 Unauthorized responses
        if (status == HttpStatus.UNAUTHORIZED) {
            responseSpec = responseSpec.header("WWW-Authenticate", "Basic realm=\"Access to course catalog\"");
        }
        
        return responseSpec.bodyValue(errorResponse);
    }
}