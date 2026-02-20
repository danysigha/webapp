package com.csye6225.reactive_web_service.util;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.csye6225.reactive_web_service.exception.ServiceUnavailableException;

import reactor.core.publisher.Mono;

import org.springframework.http.HttpHeaders;

import java.util.function.Consumer;

@Component
public class GoogleMetadataProvider implements CloudMetadataProvider {

    @Override
    public String getProvider() {
        return "gcp";
    }

    @Override
    public String getBaseUrl() {
        return "http://metadata.google.internal/computeMetadata/v1/";
    }

    @Override
    public String instanceIdPath() {
        return getBaseUrl().concat("instance/id");
    }

    @Override
    public String regionPath() {
        return getBaseUrl().concat("instance/zone");
    }

    @Override
    public String machineTypePath() {
        return getBaseUrl().concat("instance/machine-type");
    }

    @Override
    public String networkInterfacesPath() {
        return getBaseUrl().concat("instance/network-interfaces/");
    }

    @Override
    public String networkPrivateIpPath() {
        return getBaseUrl().concat("instance/network-interfaces/<interfaceid>/ip");
    }

    @Override
    public String networkPublicIpPath() {
        return getBaseUrl().concat("instance/network-interfaces/<interfaceid>/access-configs/0/external-ip");
    }

    @Override
    public String networkNamePath() {
        return getBaseUrl().concat("instance/network-interfaces/<interfaceid>/network");
    }

    @Override
    public Consumer<HttpHeaders> defaultHeaders() {
        return headers -> headers.add("Metadata-Flavor", "Google");
    }

    @Override
    public Mono<String> parseRegion(String raw) {
        String region = StringUtils.getFilename(raw);

        if (region == null || region.isEmpty()) {
            return Mono.error(new ServiceUnavailableException(
                    "Unable to retrieve instance metadata. The application may not be running on a supported cloud platform."));
        }
        return Mono.just(region);
    }

    @Override
    public Mono<String> parseMachineType(String raw) {
        String machineType = StringUtils.getFilename(raw);

        if (machineType == null || machineType.isEmpty()) {
            return Mono.error(new ServiceUnavailableException(
                    "Unable to retrieve instance metadata. The application may not be running on a supported cloud platform."));
        }
        return Mono.just(machineType);
    }

    @Override
    public Mono<String> parseNetworkName(String raw) {
        String networkName = StringUtils.getFilename(raw);

        if (networkName == null || networkName.isEmpty()) {
            return Mono.error(new ServiceUnavailableException(
                    "Unable to retrieve instance metadata. The application may not be running on a supported cloud platform."));
        }
        return Mono.just(networkName);
    }

}
