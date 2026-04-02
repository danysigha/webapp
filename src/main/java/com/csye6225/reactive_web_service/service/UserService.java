package com.csye6225.reactive_web_service.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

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

import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MeterRegistry meterRegistry;
    private final SnsPublisherService snsPublisherService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, MeterRegistry meterRegistry, SnsPublisherService snsPublisherService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.meterRegistry = meterRegistry;
        this.snsPublisherService = snsPublisherService;
    }

    // Remove @Transactional - handle in one callable
    public Mono<UserCreationResponse> createUser(UserCreationRequest userCreationRequest) {
        log.debug("Attempting to create new user: {}", userCreationRequest.getUsername());
        return Mono.fromCallable(() -> 
            meterRegistry.timer("db.user.create").record(() -> {
                // ALL database operations in ONE callable = ONE transaction
                var existingUser = userRepository.findByUsername(userCreationRequest.getUsername());

                if (existingUser.isPresent()) {
                    log.warn("User creation failed: username already exists - {}", userCreationRequest.getUsername());
                    throw new UsernameConflictException(
                            "A user with this email address already exists");
                }

                log.debug("Creating new user with username: {}", userCreationRequest.getUsername());
                User newUser = new User();
                newUser.setUsername(userCreationRequest.getUsername());
                newUser.setPassword(passwordEncoder.encode(userCreationRequest.getPassword()));
                newUser.setFirstName(userCreationRequest.getFirstName());
                newUser.setLastName(userCreationRequest.getLastName());
                newUser.setEmailVerified(false);

                User savedUser = userRepository.save(newUser);
                log.info("User created successfully - ID: {}, Username: {}", savedUser.getId(), savedUser.getUsername());

                // Generate verification token
                UUID verificationToken = UUID.randomUUID();
                Instant tokenExpiry = Instant.now().plusSeconds(60); // 1 minute expiry

                // Update user with token and expiry
                savedUser.setVerificationToken(verificationToken);
                savedUser.setTokenExpiry(tokenExpiry);
                User updatedUser = userRepository.save(savedUser);
                log.debug("Verification token generated for user: {}", savedUser.getId());

                // Publish to SNS
                try {
                    snsPublisherService.publishEmailVerification(savedUser.getUsername(), verificationToken);
                    log.info("Email verification published to SNS for user: {}", savedUser.getId());
                } catch (Exception e) {
                    log.error("Failed to publish to SNS for user: {}", savedUser.getId(), e);
                    // Continue with user creation even if SNS publish fails
                }

                return new UserCreationResponse(
                        updatedUser.getId(),
                        updatedUser.getFirstName(),
                        updatedUser.getLastName(),
                        updatedUser.getUsername(),
                        updatedUser.getAccountCreated(),
                        updatedUser.getAccountUpdated());
            })
        )
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5));
    }

    public Mono<UserResponse> getCurrentUser(String username) {
        log.debug("Fetching user data for: {}", username);
        return Mono.fromCallable(() -> 
            meterRegistry.timer("db.user.read").record(() -> {
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> {
                            log.warn("User not found: {}", username);
                            return new UsernameNotFoundException("User not found");
                        });

                log.debug("User retrieved successfully: {}", username);
                return new UserResponse(
                        user.getId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getUsername(),
                        user.getAccountCreated(),
                        user.getAccountUpdated());
            })
        )
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5));
    }

    public Mono<Void> updateUser(String username, UserUpdateRequest request) {
        log.debug("Updating user: {}", username);
        return Mono.fromCallable(() -> 
            meterRegistry.timer("db.user.update").record(() -> {
                // ALL validation and database operations in ONE callable
                User currentUser = userRepository.findByUsername(username)
                        .orElseThrow(() -> {
                            log.warn("User update failed: user not found - {}", username);
                            return new UsernameNotFoundException("User not found");
                        });

                // Check if at least one updatable field is provided
                if (request.getFirstName() == null &&
                        request.getLastName() == null &&
                        request.getPassword() == null) {
                    log.warn("User update failed: no updatable fields provided for user - {}", username);
                    throw new BadRequestException(
                            "At least one field must be provided for update");
                }

                // Check for attempts to update non-updatable fields
                if (request.getId() != null && !request.getId().equals(currentUser.getId())) {
                    log.warn("User update failed: attempt to modify read-only field 'id' for user - {}", username);
                    throw new ReadOnlyFieldException("Field 'id' cannot be updated");
                }
                if (request.getUsername() != null && !request.getUsername().equals(currentUser.getUsername())) {
                    log.warn("User update failed: attempt to modify read-only field 'username' for user - {}", username);
                    throw new ReadOnlyFieldException("Field 'username' cannot be updated");
                }
                if (request.getAccountCreated() != null) {
                    log.warn("User update failed: attempt to modify read-only field 'account_created' for user - {}", username);
                    throw new ReadOnlyFieldException("Field 'account_created' cannot be updated");
                }
                if (request.getAccountUpdated() != null) {
                    log.warn("User update failed: attempt to modify read-only field 'account_updated' for user - {}", username);
                    throw new ReadOnlyFieldException("Field 'account_updated' cannot be updated");
                }

                // Update only provided fields
                if (request.getFirstName() != null) {
                    log.debug("Updating first name for user: {}", username);
                    currentUser.setFirstName(request.getFirstName());
                }
                if (request.getLastName() != null) {
                    log.debug("Updating last name for user: {}", username);
                    currentUser.setLastName(request.getLastName());
                }
                if (request.getPassword() != null) {
                    log.debug("Updating password for user: {}", username);
                    currentUser.setPassword(passwordEncoder.encode(request.getPassword()));
                }

                userRepository.save(currentUser);
                log.info("User updated successfully: {}", username);
                return null;
            })
        )
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(5))
                .then();
    }

    public Mono<Void> validateEmail(String email, UUID token) {
        log.debug("Validating email for user: {} with token: {}", email, token);
        return Mono.fromCallable(() -> 
            meterRegistry.timer("db.user.validate-email").record(() -> {
                User user = userRepository.findByUsernameAndVerificationToken(email, token)
                        .orElseThrow(() -> {
                            log.warn("Email validation failed: user not found or invalid token for email: {}", email);
                            throw new BadRequestException("Invalid email or token");
                        });

                // Check if token has expired
                if (user.getTokenExpiry() != null && Instant.now().isAfter(user.getTokenExpiry())) {
                    log.warn("Email validation failed: token expired for email: {}", email);
                    throw new BadRequestException("Verification token has expired");
                }

                // Mark email as verified and clear token
                user.setEmailVerified(true);
                user.setVerificationToken(null);
                user.setTokenExpiry(null);
                userRepository.save(user);

                log.info("Email verified successfully for user: {}", user.getId());
                return null;
            })
        )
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