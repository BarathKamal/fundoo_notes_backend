package com.bridgelabz.fundoo_config_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Starts the local Spring Cloud Config Server infrastructure application.
 * Serves centralized properties to Fundoo Notes and other configured clients.
 */

// UC21: Spring Cloud Integration
@SpringBootApplication
@EnableConfigServer
public class FundooConfigServerApplication {

    // Starts the Config Server on the configured infrastructure port.
    public static void main(String[] args) {
        SpringApplication.run(FundooConfigServerApplication.class, args);
    }
}
