package com.csye6225.reactive_web_service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.csye6225.reactive_web_service.handler.ApiHandler;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;


@Configuration
public class RouterConfig {

    @Bean
    public RouterFunction<ServerResponse> apiRoutes(ApiHandler handler) {
        return RouterFunctions
                .route(GET("/healthz"), handler::healthCheck)
                .andRoute(RequestPredicates.path("/healthz"), handler::healthCheck)
                .andRoute(POST("/api/auth/token"), handler::authenticate)
                .andRoute(POST("/v1/user"), handler::createUser)
                .andRoute(GET("/v1/user/self"), handler::getCurrentUser)
                .andRoute(PUT("/v1/user/self"), handler::updateUser);
                // Add more routes here
    }
}