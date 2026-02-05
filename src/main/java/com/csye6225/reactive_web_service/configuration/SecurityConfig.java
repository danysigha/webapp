package com.csye6225.reactive_web_service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsPasswordService;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

import com.csye6225.reactive_web_service.repository.UserRepository;
import com.csye6225.reactive_web_service.service.CustomUserDetailsService;
import com.csye6225.reactive_web_service.types.ErrorResponse;
import tools.jackson.databind.json.JsonMapper;
import reactor.core.publisher.Mono;

import static org.springframework.security.config.Customizer.withDefaults;

import java.time.Instant;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private final JsonMapper jsonMapper;
    
    public SecurityConfig(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(auth -> auth
                .pathMatchers("/v1/user").permitAll()
                .pathMatchers("/healthz").permitAll()
                .anyExchange().authenticated()
            )
            .httpBasic(basic -> basic
                .authenticationEntryPoint((exchange, ex) -> {
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    exchange.getResponse().getHeaders().set("WWW-Authenticate", "Basic realm=\"API\"");
                    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                    
                    ErrorResponse errorResponse = new ErrorResponse(
                        "Unauthorized",
                        "Authentication credentials are missing or invalid",
                        Instant.now(),
                        exchange.getRequest().getPath().value()
                    );
                    
                    try {
                        byte[] bytes = jsonMapper.writeValueAsBytes(errorResponse);
                        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
                        return exchange.getResponse().writeWith(Mono.just(buffer));
                    } catch (Exception e) {
                        return Mono.error(e);
                    }
                })
            )
            .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ReactiveUserDetailsService reactiveUserDetailsService(
            UserRepository userRepository) {
        return new CustomUserDetailsService(userRepository);
    }

    @Bean
    public ReactiveUserDetailsPasswordService reactiveUserDetailsPasswordService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return (userDetails, newPassword) -> {
            // This would be called if Spring Security wants to update a user's password
            // For Basic Auth, this is rarely used, but the bean must exist
            return Mono.just(userDetails);
        };
    }
}

    // @Bean
    // public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
    //     return http
    //             .csrf(ServerHttpSecurity.CsrfSpec::disable)
    //             .authorizeExchange(auth -> auth
    //                     .pathMatchers("/hello").permitAll() // hello endpoint open
    //                     .pathMatchers("/api/auth/token").permitAll() // login endpoint open
    //                     .pathMatchers("/v1/user").permitAll()
    //                     .pathMatchers("/healthz").permitAll()
    //                     .anyExchange().authenticated()               // everything else secured
    //             )
    //             .oauth2ResourceServer(oauth2 -> oauth2
    //                 .jwt(withDefaults())
                    // .authenticationEntryPoint((exchange, ex) -> {
                    //     exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    //     exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                        
                    //     ErrorResponse errorResponse = new ErrorResponse(
                    //         "Unauthorized",
                    //         "Authentication credentials are missing or invalid",
                    //         Instant.now(),
                    //         exchange.getRequest().getPath().value()
                    //     );
                        
                        // try {
                        //     byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);
                        //     DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
                        //     return exchange.getResponse().writeWith(Mono.just(buffer));
                        // } catch (Exception e) {
                        //     return Mono.error(e);
                        // }
    //                 })
    //             ) // JWT resource server
    //             .build();
    // }

    
    // @Bean
    // public ReactiveAuthenticationManager reactiveAuthenticationManager(ReactiveUserDetailsService userDetailsService,
    //                                                                    PasswordEncoder passwordEncoder) {
    //     UserDetailsRepositoryReactiveAuthenticationManager manager =
    //             new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
    //     manager.setPasswordEncoder(passwordEncoder);
    //     return manager;
    // }
