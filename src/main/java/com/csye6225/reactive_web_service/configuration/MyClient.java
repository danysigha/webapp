package com.csye6225.reactive_web_service.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@ConfigurationProperties
@Component
public class MyClient {
    private final WebClient client;
    private String baseUrl;

    // @Value("${app.base-url}") tells Spring:
    // During bean creation, look up the property app.base-url
    // from your configuration.

    // Inject that value into the
    // baseUrl parameter.

    // This happens before your constructor
    // runs, so baseUrl has the actual value when you use it

    public MyClient(WebClient.Builder builder,
            @Value("${app.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    // public Mono<String> getMessage() {
    // return this.client.get().uri("/hello").accept(MediaType.APPLICATION_JSON)
    // .retrieve()
    // .bodyToMono(Greeting.class)
    // .map(Greeting::message);
    // }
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