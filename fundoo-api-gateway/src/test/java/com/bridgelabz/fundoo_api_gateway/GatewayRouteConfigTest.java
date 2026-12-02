package com.bridgelabz.fundoo_api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies UC22 route IDs and Eureka load-balanced destinations.
 * It uses the route configuration directly without requiring Eureka to run.
 */

// UC22: API Gateway and Service Discovery
@SpringBootTest(classes = FundooApiGatewayApplication.class,
        properties = "spring.cloud.discovery.enabled=false")
class GatewayRouteConfigTest {

    @Autowired
    private RouteLocator routeLocator;

    // Verifies users, notes, Redis test, and batch routes use Eureka load balancing.
    @Test
    void routesFundooServiceThroughEureka() {
        List<Route> routes = routeLocator.getRoutes().collectList().block();
        assertEquals(4, routes.size());

        assertTrue(routes.stream().anyMatch(route ->
                "fundoo-users".equals(route.getId())
                        && "lb://FUNDOO-NOTES-SERVICE".equals(route.getUri().toString())));
        assertTrue(routes.stream().anyMatch(route ->
                "fundoo-notes".equals(route.getId())
                        && "lb://FUNDOO-NOTES-SERVICE".equals(route.getUri().toString())));
        assertTrue(routes.stream().anyMatch(route ->
                "fundoo-redis-test".equals(route.getId())
                        && "lb://FUNDOO-NOTES-SERVICE".equals(route.getUri().toString())));
        assertTrue(routes.stream().anyMatch(route ->
                "fundoo-batch".equals(route.getId())
                        && "lb://FUNDOO-NOTES-SERVICE".equals(route.getUri().toString())));
    }
}
