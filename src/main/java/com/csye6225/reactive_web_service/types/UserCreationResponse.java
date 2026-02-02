package com.csye6225.reactive_web_service.types;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

import lombok.AllArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserCreationResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String username;
    private Instant accountCreated;
    private Instant accountUpdated;
}