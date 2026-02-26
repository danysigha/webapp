package com.csye6225.reactive_web_service.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SyllabusResponse {

    @JsonProperty("id")
    private UUID id;

    @JsonProperty("course_id")
    private UUID courseId;

    @JsonProperty("file_name")
    private String fileName;

    @JsonProperty("s3_bucket_name")
    private String s3BucketName;

    @JsonProperty("s3_object_key")
    private String s3ObjectKey;

    @JsonProperty("content_type")
    private String contentType;

    @JsonProperty("file_size")
    private Long fileSize;

    @JsonProperty("url")
    private String url;

    @JsonProperty("date_created")
    private Instant dateCreated;

    @JsonProperty("date_updated")
    private Instant dateUpdated;
}
