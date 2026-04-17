package com.csye6225.reactive_web_service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.csye6225.reactive_web_service.handler.ApiHandler;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;

@Configuration
public class RouterConfig {

    @Bean
    public RouterFunction<ServerResponse> apiRoutes(ApiHandler handler) {
        return RouterFunctions
                .route(RequestPredicates.path("/healthz"), handler::healthCheck)
                .andRoute(RequestPredicates.path("/health"), handler::healthCheck)
                .andRoute(POST("/v1/user"), handler::createUser)
                .andRoute(GET("/v1/user/self"), handler::getCurrentUser)
                .andRoute(PUT("/v1/user/self"), handler::updateUser)
                .andRoute(GET("/v1/validateEmail"), handler::validateEmail)
                .andRoute(RequestPredicates.path("/v1/metadata"), handler::getCloudMetadata)
                .andRoute(GET("/v1/courses"), handler::getAllCourses)
                .andRoute(POST("/v1/courses"), handler::createCourse)
                .andRoute(GET("/v1/courses/{course_id}"), handler::getCourse)
                .andRoute(PUT("/v1/courses/{course_id}"), handler::updateCourse)
                .andRoute(DELETE("/v1/courses/{course_id}"), handler::deleteCourse)
                .andRoute(POST("/v1/courses/{course_id}/syllabus"), handler::createSyllabus)
                .andRoute(GET("/v1/courses/{course_id}/syllabus"), handler::getSyllabus)
                .andRoute(DELETE("/v1/courses/{course_id}/syllabus"), handler::deleteSyllabus);
        // Add more routes here
    }
}

// Spring configuration consists of at least one and typically more
// than one bean definition that the container must manage. Java configuration
// typically uses @Bean-annotated methods within a @Configuration class, each
// corresponding to one bean definition.

// These bean definitions correspond to the actual objects that make up your
// application.

// This is functional routing in Spring WebFlux - an alternative to the
// traditional @RestController / @RequestMapping approach.

// This is router-based configuration for defining your API endpoints.
// Instead of using annotations on controller methods, you define routes
// functionally.

// **Flow:**

// 1. HTTP Request arrives
// ↓
// 2. Spring checks RouterFunction routes in order
// ↓
// 3. First matching route found
// ↓
// 4. Calls the handler method
// ↓
// 5. Handler returns Mono<ServerResponse>
// ↓
// 6. Spring sends response to client

// Annotated vs Functional Routing
// Feature Annotated (@RestController) Functional (RouterFunction)
// Style Declarative annotations Programmatic/functional
// Configuration Scattered across classes Centralized in one place
// Composability Limited Highly composable
// Type Safety Less (strings in annotations) More (compile-time checks)
// Testing Need full context Can test handlers in isolation
// Learning Curve Easier for beginners Steeper, more functional
