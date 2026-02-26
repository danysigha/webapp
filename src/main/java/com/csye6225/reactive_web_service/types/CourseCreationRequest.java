package com.csye6225.reactive_web_service.types;

import com.csye6225.reactive_web_service.model.CourseClassification;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CourseCreationRequest {

    @JsonProperty("department_code")
    @NotBlank(message = "Department code is required")
    @Size(min = 2, max = 6, message = "Department code must be two to six characters")
    @Pattern(regexp = "^[A-Z]+$", message = "Department code must contain only uppercase letters")
    private String departmentCode;

    @JsonProperty("number")
    @NotBlank(message = "Number is required")
    @Size(min = 1, max = 6, message = "Number must be between 1 and 6 digits")
    @Pattern(regexp = "^[0-9]+$", message = "Number must contain only digits")
    private String number;

    @JsonProperty("title")
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 255, message = "Title must contain between 1 and 255 characters")
    private String title;

    @JsonProperty("credit_hours")
    @NotNull(message = "Credit hours is required")
    @Min(value = 1, message = "Credit hours must be between 1 and 8")
    @Max(value = 8, message = "Credit hours must be between 1 and 8")
    private Integer creditHours;

    @JsonProperty("classification")
    @NotNull(message = "Classification cannot be null")
    private CourseClassification classification;

    @JsonProperty("description")
    @Size(max = 2000, message = "Description must be 2000 characters at most")
    private String description;

    @JsonProperty("prerequisites")
    @Size(max = 512, message = "Prerequisites must be 512 characters at most")
    private String prerequisites;
}
