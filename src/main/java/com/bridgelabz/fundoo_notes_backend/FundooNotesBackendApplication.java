package com.bridgelabz.fundoo_notes_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * This is the main entry point of the Fundoo Notes Backend application.
 * It initializes and launches the Spring Boot application.
 */

// UC21: Spring Cloud Integration
// uc1: create the spring boot project
@SpringBootApplication
public class FundooNotesBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(FundooNotesBackendApplication.class, args);
    }

}
