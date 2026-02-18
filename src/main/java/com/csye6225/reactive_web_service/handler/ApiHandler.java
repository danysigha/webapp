package com.csye6225.reactive_web_service.handler;

import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.csye6225.reactive_web_service.exception.UnauthorizedException;
import com.csye6225.reactive_web_service.exception.ValidationException;
// import com.csye6225.reactive_web_service.service.AuthService;
import com.csye6225.reactive_web_service.service.HealthCheckService;
import com.csye6225.reactive_web_service.service.UserService;
import com.csye6225.reactive_web_service.types.UserCreationRequest;
import com.csye6225.reactive_web_service.types.UserUpdateRequest;
import com.csye6225.reactive_web_service.util.CloudMetadataRetriever;

import org.springframework.http.HttpMethod;

import org.springframework.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiHandler {

    private final UserService userService;
    private final Validator validator;
    private final CloudMetadataRetriever cloudMetadataRetriever;

    // private final AuthService authService;
    private final HealthCheckService healthCheckService;

    public Mono<ServerResponse> createUser(ServerRequest request) {

        // Handle user creation
        return request.bodyToMono(UserCreationRequest.class)
                .flatMap(this::validate)
                .flatMap(userService::createUser)
                .flatMap(userResponse -> ServerResponse.status(201).header("Location", "/v1/user/self")
                        .bodyValue(userResponse))
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    public Mono<ServerResponse> getCurrentUser(ServerRequest request) {

        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(
                        Mono.error(new UnauthorizedException(
                                "Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    String username = principal.getName();
                    return userService.getCurrentUser(username);
                })
                .flatMap(userResponse -> ServerResponse.ok().bodyValue(userResponse))
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));

    }

    public Mono<ServerResponse> updateUser(ServerRequest request) {

        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException(
                        "Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    String username = principal.getName();

                    return request.bodyToMono(UserUpdateRequest.class)
                            .flatMap(updateRequest -> validateUpdate(updateRequest))
                            .flatMap(updateRequest -> userService.updateUser(username, updateRequest))
                            .then(ServerResponse.noContent().build());
                })
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    public Mono<ServerResponse> healthCheck(ServerRequest request) {

        // Check HTTP method - only GET allowed
        if (!request.method().equals(HttpMethod.GET)) {
            return ServerResponse.status(HttpStatus.METHOD_NOT_ALLOWED).build(); // No body
        }

        // Check for query parameters
        if (!request.queryParams().isEmpty()) {
            return ServerResponse.status(HttpStatus.BAD_REQUEST).build(); // No body
        }

        // Check for request body
        return request.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> {
                    if (!body.isEmpty()) {
                        return ServerResponse.status(HttpStatus.BAD_REQUEST).build(); // No body
                    }

                    return healthCheckService.performHealthCheck()
                            .then(ServerResponse.ok()
                                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                                    .header("Pragma", "no-cache")
                                    .build())
                            .onErrorResume(e -> {
                                log.error("Health check failed, returning 503: {}", e.getMessage());
                                return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE).build();
                            });

                });
    }

    public Mono<ServerResponse> getCloudMetadata(ServerRequest request) {
        // Check HTTP method - only GET allowed
        if (!request.method().equals(HttpMethod.GET)) {
            return ServerResponse.status(HttpStatus.METHOD_NOT_ALLOWED).build();
        }

        // Check for query parameters
        if (!request.queryParams().isEmpty()) {
            return ServerResponse.status(HttpStatus.BAD_REQUEST).build();
        }

        // Check for request body
        return request.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> {
                    if (!body.isEmpty()) {
                        return ServerResponse.status(HttpStatus.BAD_REQUEST).build();
                    }

                    return cloudMetadataRetriever.getMetadata()
                            .flatMap(metadata -> ServerResponse.ok()
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                                    .header("Pragma", "no-cache")
                                    .bodyValue(metadata))
                            .onErrorResume(error -> {
                                log.error("Cloud instance metadata retrieval failed, returning 503: {}", error.getMessage());
                                return ErrorHandler.handleError(error, request.path());
                            });
                });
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