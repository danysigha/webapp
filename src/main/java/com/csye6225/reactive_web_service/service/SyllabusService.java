package com.csye6225.reactive_web_service.service;

import com.csye6225.reactive_web_service.exception.BadRequestException;
import com.csye6225.reactive_web_service.exception.CourseConflictException;
import com.csye6225.reactive_web_service.exception.NotFoundException;
import com.csye6225.reactive_web_service.model.Course;
import com.csye6225.reactive_web_service.model.SyllabusMetadata;
import com.csye6225.reactive_web_service.repository.CourseRepository;
import com.csye6225.reactive_web_service.repository.SyllabusRepository;
import com.csye6225.reactive_web_service.types.SyllabusResponse;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.UUID;

@Slf4j
@Service
public class SyllabusService {

    private final SyllabusRepository syllabusRepository;
    private final CourseRepository courseRepository;
    private final S3Client s3Client;
    private final MeterRegistry meterRegistry;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.region:us-east-1}")
    private String region;

    public SyllabusService(SyllabusRepository syllabusRepository,
                           CourseRepository courseRepository,
                           S3Client s3Client,
                           MeterRegistry meterRegistry) {
        this.syllabusRepository = syllabusRepository;
        this.courseRepository = courseRepository;
        this.s3Client = s3Client;
        this.meterRegistry = meterRegistry;
    }

    public Mono<SyllabusResponse> uploadSyllabus(String courseIdStr,
                                                  String fileName,
                                                  String contentType,
                                                  byte[] fileBytes) {
        log.debug("Attempting to upload syllabus for course: {}, filename: {}, size: {} bytes", courseIdStr, fileName, fileBytes.length);
        return Mono.fromCallable(() -> meterRegistry.timer("db.syllabus.upload").record(() -> {
            UUID courseId = parseCourseId(courseIdStr);

            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> {
                        log.warn("Syllabus upload failed: course not found - {}", courseIdStr);
                        return new NotFoundException("Course " + courseIdStr + " does not exist");
                    });

            if (Boolean.TRUE.equals(course.getHasSyllabus())) {
                log.warn("Syllabus upload failed: course already has syllabus - {}", courseIdStr);
                throw new CourseConflictException("Course " + courseIdStr + " already has a syllabus. Delete it first.");
            }

            if (fileBytes == null || fileBytes.length == 0) {
                log.warn("Syllabus upload failed: file is empty");
                throw new BadRequestException("File is empty or missing.");
            }

            String objectKey = courseId + "/" + UUID.randomUUID() + "/" + fileName;
            String url = "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + objectKey;

            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType(contentType)
                    .contentLength((long) fileBytes.length)
                    .build();

            // Time S3 upload
            log.debug("Uploading file to S3: s3://{}/{}", bucketName, objectKey);
            meterRegistry.timer("s3.put.object").record(() -> {
                s3Client.putObject(putRequest, RequestBody.fromBytes(fileBytes));
            });
            log.info("Uploaded syllabus to S3: {}", objectKey);

            SyllabusMetadata metadata = SyllabusMetadata.builder()
                    .courseId(courseId)
                    .fileName(fileName)
                    .s3BucketName(bucketName)
                    .s3ObjectKey(objectKey)
                    .contentType(contentType)
                    .fileSize((long) fileBytes.length)
                    .url(url)
                    .build();

            SyllabusMetadata saved = syllabusRepository.save(metadata);

            course.setHasSyllabus(true);
            courseRepository.save(course);

            log.info("Syllabus saved to database - ID: {}, Course: {}", saved.getId(), courseIdStr);
            return toResponse(saved);
        })).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<SyllabusResponse> getSyllabus(String courseIdStr) {
        log.debug("Fetching syllabus for course: {}", courseIdStr);
        return Mono.fromCallable(() -> meterRegistry.timer("db.syllabus.read").record(() -> {
            UUID courseId = parseCourseId(courseIdStr);

            courseRepository.findById(courseId)
                    .orElseThrow(() -> {
                        log.warn("Syllabus fetch failed: course not found - {}", courseIdStr);
                        return new NotFoundException("Course " + courseIdStr + " does not exist");
                    });

            SyllabusMetadata metadata = syllabusRepository.findByCourseId(courseId)
                    .orElseThrow(() -> {
                        log.warn("Syllabus fetch failed: no syllabus found for course - {}", courseIdStr);
                        return new NotFoundException("No syllabus found for course " + courseIdStr);
                    });

            log.debug("Syllabus retrieved successfully for course: {} - File: {}", courseIdStr, metadata.getFileName());
            return toResponse(metadata);
        })).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> deleteSyllabus(String courseIdStr) {
        log.debug("Deleting syllabus for course: {}", courseIdStr);
        return Mono.fromRunnable(() -> meterRegistry.timer("db.syllabus.delete").record(() -> {
            UUID courseId = parseCourseId(courseIdStr);

            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> {
                        log.warn("Syllabus deletion failed: course not found - {}", courseIdStr);
                        return new NotFoundException("Course " + courseIdStr + " does not exist");
                    });

            SyllabusMetadata metadata = syllabusRepository.findByCourseId(courseId)
                    .orElseThrow(() -> {
                        log.warn("Syllabus deletion failed: no syllabus found for course - {}", courseIdStr);
                        return new NotFoundException("No syllabus found for course " + courseIdStr);
                    });

            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(metadata.getS3BucketName())
                    .key(metadata.getS3ObjectKey())
                    .build();

            // Time S3 delete
            log.debug("Deleting file from S3: s3://{}/{}", metadata.getS3BucketName(), metadata.getS3ObjectKey());
            meterRegistry.timer("s3.delete.object").record(() -> {
                s3Client.deleteObject(deleteRequest);
            });
            log.info("Deleted syllabus from S3: {}", metadata.getS3ObjectKey());

            syllabusRepository.delete(metadata);

            course.setHasSyllabus(false);
            courseRepository.save(course);

            log.info("Syllabus deleted successfully for course: {}", courseIdStr);
        })).subscribeOn(Schedulers.boundedElastic()).then();
    }

    private UUID parseCourseId(String courseId) {
        try {
            return UUID.fromString(courseId);
        } catch (IllegalArgumentException ex) {
            throw new NotFoundException("Course " + courseId + " does not exist");
        }
    }

    private SyllabusResponse toResponse(SyllabusMetadata m) {
        return SyllabusResponse.builder()
                .id(m.getId())
                .courseId(m.getCourseId())
                .fileName(m.getFileName())
                .s3BucketName(m.getS3BucketName())
                .s3ObjectKey(m.getS3ObjectKey())
                .contentType(m.getContentType())
                .fileSize(m.getFileSize())
                .url(m.getUrl())
                .dateCreated(m.getDateCreated())
                .dateUpdated(m.getDateUpdated())
                .build();
    }
}
