package com.csye6225.reactive_web_service.types;

public record AuthResponse(
        String token,
        String username,
        Long expiresAt
) {}

