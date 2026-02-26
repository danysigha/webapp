package com.csye6225.reactive_web_service.types;

import java.time.Instant;
import java.util.UUID;

import com.csye6225.reactive_web_service.model.CourseClassification;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoProhibitedFields(fields = {"id", "departmentCode", "number", "hasSyllabus", "dateCreated", "dateUpdated"})
@AtLeastOneFieldPresent
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CourseUpdateRequest {

    // Read-only fields that should never be updated
    @JsonProperty("id")
    private UUID id;
    
    @JsonProperty("department_code")
    private String departmentCode;
    
    @JsonProperty("number")
    private String number;
    
    @JsonProperty("has_syllabus")
    private Boolean hasSyllabus;
    
    @JsonProperty("date_created")
    private Instant dateCreated;
    
    @JsonProperty("date_updated")
    private Instant dateUpdated;

    // Updatable fields
    @Size(min = 1, max = 255, message = "Title must contain between 1 and 255 characters")
    @JsonProperty("title")
    private String title;

    @Min(value = 1, message = "Credit hours must be between 1 and 8")
    @Max(value = 8, message = "Credit hours must be between 1 and 8")
    @JsonProperty("credit_hours")
    private Integer creditHours;

    @JsonProperty("classification")
    private CourseClassification classification;

    @Size(max = 2000, message = "Description must be 2000 characters at most")
    @JsonProperty("description")
    private String description;

    @Size(max = 512, message = "Prerequisites must be 512 characters at most")
    @JsonProperty("prerequisites")
    private String prerequisites;
}
