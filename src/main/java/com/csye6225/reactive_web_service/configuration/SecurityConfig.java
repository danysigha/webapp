package com.csye6225.reactive_web_service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

import com.csye6225.reactive_web_service.types.ErrorResponse;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.security.config.Customizer.withDefaults;

import java.time.Instant;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(auth -> auth
                        .pathMatchers("/hello").permitAll() // hello endpoint open
                        .pathMatchers("/api/auth/token").permitAll() // login endpoint open
                        .pathMatchers("/v1/user").permitAll()
                        .pathMatchers("/healthz").permitAll()
                        .anyExchange().authenticated()               // everything else secured
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(withDefaults())
                    .authenticationEntryPoint((exchange, ex) -> {
                        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                        
                        ErrorResponse errorResponse = new ErrorResponse(
                            "Unauthorized",
                            "Authentication credentials are missing or invalid",
                            Instant.now(),
                            exchange.getRequest().getPath().value()
                        );
                        
                        try {
                            byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);
                            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
                            return exchange.getResponse().writeWith(Mono.just(buffer));
                        } catch (Exception e) {
                            return Mono.error(e);
                        }
                    })
                ) // JWT resource server
                .build();
    }

    @Bean
    public ReactiveAuthenticationManager reactiveAuthenticationManager(ReactiveUserDetailsService userDetailsService,
                                                                       PasswordEncoder passwordEncoder) {
        UserDetailsRepositoryReactiveAuthenticationManager manager =
                new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        manager.setPasswordEncoder(passwordEncoder);
        return manager;
    }
    
}
