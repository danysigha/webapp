package com.csye6225.reactive_web_service.handler;

import java.security.Principal;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.http.codec.multipart.Part;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.csye6225.reactive_web_service.exception.BadRequestException;
import com.csye6225.reactive_web_service.exception.UnauthorizedException;
import com.csye6225.reactive_web_service.service.CourseService;
import com.csye6225.reactive_web_service.service.HealthCheckService;
import com.csye6225.reactive_web_service.service.SyllabusService;
import com.csye6225.reactive_web_service.service.UserService;
import com.csye6225.reactive_web_service.types.CourseCreationRequest;
import com.csye6225.reactive_web_service.types.CourseUpdateRequest;
import com.csye6225.reactive_web_service.types.UserCreationRequest;
import com.csye6225.reactive_web_service.types.UserUpdateRequest;
import com.csye6225.reactive_web_service.util.CloudMetadataRetriever;
import com.csye6225.reactive_web_service.util.ValidationUtil;

import org.springframework.http.HttpMethod;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiHandler {
    private final UserService userService;
    private final CourseService courseService;
    private final SyllabusService syllabusService;
    private final CloudMetadataRetriever cloudMetadataRetriever;
    private final ValidationUtil validationUtil;
    private final HealthCheckService healthCheckService;

    public Mono<ServerResponse> createUser(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());

        // Handle user creation
        return request.bodyToMono(UserCreationRequest.class)
                .flatMap(userCreationRequest -> validationUtil.validate(userCreationRequest, "userCreationRequest"))
                .flatMap(userService::createUser)
                .flatMap(userResponse -> {
                    log.info("User created successfully: {}", userResponse.getUsername());
                    return ServerResponse.status(201).header("Location", "/v1/user/self")
                            .bodyValue(userResponse);
                })
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    public Mono<ServerResponse> getCurrentUser(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());

        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(
                        Mono.error(new UnauthorizedException(
                                "Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    String username = principal.getName();
                    log.debug("Fetching user information for: {}", username);
                    return userService.getCurrentUser(username);
                })
                .flatMap(userResponse -> {
                    log.info("User information retrieved successfully: {}", userResponse.getUsername());
                    return ServerResponse.ok().bodyValue(userResponse);
                })
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));

    }

    public Mono<ServerResponse> updateUser(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());

        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException(
                        "Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    String username = principal.getName();
                    log.debug("Updating user information for: {}", username);

                    return request.bodyToMono(UserUpdateRequest.class)
                            .flatMap(updateRequest -> validationUtil.validate(updateRequest, "userUpdateRequest"))
                            .flatMap(updateRequest -> userService.updateUser(username, updateRequest))
                            .then(ServerResponse.noContent().build())
                            .doOnSuccess(response -> log.info("User updated successfully: {}", username));
                })
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    public Mono<ServerResponse> validateEmail(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());

        try {
            String email = request.queryParam("email")
                    .orElseThrow(() -> new BadRequestException("Email query parameter is required"));
            String tokenParam = request.queryParam("token")
                    .orElseThrow(() -> new BadRequestException("Token query parameter is required"));

            java.util.UUID token = java.util.UUID.fromString(tokenParam);

            log.debug("Validating email: {} with token: {}", email, token);
            return userService.validateEmail(email, token)
                    .then(ServerResponse.ok().build())
                    .doOnSuccess(response -> log.info("Email validation successful for: {}", email))
                    .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
        } catch (IllegalArgumentException | BadRequestException e) {
            log.warn("Email validation request rejected: {}", e.getMessage());
            return ErrorHandler.handleError(new BadRequestException(e.getMessage()), request.path());
        }
    }

    public Mono<ServerResponse> healthCheck(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());

        // Check HTTP method - only GET allowed
        if (!request.method().equals(HttpMethod.GET)) {
            log.warn("Health check request rejected: invalid HTTP method - {}", request.method());
            return ServerResponse.status(HttpStatus.METHOD_NOT_ALLOWED).build(); // No body
        }

        // Check for query parameters
        if (!request.queryParams().isEmpty()) {
            log.warn("Health check request rejected: unexpected query parameters");
            return ServerResponse.status(HttpStatus.BAD_REQUEST).build(); // No body
        }

        // Check for request body
        return request.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> {
                    if (!body.isEmpty()) {
                        log.warn("Health check request rejected: unexpected request body");
                        return ServerResponse.status(HttpStatus.BAD_REQUEST).build(); // No body
                    }

                    log.debug("Performing database health check");
                    return healthCheckService.performHealthCheck()
                            .then(ServerResponse.ok()
                                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                                    .header("Pragma", "no-cache")
                                    .build())
                            .doOnSuccess(response -> log.info("Health check completed successfully"))
                            .onErrorResume(e -> {
                                log.error("Health check failed - returning 503 Service Unavailable", e);
                                return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE).build();
                            });

                });
    }

    public Mono<ServerResponse> getCloudMetadata(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());

        // Check HTTP method - only GET allowed
        if (!request.method().equals(HttpMethod.GET)) {
            log.warn("Cloud metadata request rejected: invalid HTTP method - {}", request.method());
            return ServerResponse.status(HttpStatus.METHOD_NOT_ALLOWED).build();
        }

        // Check for query parameters
        if (!request.queryParams().isEmpty()) {
            log.warn("Cloud metadata request rejected: unexpected query parameters");
            return ServerResponse.status(HttpStatus.BAD_REQUEST).build();
        }

        // Check for request body
        return request.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(body -> {
                    if (!body.isEmpty()) {
                        log.warn("Cloud metadata request rejected: unexpected request body");
                        return ServerResponse.status(HttpStatus.BAD_REQUEST).build();
                    }

                    log.debug("Retrieving cloud instance metadata");
                    return cloudMetadataRetriever.getMetadata()
                            .flatMap(metadata -> {
                                log.info("Cloud instance metadata retrieved successfully");
                                return ServerResponse.ok()
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .header("Cache-Control", "no-cache, no-store, must-revalidate")
                                        .header("Pragma", "no-cache")
                                        .bodyValue(metadata);
                            })
                            .onErrorResume(error -> {
                                log.error("Failed to retrieve cloud instance metadata", error);
                                return ErrorHandler.handleError(error, request.path());
                            });
                });
    }

    public Mono<ServerResponse> getAllCourses(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());

        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException(
                        "Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    log.debug("Fetching all courses for user: {}", principal.getName());
                    return courseService.getCourses()
                            .flatMap(courses -> {
                                log.info("Courses retrieved successfully - count: {}", courses.size());
                                return ServerResponse.ok()
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .bodyValue(courses);
                            });
                })
                .onErrorResume(error -> {
                    log.error("Failed to retrieve courses", error);
                    return ErrorHandler.handleError(error, request.path());
                });
    }

    public Mono<ServerResponse> getCourse(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());
        String courseId = request.pathVariable("course_id");

        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException(
                        "Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    log.debug("Fetching course: {}", courseId);
                    return courseService.getCourse(courseId)
                            .flatMap(course -> {
                                log.info("Course retrieved successfully - ID: {}, Title: {}", courseId, course.getTitle());
                                return ServerResponse.ok()
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .bodyValue(course);
                            });
                })
                .onErrorResume(error -> {
                    log.error("Failed to retrieve course: {}", courseId, error);
                    return ErrorHandler.handleError(error, request.path());
                });
    }

    public Mono<ServerResponse> createCourse(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());

        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(
                        Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    log.debug("Creating new course");
                    return request.bodyToMono(CourseCreationRequest.class)
                            .flatMap(courseCreationRequest -> validationUtil.validate(courseCreationRequest,
                                    "courseCreationRequest"))
                            .flatMap(courseService::createCourse)
                            .flatMap(courseResponse -> {
                                log.info("Course created successfully - ID: {}, Title: {}", courseResponse.getId(), courseResponse.getTitle());
                                return ServerResponse.status(201)
                                        .header("Location",
                                                "/v1/courses/" + courseResponse.getId().toString())
                                        .bodyValue(courseResponse);
                            })
                            .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
                });
    }

    public Mono<ServerResponse> updateCourse(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());
        String courseId = request.pathVariable("course_id");

        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(
                        Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    log.debug("Updating course: {}", courseId);
                    return request.bodyToMono(CourseUpdateRequest.class)
                            .flatMap(courseUpdateRequest -> validationUtil.validate(courseUpdateRequest,
                                    "courseUpdateRequest"))
                            .flatMap(courseUpdateRequest -> courseService.updateCourse(courseId,
                                    courseUpdateRequest))
                            .flatMap(courseResponse -> {
                                log.info("Course updated successfully - ID: {}", courseId);
                                return ServerResponse.ok()
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .bodyValue(courseResponse);
                            })
                            .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
                });
    }

    public Mono<ServerResponse> deleteCourse(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());
        String courseId = request.pathVariable("course_id");

        return request.principal().cast(Principal.class)
                .switchIfEmpty(
                        Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(deleteRequest -> {
                    log.debug("Deleting course: {}", courseId);
                    return courseService.deleteCourse(courseId)
                            .doOnSuccess(v -> log.info("Course deleted successfully - ID: {}", courseId));
                })
                .then(ServerResponse.noContent().build())
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    // ---- Syllabus endpoints ----

    public Mono<ServerResponse> createSyllabus(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());
        String courseId = request.pathVariable("course_id");

        return request.principal().cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    log.debug("Uploading syllabus for course: {}", courseId);
                    return request.multipartData()
                            .flatMap(multipart -> {
                                Part part = multipart.getFirst("file");
                                if (part == null) {
                                    return Mono.error(new BadRequestException("No file provided. Use multipart/form-data with field name 'file'."));
                                }
                                if (!(part instanceof FilePart filePart)) {
                                    return Mono.error(new BadRequestException("The 'file' field must be a file upload."));
                                }
                                String fileName = filePart.filename();
                                if (fileName == null || fileName.isBlank()) {
                                    return Mono.error(new BadRequestException("File name is empty."));
                                }
                                String contentType = filePart.headers().getContentType() != null
                                        ? filePart.headers().getContentType().toString()
                                        : MediaType.APPLICATION_OCTET_STREAM_VALUE;

                                return DataBufferUtils.join(filePart.content())
                                        .flatMap(dataBuffer -> {
                                            byte[] bytes = new byte[dataBuffer.readableByteCount()];
                                            dataBuffer.read(bytes);
                                            DataBufferUtils.release(dataBuffer);
                                            if (bytes.length == 0) {
                                                return Mono.error(new BadRequestException("Uploaded file is empty."));
                                            }
                                            log.debug("Uploading file: {} (size: {} bytes) for course: {}", fileName, bytes.length, courseId);
                                            return syllabusService.uploadSyllabus(courseId, fileName, contentType, bytes);
                                        });
                            })
                            .flatMap(syllabusResponse -> {
                                log.info("Syllabus uploaded successfully for course: {} - File: {}", courseId, syllabusResponse.getFileName());
                                return ServerResponse.status(201)
                                        .header("Location", "/v1/courses/" + courseId + "/syllabus")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .bodyValue(syllabusResponse);
                            });
                })
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    public Mono<ServerResponse> getSyllabus(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());
        String courseId = request.pathVariable("course_id");

        return request.principal().cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    log.debug("Fetching syllabus for course: {}", courseId);
                    return syllabusService.getSyllabus(courseId)
                            .flatMap(syllabusResponse -> {
                                log.info("Syllabus retrieved successfully for course: {} - File: {}", courseId, syllabusResponse.getFileName());
                                return ServerResponse.ok()
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .bodyValue(syllabusResponse);
                            });
                })
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    public Mono<ServerResponse> deleteSyllabus(ServerRequest request) {
        log.info("Incoming request: {} {}", request.method(), request.path());
        String courseId = request.pathVariable("course_id");

        return request.principal().cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    log.debug("Deleting syllabus for course: {}", courseId);
                    return syllabusService.deleteSyllabus(courseId)
                            .doOnSuccess(v -> log.info("Syllabus deleted successfully for course: {}", courseId));
                })
                .then(ServerResponse.noContent().build())
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }
}

