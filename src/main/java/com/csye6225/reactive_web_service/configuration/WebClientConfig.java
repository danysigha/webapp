package com.csye6225.reactive_web_service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient webClient() {
        return WebClient.builder().build();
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