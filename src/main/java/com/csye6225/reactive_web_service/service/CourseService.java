package com.csye6225.reactive_web_service.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.csye6225.reactive_web_service.exception.CourseConflictException;
import com.csye6225.reactive_web_service.exception.NotFoundException;
import com.csye6225.reactive_web_service.model.Course;
import com.csye6225.reactive_web_service.repository.CourseRepository;
import com.csye6225.reactive_web_service.types.CourseCreationRequest;
import com.csye6225.reactive_web_service.types.CourseResponse;
import com.csye6225.reactive_web_service.types.CourseUpdateRequest;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@Slf4j
public class CourseService {
    private final CourseRepository courseRepository;
    private final MeterRegistry meterRegistry;

    public CourseService(CourseRepository courseRepository, MeterRegistry meterRegistry) {
        this.courseRepository = courseRepository;
        this.meterRegistry = meterRegistry;
    }

    public Mono<List<CourseResponse>> getCourses() {
        log.debug("Fetching all courses from database");
        return Mono.fromCallable(() -> meterRegistry.timer("db.course.list").record(() -> {
            List<CourseResponse> courses = courseRepository.findAllByOrderByDepartmentCodeAscNumberAsc()
                .stream()
                .map(CourseResponse::fromCourse)
                .toList();
            log.debug("Retrieved {} courses from database", courses.size());
            return courses;
        })).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CourseResponse> createCourse(CourseCreationRequest courseCreationRequest) {
        log.debug("Attempting to create course: {} {}", courseCreationRequest.getDepartmentCode(), courseCreationRequest.getNumber());
        return Mono.fromCallable(() -> meterRegistry.timer("db.course.create").record(() -> {
            var existingCourse = courseRepository.findByDepartmentCodeAndNumber(
                    courseCreationRequest.getDepartmentCode(),
                    courseCreationRequest.getNumber());

            if (existingCourse.isPresent()) {
                log.warn("Course creation failed: course already exists - {} {}", 
                        existingCourse.get().getDepartmentCode(),
                        existingCourse.get().getNumber());
                throw new CourseConflictException(
                        String.format("Course %s %s already exists",
                                existingCourse.get().getDepartmentCode(),
                                existingCourse.get().getNumber()));
            }

            Course newCourse = Course.builder()
                    .departmentCode(courseCreationRequest.getDepartmentCode())
                    .number(courseCreationRequest.getNumber())
                    .title(courseCreationRequest.getTitle())
                    .creditHours(courseCreationRequest.getCreditHours())
                    .classification(courseCreationRequest.getClassification())
                    .description(courseCreationRequest.getDescription())
                    .prerequisites(courseCreationRequest.getPrerequisites())
                    .build();

            Course savedCourse = courseRepository.save(newCourse);
            log.info("Course created successfully - ID: {}, Code: {} {}", 
                    savedCourse.getId(), 
                    savedCourse.getDepartmentCode(), 
                    savedCourse.getNumber());
            return CourseResponse.fromCourse(savedCourse);

        })).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CourseResponse> getCourse(String id) {
        log.debug("Fetching course: {}", id);
        return Mono.fromCallable(() -> meterRegistry.timer("db.course.read").record(() -> {
            var matchingCourse = courseRepository.findById(parseCourseId(id));

            if (!matchingCourse.isPresent()) {
                log.warn("Course not found: {}", id);
                throw new NotFoundException(String.format("Course %s does not exist", id));
            }

            Course course = matchingCourse.get();
            log.debug("Course retrieved successfully: {} - {}", course.getDepartmentCode(), course.getNumber());
            return CourseResponse.fromCourse(course);
        })).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CourseResponse> updateCourse(String courseId, CourseUpdateRequest courseUpdateRequest) {
        log.debug("Updating course: {}", courseId);
        return Mono.fromCallable(() -> meterRegistry.timer("db.course.update").record(() -> {
            var existingCourse = courseRepository.findById(parseCourseId(courseId));

            if (existingCourse.isEmpty()) {
                log.warn("Course update failed: course not found - {}", courseId);
                throw new NotFoundException(String.format("Course %s does not exist", courseId));
            }

            Course course = existingCourse.get();
            updateCourseFields(course, courseUpdateRequest);
            Course updatedCourse = courseRepository.save(course);
            log.info("Course updated successfully: {} - {}", course.getDepartmentCode(), course.getNumber());
            return CourseResponse.fromCourse(updatedCourse);
        })).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> deleteCourse(String courseId) {
        log.debug("Deleting course: {}", courseId);
        return Mono.fromRunnable(() -> meterRegistry.timer("db.course.delete").record(() -> {
            var existingCourse = courseRepository.findById(parseCourseId(courseId));
            if (existingCourse.isEmpty()) {
                log.warn("Course deletion failed: course not found - {}", courseId);
                throw new NotFoundException(String.format("Course %s does not exist", courseId));
            }
            if (existingCourse.get().getHasSyllabus()) {
                log.warn("Course deletion failed: course has syllabus - {} {}", 
                        existingCourse.get().getDepartmentCode(), 
                        existingCourse.get().getNumber());
                throw new CourseConflictException(String.format(
                        "Cannot delete course %s %s because it has a syllabus attached. Delete the syllabus first.",
                        existingCourse.get().getDepartmentCode(), existingCourse.get().getNumber()));
            }
            courseRepository.deleteById(parseCourseId(courseId));
            log.info("Course deleted successfully: {}", courseId);
        })).subscribeOn(Schedulers.boundedElastic()).then();
    }

    private UUID parseCourseId(String courseId) {
        try {
            return UUID.fromString(courseId);
        } catch (IllegalArgumentException ex) {
            throw new NotFoundException(String.format("Course %s does not exist", courseId));
        }
    }

    private void updateCourseFields(Course course, CourseUpdateRequest updateRequest) {
        if (updateRequest.getTitle() != null) {
            course.setTitle(updateRequest.getTitle());
        }
        if (updateRequest.getCreditHours() != null) {
            course.setCreditHours(updateRequest.getCreditHours());
        }
        if (updateRequest.getClassification() != null) {
            course.setClassification(updateRequest.getClassification());
        }
        if (updateRequest.getDescription() != null) {
            course.setDescription(updateRequest.getDescription());
        }
        if (updateRequest.getPrerequisites() != null) {
            course.setPrerequisites(updateRequest.getPrerequisites());
        }
    }

}
