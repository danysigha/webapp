package com.csye6225.reactive_web_service.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing // This enables auditing for all entities with @EntityListeners
public class JpaAuditingConfig {
    // No methods needed - the annotation does everything
}

// This tells Spring:
// 1. **Look for entities** with
// `@EntityListeners(AuditingEntityListener.class)`
// 2. **Before saving**, check for `@CreatedDate`, `@LastModifiedDate`, etc.
// 3. **Automatically populate** those fields with current timestamp
// 4. **Hook into JPA lifecycle** callbacks (`@PrePersist`, `@PreUpdate`)

// Behind the Scenes

// When you call `userRepository.save(user)`:
// ```
// 1. JPA detects this is a new entity (no ID yet)
// 2. AuditingEntityListener's @PrePersist method runs
// 3. Sees @CreatedDate field → sets it to LocalDateTime.now()
// 4. Sees @LastModifiedDate field → sets it to LocalDateTime.now()
// 5. Then performs the actual INSERT
// ```

// When you update:
// ```
// 1. JPA detects this is an existing entity (has ID)
// 2. AuditingEntityListener's @PreUpdate method runs
// 3. Sees @LastModifiedDate field → updates it to LocalDateTime.now()
// 4. Does NOT touch @CreatedDate (only set on creation)
// 5. Then performs the actual UPDATE