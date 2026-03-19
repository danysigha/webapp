package com.csye6225.reactive_web_service.service;

import com.csye6225.reactive_web_service.model.HealthChecks;
import com.csye6225.reactive_web_service.repository.HealthCheckRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCheckService {

    private final HealthCheckRepository healthCheckRepository;
    private final MeterRegistry meterRegistry;

    public Mono<Void> performHealthCheck() {
        return Mono.fromCallable(() -> meterRegistry.timer("db.healthcheck").record(() -> {
            HealthChecks healthCheck = new HealthChecks();
            healthCheckRepository.save(healthCheck);
            return null;
        }))
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5))
                .doOnError(e -> log.error("Health check failed: {}", e.getMessage()))
                .then();
    }
}