package com.csye6225.reactive_web_service.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import com.csye6225.reactive_web_service.types.Greeting;
import reactor.core.publisher.Mono;

@ConfigurationProperties
@Component
public class MyClient {
    private final WebClient client;
    private String baseUrl;

    public MyClient(WebClient.Builder builder,
                          @Value("${app.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public Mono<String> getMessage() {
        return this.client.get().uri("/hello").accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .bodyToMono(Greeting.class)
        .map(Greeting::message);
    }
}
