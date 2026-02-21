package com.csye6225.reactive_web_service.util;

import org.springframework.http.HttpHeaders;

import com.csye6225.reactive_web_service.exception.ServiceUnavailableException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.function.Consumer;

public interface CloudMetadataProvider {

    String getProvider();

    String getBaseUrl();

    String instanceIdPath();

    String regionPath();

    String machineTypePath();

    String networkInterfacesPath();

    String networkPrivateIpPath();

    String networkPublicIpPath();

    String networkNamePath();

    default Mono<String> parseRegion(String raw) {
        return Mono.just(raw);
    }

    default Mono<String> parseMachineType(String raw) {
        return Mono.just(raw);
    }

    default Flux<String> parseNetworkInterfaces(String raw) {
        if (raw == null || raw.isEmpty()) {
            return Flux.error(new ServiceUnavailableException(
                    "Unable to retrieve instance metadata. The application may not be running on a supported cloud platform."));
        }
        return Flux.fromStream(Arrays.stream(raw.split("\n"))
                .map(String::trim)
                .map(s -> s.endsWith("/") ? s.substring(0, s.length() - 1) : s)
                .filter(s -> !s.isEmpty()));
    }

    default Mono<String> parsePrivateIp(String raw) {
        return Mono.just(raw);
    }

    default Mono<String> parsePublicIp(String raw) {
        return Mono.just(raw);
    }

    default Mono<String> parseNetworkName(String raw) {
        return Mono.just(raw);
    }

    default Consumer<HttpHeaders> defaultHeaders() {
        return headers -> {
        };
    }

}
