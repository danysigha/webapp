package com.csye6225.reactive_web_service.types;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;  // ← Changed from ObjectMapper

import java.time.Instant;

@Component
public class ErrorResponseWriter {
    
    private final JsonMapper jsonMapper;  // ← Changed type
    
    public ErrorResponseWriter(JsonMapper jsonMapper) {  // ← Changed parameter type
        this.jsonMapper = jsonMapper;
    }
    
    public Mono<Void> writeErrorResponse(
            ServerWebExchange exchange,
            HttpStatus status,
            String error,
            String message) {
        
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        ErrorResponse errorResponse = new ErrorResponse(
            error,
            message,
            Instant.now(),
            exchange.getRequest().getPath().value()
        );
        
        try {
            byte[] bytes = jsonMapper.writeValueAsBytes(errorResponse);  // ← Use jsonMapper
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}