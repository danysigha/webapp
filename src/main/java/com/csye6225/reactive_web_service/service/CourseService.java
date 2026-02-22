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

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class CourseService {
    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Mono<List<CourseResponse>> getCourses() {
        return Mono.fromCallable(() -> courseRepository.findAllByOrderByDepartmentCodeAscNumberAsc()
                .stream()
                .map(CourseResponse::fromCourse)
                .toList()
        ).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CourseResponse> createCourse(CourseCreationRequest courseCreationRequest) {
        return Mono.fromCallable(() -> {
            var existingCourse = courseRepository.findByDepartmentCodeAndNumber(
                    courseCreationRequest.getDepartmentCode(),
                    courseCreationRequest.getNumber());

            if (existingCourse.isPresent()) {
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
            return CourseResponse.fromCourse(savedCourse);

        }).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CourseResponse> getCourse(String id) {
        return Mono.fromCallable(() -> {
            var matchingCourse = courseRepository.findById(parseCourseId(id));

            if (!matchingCourse.isPresent()) {
                throw new NotFoundException(String.format("Course %s does not exist", id));
            }

            Course course = matchingCourse.get();
            return CourseResponse.fromCourse(course);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CourseResponse> updateCourse(String courseId, CourseUpdateRequest courseUpdateRequest) {
        return Mono.fromCallable(() -> {
            var existingCourse = courseRepository.findById(parseCourseId(courseId));

            if (existingCourse.isEmpty()) {
                throw new NotFoundException(String.format("Course %s does not exist", courseId));
            }

            Course course = existingCourse.get();
            updateCourseFields(course, courseUpdateRequest);
            Course updatedCourse = courseRepository.save(course);
            return CourseResponse.fromCourse(updatedCourse);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> deleteCourse(String courseId) {
        return Mono.fromRunnable(() -> {
            var existingCourse = courseRepository.findById(parseCourseId(courseId));
            if (existingCourse.isEmpty()) {
                throw new NotFoundException(String.format("Course %s does not exist", courseId));
            }
            if (existingCourse.get().getHasSyllabus()) {
                throw new CourseConflictException(String.format(
                        "Cannot delete course %s %s because it has a syllabus attached. Delete the syllabus first.",
                        existingCourse.get().getDepartmentCode(), existingCourse.get().getNumber()));
            }
            courseRepository.deleteById(parseCourseId(courseId));
        }).subscribeOn(Schedulers.boundedElastic()).then();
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
