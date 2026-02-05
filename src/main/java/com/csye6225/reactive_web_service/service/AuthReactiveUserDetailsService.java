// package com.csye6225.reactive_web_service.service;

// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.security.core.userdetails.UsernameNotFoundException;
// import org.springframework.stereotype.Service;

// import com.csye6225.reactive_web_service.configuration.AuthUser;
// import com.csye6225.reactive_web_service.repository.UserRepository;
// import lombok.RequiredArgsConstructor;
// import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
// import reactor.core.publisher.Mono;
// import reactor.core.scheduler.Schedulers;

// @Service
// @RequiredArgsConstructor
// public class AuthReactiveUserDetailsService implements ReactiveUserDetailsService {

//     private final UserRepository userRepository;

//     @Override
//     public Mono<UserDetails> findByUsername(String username) {
//         return Mono.fromCallable(() -> 
//                 userRepository.findByUsername(username)
//                     .map(AuthUser::new)
//                     .map(authUser -> (UserDetails) authUser)  // Cast to UserDetails
//                     .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username))
//             )
//             .subscribeOn(Schedulers.boundedElastic());
//     }
// }