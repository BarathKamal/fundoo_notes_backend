package com.bridgelabz.fundoo_api_gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures load-balanced Spring Cloud Gateway routes to Fundoo Notes.
 * Routes preserve their original paths through Eureka discovery.
 */

// UC22: API Gateway and Service Discovery
@Configuration
public class GatewayRouteConfig {

    // Creates routes for users, notes, Redis test, and batch endpoints.
    @Bean
    public RouteLocator fundooRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("fundoo-users", route -> route
                        .path("/api/users/**")
                        .uri("lb://FUNDOO-NOTES-SERVICE"))
                .route("fundoo-notes", route -> route
                        .path("/api/notes/**")
                        .uri("lb://FUNDOO-NOTES-SERVICE"))
                .route("fundoo-redis-test", route -> route
                        .path("/api/redis-test/**")
                        .uri("lb://FUNDOO-NOTES-SERVICE"))
                .route("fundoo-batch", route -> route
                        .path("/api/batch/**")
                        .uri("lb://FUNDOO-NOTES-SERVICE"))
                .build();
    }
}
