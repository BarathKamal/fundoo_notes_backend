package com.bridgelabz.fundoo_eureka_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Starts the Eureka service registry infrastructure application.
 * Tracks registered Fundoo Notes service instances.
 */

// UC21: Spring Cloud Integration
@SpringBootApplication
@EnableEurekaServer
public class FundooEurekaServerApplication {

    // Starts the Eureka dashboard and registry on port 8761.
    public static void main(String[] args) {
        SpringApplication.run(FundooEurekaServerApplication.class, args);
    }
}
