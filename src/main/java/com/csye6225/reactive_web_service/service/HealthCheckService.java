package com.csye6225.reactive_web_service.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.csye6225.reactive_web_service.model.HealthChecks;
import com.csye6225.reactive_web_service.repository.HealthCheckRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCheckService {

    private final HealthCheckRepository healthCheckRepository;

    @Transactional
    public Mono<Void> performHealthCheck() {
        return Mono.fromCallable(() -> {
                    HealthChecks healthCheck = new HealthChecks();
                    healthCheck.setCheckDatetime(Instant.now());
                    healthCheckRepository.save(healthCheck);
                    return null;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5))  // Add timeout
                .doOnError(e -> log.error("Health check failed: {}", e.getMessage()))  // Log errors
                .then();
    }
}