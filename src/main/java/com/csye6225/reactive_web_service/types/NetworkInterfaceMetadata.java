package com.csye6225.reactive_web_service.types;

import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class NetworkInterfaceMetadata {
    @JsonIgnore
    private final String index;
    @JsonProperty("private_ip")
    private final String privateIp;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @JsonProperty("public_ip")
    private final Optional<String> publicIp;
    @JsonProperty("network")
    private final String networkName;
}
