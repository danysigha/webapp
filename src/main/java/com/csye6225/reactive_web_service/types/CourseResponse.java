package com.csye6225.reactive_web_service.types;

import java.time.Instant;
import java.util.UUID;

import com.csye6225.reactive_web_service.model.Course;
import com.csye6225.reactive_web_service.model.CourseClassification;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {

    @JsonProperty("id")
    private UUID id;

    @JsonProperty("department_code")
    private String departmentCode;

    @JsonProperty("number")
    private String number;

    @JsonProperty("title")
    private String title;

    @JsonProperty("credit_hours")
    private Integer creditHours;

    @JsonProperty("classification")
    private CourseClassification classification;

    @JsonProperty("description")
    private String description;

    @JsonProperty("prerequisites")
    private String prerequisites;

    @JsonProperty("has_syllabus")
    private Boolean hasSyllabus;

    @JsonProperty("date_created")
    private Instant dateCreated;

    @JsonProperty("date_updated")
    private Instant dateUpdated;

    public static CourseResponse fromCourse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .departmentCode(course.getDepartmentCode())
                .number(course.getNumber())
                .title(course.getTitle())
                .creditHours(course.getCreditHours())
                .classification(course.getClassification())
                .description(course.getDescription())
                .prerequisites(course.getPrerequisites())
                .hasSyllabus(course.getHasSyllabus())
                .dateCreated(course.getDateCreated())
                .dateUpdated(course.getDateUpdated())
                .build();
    }
}
