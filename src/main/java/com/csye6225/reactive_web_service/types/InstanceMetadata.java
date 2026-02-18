package com.csye6225.reactive_web_service.types;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class InstanceMetadata {
    @JsonProperty("cloud_platform")
    private final String cloudPlatform;
    @JsonProperty("instance_id")
    private final String instanceId;
    @JsonProperty("region")
    private final String region;
    @JsonProperty("machine_type")
    private final String machineType;
    @JsonProperty("network_interfaces")
    private final List<NetworkInterfaceMetadata> networkInterfaces;
}
