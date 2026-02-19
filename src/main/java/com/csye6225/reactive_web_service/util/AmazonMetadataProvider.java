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

    private static final String TOKEN_URL = "http://169.254.169.254/latest/api/token";
    private static final String BASE_URL = "http://169.254.169.254/latest/meta-data/";

    // Cached token Mono — fetched once, reused. Never caches errors.
    private final Mono<String> cachedToken;

    public AmazonMetadataProvider(WebClient client) {
        this.cachedToken = client.put()
                .uri(TOKEN_URL)
                .header("X-aws-ec2-metadata-token-ttl-seconds", "21600")
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(2))
                .cache(
                        value -> Duration.ofHours(5), // token TTL is 6h, refresh at 5h
                        error -> Duration.ZERO, // never cache errors
                        () -> Duration.ZERO);
    }

    @Override
    public String getProvider() {
        return "aws";
    }

    @Override
    public String getBaseUrl() {
        return BASE_URL;
    }

    @Override
    public String instanceIdPath() {
        return "instance-id";
    }

    @Override
    public String regionPath() {
        return "placement/availability-zone";
    }

    @Override
    public String machineTypePath() {
        return "instance-type";
    }

    @Override
    public String networkInterfacesPath() {
        return "network/interfaces/macs/";
    }

    @Override
    public String networkPrivateIpPath() {
        return "<interfaceid>/local-ipv4s";
    }

    @Override
    public String networkPublicIpPath() {
        return "<interfaceid>/public-ipv4s";
    }

    @Override
    public String networkNamePath() {
        return "<interfaceid>/vpc-id";
    }

    // ---------------------------------------------------------------------------
    // defaultHeaders() can't be async, so we block on the cached token.
    // This is safe because:
    // 1. The token Mono is already cached after the first call
    // 2. This runs inside a flatMap in the retriever, not on the event loop
    // ---------------------------------------------------------------------------
    @Override
    public Consumer<HttpHeaders> defaultHeaders() {
        String token = cachedToken.block(Duration.ofSeconds(3));
        if (token == null) {
            throw new ServiceUnavailableException(
                    "Unable to retrieve IMDSv2 token. The application may not be running on AWS.");
        }
        return headers -> headers.set("X-aws-ec2-metadata-token", token);
    }

    @Override
    public Mono<String> parseRegion(String raw) {
        // raw is like "us-east-1a" — strip the trailing AZ letter
        if (raw == null || raw.isEmpty()) {
            return Mono.error(new ServiceUnavailableException(
                    "Unable to retrieve instance metadata. The application may not be running on a supported cloud platform."));
        }
        return Mono.just(raw.substring(0, raw.length() - 1));
    }
}