package com.csye6225.reactive_web_service.service;

import java.time.Duration;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.csye6225.reactive_web_service.repository.UserRepository;
import com.csye6225.reactive_web_service.types.UserCreationRequest;
import com.csye6225.reactive_web_service.types.UserCreationResponse;
import com.csye6225.reactive_web_service.types.UserResponse;
import com.csye6225.reactive_web_service.types.UserUpdateRequest;
import com.csye6225.reactive_web_service.exception.BadRequestException;
import com.csye6225.reactive_web_service.exception.ReadOnlyFieldException;
import com.csye6225.reactive_web_service.exception.UsernameConflictException;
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

    // Remove @Transactional - handle in one callable
    public Mono<UserCreationResponse> createUser(UserCreationRequest userCreationRequest) {
        return Mono.fromCallable(() -> {
            // ALL database operations in ONE callable = ONE transaction
            var existingUser = userRepository.findByUsername(userCreationRequest.getUsername());

            if (existingUser.isPresent()) {
                throw new UsernameConflictException(
                        "A user with this email address already exists");
            }

            User newUser = new User();
            newUser.setUsername(userCreationRequest.getUsername());
            newUser.setPassword(passwordEncoder.encode(userCreationRequest.getPassword()));
            newUser.setFirstName(userCreationRequest.getFirstName());
            newUser.setLastName(userCreationRequest.getLastName());

            User savedUser = userRepository.save(newUser);

            return new UserCreationResponse(
                    savedUser.getId(),
                    savedUser.getFirstName(),
                    savedUser.getLastName(),
                    savedUser.getUsername(),
                    savedUser.getAccountCreated(),
                    savedUser.getAccountUpdated());
        })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5));
    }

    public Mono<UserResponse> getCurrentUser(String username) {
        return Mono.fromCallable(() -> {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            return new UserResponse(
                    user.getId(),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getUsername(),
                    user.getAccountCreated(),
                    user.getAccountUpdated());
        })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5));
    }

    public Mono<Void> updateUser(String username, UserUpdateRequest request) {
        return Mono.fromCallable(() -> {
            // ALL validation and database operations in ONE callable
            User currentUser = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            // Check if at least one updatable field is provided
            if (request.getFirstName() == null &&
                    request.getLastName() == null &&
                    request.getPassword() == null) {
                throw new BadRequestException(
                        "At least one field must be provided for update");
            }

            // Check for attempts to update non-updatable fields
            if (request.getId() != null && !request.getId().equals(currentUser.getId())) {
                throw new ReadOnlyFieldException("Field 'id' cannot be updated");
            }
            if (request.getUsername() != null && !request.getUsername().equals(currentUser.getUsername())) {
                throw new ReadOnlyFieldException("Field 'username' cannot be updated");
            }
            if (request.getAccountCreated() != null) {
                throw new ReadOnlyFieldException("Field 'account_created' cannot be updated");
            }
            if (request.getAccountUpdated() != null) {
                throw new ReadOnlyFieldException("Field 'account_updated' cannot be updated");
            }

            // Update only provided fields
            if (request.getFirstName() != null) {
                currentUser.setFirstName(request.getFirstName());
            }
            if (request.getLastName() != null) {
                currentUser.setLastName(request.getLastName());
            }
            if (request.getPassword() != null) {
                currentUser.setPassword(passwordEncoder.encode(request.getPassword()));
            }

            userRepository.save(currentUser);
            return null; // Mono<Void>
        })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5))
                .then();
    }
}


// ============================================================================
// REACTIVE + BLOCKING JPA PATTERN
// ============================================================================
//
// PROBLEM: @Transactional doesn't work with reactive code because:
// - @Transactional uses ThreadLocal to track transactions
// - Reactive code switches threads constantly (Thread-1 → Thread-2 → Thread-3)
// - The transaction context gets lost when switching threads
//
// SOLUTION: Use Mono.fromCallable() + Schedulers.boundedElastic()
// - Mono.fromCallable(() -> { blocking code }) wraps blocking JPA operations
// - subscribeOn(Schedulers.boundedElastic()) runs it on a thread pool designed for blocking calls
// - ALL code inside ONE fromCallable() runs on the SAME thread
// - JPA automatically creates a transaction for the first repository call
// - All subsequent repository calls in that callable reuse the same transaction
// - When callable completes successfully, transaction commits
// - If any exception is thrown, transaction rolls back
//
// EXAMPLE - Multiple operations in one transaction:
// Mono.fromCallable(() -> {
//     User user = userRepository.findById(id).orElseThrow();  // Opens transaction
//     user.setName("New");
//     userRepository.save(user);                              // Reuses transaction
//     healthCheckRepository.save(new HealthCheck());          // Reuses transaction
//     return user;                                            // Commits all changes
// }).subscribeOn(Schedulers.boundedElastic());
//
// KEY RULE: One Mono.fromCallable() per method = One transaction
// ============================================================================