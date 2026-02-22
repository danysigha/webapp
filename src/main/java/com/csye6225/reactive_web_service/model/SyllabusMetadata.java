package com.csye6225.reactive_web_service.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "syllabus_metadata")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SyllabusMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "course_id", nullable = false, updatable = false)
    private UUID courseId;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "s3_bucket_name", nullable = false)
    private String s3BucketName;

    @Column(name = "s3_object_key", nullable = false, length = 1024)
    private String s3ObjectKey;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    @CreatedDate
    @Column(name = "date_created", nullable = false, updatable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant dateCreated;

    @LastModifiedDate
    @Column(name = "date_updated", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant dateUpdated;
}
