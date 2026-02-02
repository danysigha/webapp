package com.csye6225.reactive_web_service.handler;

import java.security.Principal;
import java.time.Instant;

import org.springframework.core.codec.CodecException;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;

import com.csye6225.reactive_web_service.exception.ReadOnlyFieldException;
import com.csye6225.reactive_web_service.exception.UsernameConflictException;
import com.csye6225.reactive_web_service.exception.ValidationException;
import com.csye6225.reactive_web_service.service.AuthService;
import com.csye6225.reactive_web_service.service.HealthCheckService;
import com.csye6225.reactive_web_service.service.UserService;
import com.csye6225.reactive_web_service.types.AuthRequest;
import com.csye6225.reactive_web_service.types.ErrorResponse;
import com.csye6225.reactive_web_service.types.Greeting;
import com.csye6225.reactive_web_service.types.UserCreationRequest;
import com.csye6225.reactive_web_service.types.UserUpdateRequest;
import org.springframework.http.HttpMethod;

import org.springframework.validation.Validator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ApiHandler {

    private final UserService userService;
    private final Validator validator;

    private final AuthService authService;
    private final HealthCheckService healthCheckService;

    public Mono<ServerResponse> hello(ServerRequest request) {
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
        .body(BodyInserters.fromValue(new Greeting("Hello, from the secured endpoint!")));
    }

    public Mono<ServerResponse> authenticate(ServerRequest request) {
        return request.bodyToMono(AuthRequest.class)
                .flatMap(authService::authenticate)
                .flatMap(authResponse -> 
                    ServerResponse.ok().bodyValue(authResponse)
                )
                .onErrorResume(e -> 
                    ServerResponse.badRequest().bodyValue("Authentication failed: " + e.getMessage())
                );
    }

    public Mono<ServerResponse> createUser(ServerRequest request) {

        String path = request.path();

        // Handle user creation
        return request.bodyToMono(UserCreationRequest.class)
        .flatMap(this::validate)
        .flatMap(userService::createUser)
        .flatMap(userResponse -> 
            ServerResponse.status(201).bodyValue(userResponse)
        )
        .onErrorResume(UsernameConflictException.class, e ->
            buildErrorResponse(HttpStatus.CONFLICT, "Conflict", e.getMessage(), path)
        )
        .onErrorResume(ValidationException.class, e ->
            buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation Error", e.getMessage(), path)
        )
        .onErrorResume(e -> e instanceof DecodingException || e instanceof CodecException, e ->
            buildErrorResponse(
                HttpStatus.BAD_REQUEST, 
                "Bad Request", 
                "Malformed JSON in request body", 
                path
            )
        )
        .onErrorResume(UnsupportedMediaTypeStatusException.class, e ->
            buildErrorResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE, 
                "Unsupported Media Type", 
                "Content-Type must be application/json", 
                path
            )
        );
    }

    public Mono<ServerResponse> getCurrentUser(ServerRequest request) {
        String path = request.path();

        return request.principal()
                .cast(Principal.class)
                .flatMap(principal -> {
                    String username = principal.getName();
                    return userService.getCurrentUser(username);
                })
                .flatMap(userResponse -> 
                    ServerResponse.ok().bodyValue(userResponse)
                )
                .onErrorResume(UsernameNotFoundException.class, e ->
                    buildErrorResponse(
                        HttpStatus.NOT_FOUND, 
                        "Not Found", 
                        "User account not found", 
                        path
                    )
                )
                .switchIfEmpty(
                    buildErrorResponse(
                        HttpStatus.UNAUTHORIZED, 
                        "Unauthorized", 
                        "Authentication credentials are missing or invalid", 
                        path
                    )
                );
    }

    private Mono<ServerResponse> buildErrorResponse(
            HttpStatus status, 
            String error, 
            String message, 
            String path) {
        return ServerResponse.status(status).bodyValue(
            new ErrorResponse(error, message, Instant.now(), path)
        );
    }

    private Mono<UserCreationRequest> validate(UserCreationRequest request) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(request, "userRequest");
        validator.validate(request, errors);
        
        if (errors.hasErrors()) {
            // Collect all error messages
            String errorMessages = errors.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .reduce((msg1, msg2) -> msg1 + "; " + msg2)
                    .orElse("Validation failed");
            
            return Mono.error(new ValidationException(errorMessages));
        }
        
        return Mono.just(request);
    }

    // Add more handler methods as needed

    public Mono<ServerResponse> updateUser(ServerRequest request) {
        String path = request.path();

        return request.principal()
                .cast(Principal.class)
                .flatMap(principal -> {
                    String username = principal.getName();
                    
                    return request.bodyToMono(UserUpdateRequest.class)
                            .flatMap(updateRequest -> validateUpdate(updateRequest))
                            .flatMap(updateRequest -> userService.updateUser(username, updateRequest))
                            .then(ServerResponse.noContent().build());
                })
                .onErrorResume(ReadOnlyFieldException.class, e ->
                    buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", e.getMessage(), path)
                )
                .onErrorResume(ValidationException.class, e ->
                    buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", e.getMessage(), path)
                )
                .onErrorResume(UsernameNotFoundException.class, e ->
                    buildErrorResponse(HttpStatus.NOT_FOUND, "Not Found", "User account not found", path)
                )
                .onErrorResume(e -> e instanceof DecodingException || e instanceof CodecException, e ->
                    buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", "Malformed JSON in request body", path)
                )
                .onErrorResume(UnsupportedMediaTypeStatusException.class, e ->
                    buildErrorResponse(
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE, 
                        "Unsupported Media Type", 
                        "Content-Type must be application/json", 
                        path
                    )
                )
                .switchIfEmpty(
                    buildErrorResponse(
                        HttpStatus.UNAUTHORIZED, 
                        "Unauthorized", 
                        "Authentication credentials are missing or invalid", 
                        path
                    )
                );
    }


    public Mono<ServerResponse> healthCheck(ServerRequest request) {
        String path = request.path();
        
        // Check HTTP method - only GET allowed
        if (!request.method().equals(HttpMethod.GET)) {
            return buildErrorResponseWithCacheHeaders(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Method Not Allowed",
                "Only GET method is supported",
                path
            );
        }
        
        // Check for query parameters
        if (!request.queryParams().isEmpty()) {
            return buildErrorResponseWithCacheHeaders(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                "Query parameters are not allowed",
                path
            );
        }
        
        // Check for request body
        return request.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> {
                    if (!body.isEmpty()) {
                        return buildErrorResponseWithCacheHeaders(
                            HttpStatus.BAD_REQUEST,
                            "Bad Request",
                            "Request body is not allowed",
                            path
                        );
                    }
                    
                    // Perform health check (insert into database)
                    return healthCheckService.performHealthCheck()
                            .then(ServerResponse.ok()
                                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                                    .header("Pragma", "no-cache")
                                    .build())
                            .onErrorResume(e -> 
                                buildErrorResponseWithCacheHeaders(
                                    HttpStatus.SERVICE_UNAVAILABLE,
                                    "Service Unavailable",
                                    "Database connection failed",
                                    path
                                )
                            );
                });
    }

    // Helper method for error responses with cache headers
    private Mono<ServerResponse> buildErrorResponseWithCacheHeaders(
            HttpStatus status, 
            String error, 
            String message, 
            String path) {
        return ServerResponse.status(status)
                .header("Cache-Control", "no-cache, no-store, must-revalidate")
                .header("Pragma", "no-cache")
                .bodyValue(new ErrorResponse(error, message, Instant.now(), path));
    }

    private Mono<UserUpdateRequest> validateUpdate(UserUpdateRequest request) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(request, "userUpdateRequest");
        validator.validate(request, errors);
        
        if (errors.hasErrors()) {
            String errorMessages = errors.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .reduce((msg1, msg2) -> msg1 + "; " + msg2)
                    .orElse("Validation failed");
            
            return Mono.error(new ValidationException(errorMessages));
        }
        
        return Mono.just(request);
    }
}