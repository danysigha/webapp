package com.csye6225.reactive_web_service.service;

import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import com.csye6225.reactive_web_service.repository.UserRepository;

import java.time.Duration;

@Service
public class CustomUserDetailsService implements ReactiveUserDetailsService {
    
    private final UserRepository userRepository;
    
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return Mono.fromCallable(() -> 
                userRepository.findByUsername(username)
            )
            .subscribeOn(Schedulers.boundedElastic())
            .timeout(Duration.ofSeconds(5))
            .flatMap(optionalUser -> {
                if (optionalUser.isEmpty()) {
                    return Mono.error(new UsernameNotFoundException("User not found: " + username));
                }
                
                com.csye6225.reactive_web_service.model.User user = optionalUser.get();
                
                UserDetails userDetails = User.builder()
                    .username(user.getUsername())
                    .password(user.getPassword())  // Already BCrypt encoded
                    .roles("USER")
                    .build();
                
                return Mono.just(userDetails);
            });
    }
}