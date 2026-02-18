package com.csye6225.reactive_web_service.util;

import org.springframework.stereotype.Component;

import com.csye6225.reactive_web_service.exception.ServiceUnavailableException;

import reactor.core.publisher.Mono;

@Component
public class AmazonMetadataProvider implements CloudMetadataProvider {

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
