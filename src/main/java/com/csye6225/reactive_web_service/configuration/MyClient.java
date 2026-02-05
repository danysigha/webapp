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

    public Mono<String> getMessage() {
        return this.client.get().uri("/hello").accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .bodyToMono(Greeting.class)
        .map(Greeting::message);
    }
}
