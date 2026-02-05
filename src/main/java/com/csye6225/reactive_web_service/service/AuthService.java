// package com.csye6225.reactive_web_service.service;

// import org.springframework.security.authentication.ReactiveAuthenticationManager;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.stereotype.Service;

// import com.csye6225.reactive_web_service.types.AuthRequest;
// import com.csye6225.reactive_web_service.types.AuthResponse;

// import lombok.RequiredArgsConstructor;
// import reactor.core.publisher.Mono;

// @Service
// @RequiredArgsConstructor
// public class AuthService {

//     private final ReactiveAuthenticationManager authenticationManager;
//     private final JwtTokenService jwtTokenService;

//     public Mono<AuthResponse> authenticate(AuthRequest authRequest) {

//         var token = new UsernamePasswordAuthenticationToken(
//                 authRequest.getUsername(),
//                 authRequest.getPassword()
//         );

//         return authenticationManager.authenticate(token)
//                 .flatMap(authentication -> {
//                     String jwtToken = jwtTokenService.generateToken(authentication);
                    
//                     return jwtTokenService.extractExpirationTime(jwtToken)
//                             .map(expiresAt -> new AuthResponse(
//                                     jwtToken,
//                                     authentication.getName(),
//                                     expiresAt
//                             ));
//                 });
//     }
// }