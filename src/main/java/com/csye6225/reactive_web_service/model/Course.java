package com.csye6225.reactive_web_service.model;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "courses", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "department_code", "number" })
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "department_code", nullable = false, updatable = false)
    private String departmentCode;

    @Column(name = "number", nullable = false, updatable = false)
    private String number;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "credit_hours", nullable = false)
    private Integer creditHours;

    @Column(name = "classification", nullable = false)
    @Enumerated(EnumType.STRING)
    private CourseClassification classification;

    @Column(name = "description")
    private String description;

    @Column(name = "prerequisites")
    private String prerequisites;

    @Column(name = "has_syllabus", nullable = false)
    @ColumnDefault("false")
    @Builder.Default
    private Boolean hasSyllabus = false;

    @CreatedDate
    @Column(name = "date_created", nullable = false, updatable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant dateCreated;

    @LastModifiedDate
    @Column(name = "date_updated", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant dateUpdated;
}