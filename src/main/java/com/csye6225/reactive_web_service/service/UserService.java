package com.csye6225.reactive_web_service.service;

import java.time.Duration;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.csye6225.reactive_web_service.repository.UserRepository;
import com.csye6225.reactive_web_service.types.UserCreationRequest;
import com.csye6225.reactive_web_service.types.UserCreationResponse;
import com.csye6225.reactive_web_service.types.UserResponse;
import com.csye6225.reactive_web_service.types.UserUpdateRequest;
import com.csye6225.reactive_web_service.exception.ReadOnlyFieldException;
import com.csye6225.reactive_web_service.exception.UsernameConflictException;
import com.csye6225.reactive_web_service.exception.ValidationException;
import com.csye6225.reactive_web_service.model.User;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Mono<UserCreationResponse> createUser(UserCreationRequest userCreationRequest) {
        return Mono.fromCallable(() -> 
            userRepository.findByUsername(userCreationRequest.getUsername())
        )
        .subscribeOn(Schedulers.boundedElastic())
        .timeout(Duration.ofSeconds(5))  // Add timeout
        .flatMap(optionalUser -> {
            if(optionalUser.isPresent()) {
                return Mono.error(new UsernameConflictException(
                    "A user with this email address already exists"
                ));
            }

            return Mono.fromCallable(() -> {
                    User newUser = new User();
                    newUser.setUsername(userCreationRequest.getUsername());
                    newUser.setPassword(passwordEncoder.encode(userCreationRequest.getPassword()));
                    newUser.setFirstName(userCreationRequest.getFirstName());
                    newUser.setLastName(userCreationRequest.getLastName());
                    
                    return userRepository.save(newUser);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5));  // Add timeout
        })
        .map(savedUser -> new UserCreationResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getUsername(),
                savedUser.getAccountCreated(),
                savedUser.getAccountUpdated()
        ));
    }

    public Mono<UserResponse> getCurrentUser(String username) {
        return Mono.fromCallable(() -> 
                userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"))
            )
            .subscribeOn(Schedulers.boundedElastic())
            .timeout(Duration.ofSeconds(5))  // Add timeout
            .map(user -> new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.getAccountCreated(),
                user.getAccountUpdated()
            ));
    }

    @Transactional
    public Mono<Void> updateUser(String username, UserUpdateRequest request) {
        return Mono.fromCallable(() -> 
                userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"))
            )
            .subscribeOn(Schedulers.boundedElastic())
            .timeout(Duration.ofSeconds(5))  // Add timeout
            .flatMap((User currentUser) -> {
                // Check if at least one updatable field is provided
                if (request.getFirstName() == null && 
                    request.getLastName() == null && 
                    request.getPassword() == null) {
                    return Mono.error(new ValidationException(
                        "At least one field must be provided for update"
                    ));
                }
                
                // Check for attempts to update non-updatable fields
                if (request.getId() != null && !request.getId().equals(currentUser.getId())) {
                    return Mono.error(new ReadOnlyFieldException("Field 'id' cannot be updated"));
                }
                if (request.getUsername() != null && !request.getUsername().equals(currentUser.getUsername())) {
                    return Mono.error(new ReadOnlyFieldException("Field 'username' cannot be updated"));
                }
                if (request.getAccountCreated() != null) {
                    return Mono.error(new ReadOnlyFieldException("Field 'account_created' cannot be updated"));
                }
                if (request.getAccountUpdated() != null) {
                    return Mono.error(new ReadOnlyFieldException("Field 'account_updated' cannot be updated"));
                }
                
                // Update only provided fields
                return Mono.fromCallable(() -> {
                    if (request.getFirstName() != null) {
                        currentUser.setFirstName(request.getFirstName());
                    }
                    if (request.getLastName() != null) {
                        currentUser.setLastName(request.getLastName());
                    }
                    if (request.getPassword() != null) {
                        currentUser.setPassword(passwordEncoder.encode(request.getPassword()));
                    }
                    
                    return userRepository.save(currentUser);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5));  // Add timeout
            })
            .then();
    }
}
