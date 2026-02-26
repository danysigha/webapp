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

        // Handle user creation
        return request.bodyToMono(UserCreationRequest.class)
                .flatMap(userCreationRequest -> validationUtil.validate(userCreationRequest, "userCreationRequest"))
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
                            .flatMap(updateRequest -> validationUtil.validate(updateRequest, "userUpdateRequest"))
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
                                log.error("Health check failed, returning 503", e);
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
                                log.error("Cloud instance metadata retrieval failed, returning 503", error);
                                return ErrorHandler.handleError(error, request.path());
                            });
                });
    }

    public Mono<ServerResponse> getAllCourses(ServerRequest request) {
        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException(
                        "Authentication credentials are missing or invalid")))
                .flatMap(principal -> courseService.getCourses()
                        .flatMap(courses -> ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(courses)))
                .onErrorResume(error -> {
                    log.error("Course retrieval operation failed.", error);
                    return ErrorHandler.handleError(error, request.path());
                });
    }

    public Mono<ServerResponse> getCourse(ServerRequest request) {
        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException(
                        "Authentication credentials are missing or invalid")))
                .flatMap(principal -> courseService.getCourse(request.pathVariable("course_id"))
                        .flatMap(course -> ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(course)))
                .onErrorResume(error -> {
                    log.error("Course retrieval operation failed.", error);
                    return ErrorHandler.handleError(error, request.path());
                });
    }

    public Mono<ServerResponse> createCourse(ServerRequest request) {
        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(
                        Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> request.bodyToMono(CourseCreationRequest.class)
                        .flatMap(courseCreationRequest -> validationUtil.validate(courseCreationRequest,
                                "courseCreationRequest"))
                        .flatMap(courseService::createCourse)
                        .flatMap(courseResponse -> ServerResponse.status(201)
                                .header("Location",
                                        "/v1/courses/" + courseResponse.getId().toString())
                                .bodyValue(courseResponse))
                        .onErrorResume(error -> ErrorHandler.handleError(error, request.path())));
    }

    public Mono<ServerResponse> updateCourse(ServerRequest request) {
        return request.principal()
                .cast(Principal.class)
                .switchIfEmpty(
                        Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> request.bodyToMono(CourseUpdateRequest.class)
                        .flatMap(courseUpdateRequest -> validationUtil.validate(courseUpdateRequest,
                                "courseUpdateRequest"))
                        .flatMap(courseUpdateRequest -> courseService.updateCourse(request.pathVariable("course_id"),
                                courseUpdateRequest))
                        .flatMap(courseResponse -> ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(courseResponse))
                        .onErrorResume(error -> ErrorHandler.handleError(error, request.path())));
    }

    public Mono<ServerResponse> deleteCourse(ServerRequest request) {
        return request.principal().cast(Principal.class)
                .switchIfEmpty(
                        Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(deleteRequest -> courseService.deleteCourse(request.pathVariable("course_id")))
                .then(ServerResponse.noContent().build())
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    // ---- Syllabus endpoints ----

    public Mono<ServerResponse> createSyllabus(ServerRequest request) {
        return request.principal().cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> {
                    String courseId = request.pathVariable("course_id");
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
                                            return syllabusService.uploadSyllabus(courseId, fileName, contentType, bytes);
                                        });
                            })
                            .flatMap(syllabusResponse -> ServerResponse.status(201)
                                    .header("Location", "/v1/courses/" + courseId + "/syllabus")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .bodyValue(syllabusResponse));
                })
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    public Mono<ServerResponse> getSyllabus(ServerRequest request) {
        return request.principal().cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> syllabusService.getSyllabus(request.pathVariable("course_id"))
                        .flatMap(syllabusResponse -> ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(syllabusResponse)))
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }

    public Mono<ServerResponse> deleteSyllabus(ServerRequest request) {
        return request.principal().cast(Principal.class)
                .switchIfEmpty(Mono.error(new UnauthorizedException("Authentication credentials are missing or invalid")))
                .flatMap(principal -> syllabusService.deleteSyllabus(request.pathVariable("course_id")))
                .then(ServerResponse.noContent().build())
                .onErrorResume(error -> ErrorHandler.handleError(error, request.path()));
    }
}

