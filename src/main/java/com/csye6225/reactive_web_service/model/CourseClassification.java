package com.csye6225.reactive_web_service.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CourseClassification {
    CORE("core"),
    ELECTIVE("elective");

    private final String value;

    CourseClassification(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static CourseClassification fromValue(String value) {
        if (value == null) return null;
        for (CourseClassification c : values()) {
            if (c.value.equalsIgnoreCase(value)) return c;
        }
        throw new IllegalArgumentException("Invalid classification: " + value + ". Must be 'core' or 'elective'.");
    }
}
