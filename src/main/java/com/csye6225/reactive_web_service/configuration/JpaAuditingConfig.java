package com.csye6225.reactive_web_service.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing  // This enables auditing for all entities with @EntityListeners
public class JpaAuditingConfig {
    // No methods needed - the annotation does everything
}