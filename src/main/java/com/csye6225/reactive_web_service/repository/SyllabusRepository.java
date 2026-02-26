package com.csye6225.reactive_web_service.repository;

import com.csye6225.reactive_web_service.model.SyllabusMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SyllabusRepository extends JpaRepository<SyllabusMetadata, UUID> {
    Optional<SyllabusMetadata> findByCourseId(UUID courseId);
    void deleteByCourseId(UUID courseId);
}
