// package com.csye6225.reactive_web_service.configuration;

// import javax.crypto.spec.SecretKeySpec;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
// import org.springframework.security.oauth2.jwt.JwtEncoder;
// import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
// import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
// import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
// import com.nimbusds.jose.jwk.source.ImmutableSecret;
// import org.springframework.beans.factory.annotation.Value;

// @Configuration
// public class JwtConfig {
    
//     @Value("${jwt.key}")
//     private String jwtKey;

//     @Bean
//     public JwtEncoder jwtEncoder() {
//         return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey.getBytes()));
//     }

//     @Bean
//     public ReactiveJwtDecoder reactiveJwtDecoder() {
//         byte[] bytes = jwtKey.getBytes();
//         SecretKeySpec originalKey = new SecretKeySpec(bytes, 0, bytes.length, "HmacSHA256");
//         return NimbusReactiveJwtDecoder.withSecretKey(originalKey)
//             .macAlgorithm(MacAlgorithm.HS256)
//             .build();
//     }
// }