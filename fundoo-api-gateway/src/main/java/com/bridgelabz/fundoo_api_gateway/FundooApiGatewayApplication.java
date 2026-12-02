package com.bridgelabz.fundoo_api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Starts the UC22 reactive API Gateway application.
 * Registers with Eureka and routes requests to the Fundoo Notes modular monolith.
 */

// UC22: API Gateway and Service Discovery
@SpringBootApplication
@EnableDiscoveryClient
public class FundooApiGatewayApplication {

    // Starts the API Gateway on port 8080.
    public static void main(String[] args) {
        SpringApplication.run(FundooApiGatewayApplication.class, args);
    }
}
