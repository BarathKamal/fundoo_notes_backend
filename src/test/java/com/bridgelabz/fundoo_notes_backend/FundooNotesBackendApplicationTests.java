package com.bridgelabz.fundoo_notes_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifies that the Spring application context loads under the isolated test profile.
 * It uses H2 for tests and does not connect to the real MySQL database.
 */

// UC18: Spring Batch JUnit Testing
@SpringBootTest
@ActiveProfiles("test")
class FundooNotesBackendApplicationTests {

    // Loads the application context and verifies test bean initialization.
    @Test
    void contextLoads() {
    }

}
