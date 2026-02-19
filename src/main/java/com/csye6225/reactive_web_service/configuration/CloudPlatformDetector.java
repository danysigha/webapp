package com.csye6225.reactive_web_service.configuration;

import java.time.Duration;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClientRequest;

@Slf4j
@Getter
@Component
public class CloudPlatformDetector {
    private final WebClient client;
    private final String provider;

    public CloudPlatformDetector() {
        this.client = WebClient.create();
        this.provider = getCloudPlatform().block(Duration.ofSeconds(10));
        log.info("Detected cloud platform: {}", this.provider);
    }

    public Mono<String> getCloudPlatform() {
        return tryAmazonMetadata()
            .onErrorResume(ex -> tryGoogleMetadata())
            .onErrorReturn("local");
    }

    // ---------------------------------------------------------------------------
    // AWS IMDSv2 requires a two-step process:
    // 1. PUT to get a session token
    // 2. GET metadata using that token in the header
    // ---------------------------------------------------------------------------
    public Mono<String> tryAmazonMetadata() {
        return this.client.put()
            .uri("http://169.254.169.254/latest/api/token")
            .header("X-aws-ec2-metadata-token-ttl-seconds", "21600")
            .httpRequest(httpRequest -> {
                HttpClientRequest reactorRequest = httpRequest.getNativeRequest();
                reactorRequest.responseTimeout(Duration.ofSeconds(2));
            })
            .retrieve()
            .bodyToMono(String.class)
            .flatMap(token ->
                this.client.get()
                    .uri("http://169.254.169.254/latest/meta-data/instance-id")
                    .header("X-aws-ec2-metadata-token", token)
                    .httpRequest(httpRequest -> {
                        HttpClientRequest reactorRequest = httpRequest.getNativeRequest();
                        reactorRequest.responseTimeout(Duration.ofSeconds(2));
                    })
                    .retrieve()
                    .bodyToMono(String.class)
            )
            .map(instanceId -> "aws");
    }

    public Mono<String> tryGoogleMetadata() {
        return this.client.get()
            .uri("http://metadata.google.internal/computeMetadata/v1/project/project-id")
            .httpRequest(httpRequest -> {
                HttpClientRequest reactorRequest = httpRequest.getNativeRequest();
                reactorRequest.responseTimeout(Duration.ofSeconds(2));
            })
            .accept(MediaType.TEXT_PLAIN)
            .header("Metadata-Flavor", "Google")
            .retrieve()
            .bodyToMono(String.class)
            .map(s -> "gcp");
    }
}

// WHAT IS A WEBCLIENT?

// WebClient is Spring's HTTP client for making requests to other services/APIs.
// Think of it as the reactive (non-blocking) version of making HTTP calls.

// Use cases:
// --> microservices communication
// --> third-party api integration
// --> self-testing



// WebClient vs RestTemplate
// Feature              RestTemplate (Old)            WebClient (Modern)
// Style                Blocking/Synchronous          Non-blocking/Reactive 
// Thread Model         One thread per request        Event loop (fewer threads)
// Spring Support       Maintenance mode              Active development
// Performance          Lower throughput              Higher throughput
// Use                  withSpring MVC                Spring WebFlux