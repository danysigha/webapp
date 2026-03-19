package com.csye6225.reactive_web_service.configuration;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class MetricsFilter implements WebFilter {

    private final MeterRegistry meterRegistry;

    public MetricsFilter(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String method = exchange.getRequest().getMethod().toString();
        String path = exchange.getRequest().getPath().toString();

        long startTime = System.currentTimeMillis();

        // Increment counter for each API call
        meterRegistry.counter("api.requests.total", "method", method, "path", path).increment();

        return chain.filter(exchange)
                .doFinally(signalType -> {
                    long duration = System.currentTimeMillis() - startTime;

                    // Record timer for API call duration
                    meterRegistry.timer("api.request.duration",
                            "method", method,
                            "path", path,
                            "status", String.valueOf(exchange.getResponse().getStatusCode()))
                            .record(duration, java.util.concurrent.TimeUnit.MILLISECONDS);

                    log.debug("API call: {} {} completed in {} ms", method, path, duration);
                });
    }
}
