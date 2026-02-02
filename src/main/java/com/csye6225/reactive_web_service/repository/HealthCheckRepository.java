package com.csye6225.reactive_web_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.csye6225.reactive_web_service.model.HealthChecks;

public interface HealthCheckRepository extends JpaRepository<HealthChecks, Long> {
    
}