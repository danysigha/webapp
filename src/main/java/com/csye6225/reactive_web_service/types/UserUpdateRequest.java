package com.csye6225.reactive_web_service.types;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {
    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    @JsonProperty("first_name")
    private String firstName;
    
    @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    @JsonProperty("last_name")
    private String lastName;
    
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    private String password;
    
    private Long id;

    @Email(message = "Username must be a valid email address")
    private String username;
    
    @JsonProperty("account_created")
    private Instant accountCreated;

    @JsonProperty("account_updated")
    private Instant accountUpdated;
}
