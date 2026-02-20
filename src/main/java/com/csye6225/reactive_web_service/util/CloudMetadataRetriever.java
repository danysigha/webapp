package com.csye6225.reactive_web_service.util;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.csye6225.reactive_web_service.configuration.CloudPlatformDetector;
import com.csye6225.reactive_web_service.exception.ServiceUnavailableException;
import com.csye6225.reactive_web_service.types.InstanceMetadata;
import com.csye6225.reactive_web_service.types.NetworkInterfaceMetadata;

import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Component
public class CloudMetadataRetriever {

        private final WebClient client;
        private final CloudPlatformDetector detector;
        private final List<CloudMetadataProvider> providers;

        private final Mono<InstanceMetadata> cachedMetadata;

        public CloudMetadataRetriever(WebClient client, CloudPlatformDetector detector,
                        List<CloudMetadataProvider> providers) {
                this.client = client;
                this.detector = detector;
                this.providers = providers;
                this.cachedMetadata = buildMetadataChain(); // build once, shared forever
        }

        public Mono<InstanceMetadata> getMetadata() {
                return cachedMetadata; // return the same shared Mono every time
        }

        private Mono<CloudMetadataProvider> resolveProvider() {
                return providers.stream()
                                .filter(p -> p.getProvider().equals(detector.getProvider()))
                                .findFirst()
                                .map(Mono::just)
                                .orElseGet(
                                                () -> Mono.error(
                                                                new ServiceUnavailableException(
                                                                                "Unable to retrieve instance metadata. The application may not be running on a supported cloud platform.")));
        }

        private Mono<InstanceMetadata> buildMetadataChain() {
                return resolveProvider().flatMap(provider -> {

                        Mono<String> instanceIdMono = fetch(provider, provider.instanceIdPath());
                        Mono<String> regionMono = fetch(provider, provider.regionPath())
                                        .flatMap(provider::parseRegion);
                        Mono<String> machineTypeMono = fetch(provider, provider.machineTypePath())
                                        .flatMap(provider::parseMachineType);
                        Mono<List<NetworkInterfaceMetadata>> interfacesMono = getNetworkInterfaces();

                        return Mono.zip(instanceIdMono, regionMono, machineTypeMono, interfacesMono)
                                        .map(tuple -> new InstanceMetadata(
                                                        detector.getProvider(),
                                                        tuple.getT1(),
                                                        tuple.getT2(),
                                                        tuple.getT3(),
                                                        tuple.getT4()));
                })
                                .cache(
                                                value -> Duration.ofMinutes(5), // cache success for 5 minutes
                                                error -> Duration.ZERO, // never cache errors
                                                () -> Duration.ZERO // never cache empty
                                );
        }

        public Mono<String> fetch(CloudMetadataProvider p, String path) {
                return this.client.get()
                                .uri(path)
                                .headers(p.defaultHeaders())
                                .retrieve()
                                .bodyToMono(String.class)
                                .timeout(Duration.ofSeconds(2))
                                .retryWhen(
                                                Retry.backoff(3, Duration.ofMillis(500))
                                                                .filter(WebClientRequestException.class::isInstance))
                                .onErrorMap(ex -> new ServiceUnavailableException(
                                                "Unable to retrieve instance metadata. The application may not be running on a supported cloud platform.",
                                                ex));
        }

        public Mono<List<NetworkInterfaceMetadata>> getNetworkInterfaces() {
                return resolveProvider().flatMap(
                                provider -> fetch(provider, provider.networkInterfacesPath())
                                                .flatMapMany(provider::parseNetworkInterfaces)
                                                .flatMap(interfaceId -> {
                                                        Mono<String> privateIpMono = fetch(provider,
                                                                        provider.networkPrivateIpPath().replace(
                                                                                        "<interfaceid>", interfaceId))
                                                                        .flatMap(provider::parsePrivateIp);

                                                        Mono<String> networkNameMono = fetch(provider,
                                                                        provider.networkNamePath().replace(
                                                                                        "<interfaceid>", interfaceId))
                                                                        .flatMap(provider::parseNetworkName);

                                                        Mono<Optional<String>> publicIpMono = fetch(provider,
                                                                        provider.networkPublicIpPath().replace(
                                                                                        "<interfaceid>", interfaceId))
                                                                        .flatMap(provider::parsePublicIp)
                                                                        .map(Optional::of)
                                                                        .onErrorResume(e -> Mono
                                                                                        .just(Optional.empty()));

                                                        return Mono.zip(privateIpMono, publicIpMono, networkNameMono)
                                                                        .map(tuple -> new NetworkInterfaceMetadata(
                                                                                        interfaceId,
                                                                                        tuple.getT1(),
                                                                                        tuple.getT2(),
                                                                                        tuple.getT3()));
                                                })
                                                .collectList());
        }

}
