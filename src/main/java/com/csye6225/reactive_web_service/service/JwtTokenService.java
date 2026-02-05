// package com.csye6225.reactive_web_service.service;

// import java.time.Instant;
// import java.time.temporal.ChronoUnit;

// import org.springframework.security.core.Authentication;
// import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
// import org.springframework.security.oauth2.jwt.JwsHeader;
// import org.springframework.security.oauth2.jwt.JwtClaimsSet;
// import org.springframework.security.oauth2.jwt.JwtEncoder;
// import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
// import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
// import org.springframework.stereotype.Service;

// import lombok.RequiredArgsConstructor;
// import reactor.core.publisher.Mono;

// @Service
// @RequiredArgsConstructor
// public class JwtTokenService {

//     private final JwtEncoder encoder;
//     private final ReactiveJwtDecoder decoder;

//     public String generateToken(Authentication authentication) {
//         Instant now = Instant.now();
//         String scope = "ROLE_ADMIN";
//         JwtClaimsSet claims = JwtClaimsSet.builder()
//                 .issuer("self")
//                 .issuedAt(now)
//                 .expiresAt(now.plus(1, ChronoUnit.HOURS))
//                 .subject(authentication.getName())
//                 .claim("scope", scope)
//                 .build();
//         var encoderParameters = JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims);
//         return this.encoder.encode(encoderParameters).getTokenValue();
//     }

//     public Mono<Long> extractExpirationTime(String token) {
//         return decoder.decode(token)
//                       .map(jwt -> jwt.getExpiresAt().toEpochMilli());
//     }
// }