package com.csye6225.reactive_web_service.util;

import java.time.Duration;
import java.util.function.Consumer;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.csye6225.reactive_web_service.exception.ServiceUnavailableException;

import reactor.core.publisher.Mono;

@Component
public class AmazonMetadataProvider implements CloudMetadataProvider {

    private final String token;

    public AmazonMetadataProvider(WebClient client) {
        this.token = client.put()
                .uri("http://169.254.169.254/latest/api/token")
                .header("X-aws-ec2-metadata-token-ttl-seconds", "21600")
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(2))
                .onErrorReturn("")
                .block();
    }

    @Override
    public Consumer<HttpHeaders> defaultHeaders() {
        return headers -> {
            if (token != null && !token.isEmpty()) {
                headers.set("X-aws-ec2-metadata-token", token);
            }
        };
    }

    @Override
    public String getProvider() {
        return "aws";
    }

    @Override
    public String getBaseUrl() {
        return "http://169.254.169.254/latest/meta-data/";
    }

    @Override
    public String instanceIdPath() {
        return getBaseUrl().concat("instance-id");
    }

    @Override
    public String regionPath() {
        return getBaseUrl().concat("placement/availability-zone");
    }

    @Override
    public String machineTypePath() {
        return getBaseUrl().concat("instance-type");
    }

    @Override
    public String networkInterfacesPath() {
        return getBaseUrl().concat("network/interfaces/macs/");
    }

    @Override
    public String networkPrivateIpPath() {
        return getBaseUrl().concat("network/interfaces/macs/<interfaceid>/local-ipv4s");
    }

    @Override
    public String networkPublicIpPath() {
        return getBaseUrl().concat("network/interfaces/macs/<interfaceid>/public-ipv4s");
    }

    @Override
    public String networkNamePath() {
        return getBaseUrl().concat("network/interfaces/macs/<interfaceid>/vpc-id");
    }

    @Override
    public Mono<String> parseRegion(String raw) {
        // raw is something like "us-east-1a", need to strip the trailing AZ letter
        if (raw == null || raw.isEmpty()) {
            return Mono.error(new ServiceUnavailableException(
                    "Unable to retrieve instance metadata. The application may not be running on a supported cloud platform."));
        }
        return Mono.just(raw.substring(0, raw.length() - 1));
    }
}
