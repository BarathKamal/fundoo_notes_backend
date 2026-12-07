package com.bridgelabz.fundoo_notes_backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests security configuration annotations and password encoder behavior.
 * Ensures configured credential encoding uses BCrypt and verifies hashes.
 */
class SecurityConfigTest {
    // Confirms the class is registered as Spring configuration.
    @Test void classHasConfigurationAnnotation() { assertNotNull(SecurityConfig.class.getAnnotation(Configuration.class)); }
    // Confirms web security is enabled by the configuration class.
    @Test void classEnablesWebSecurity() { assertNotNull(SecurityConfig.class.getAnnotation(EnableWebSecurity.class)); }
    // Confirms the configured password encoder implements the standard contract.
    @Test void passwordEncoderUsesContractType() { assertInstanceOf(PasswordEncoder.class, new SecurityConfig().passwordEncoder()); }
    // Confirms the configured encoder is BCrypt-based.
    @Test void passwordEncoderUsesBcrypt() { assertInstanceOf(BCryptPasswordEncoder.class, new SecurityConfig().passwordEncoder()); }
    // Confirms encoding does not expose the original password.
    @Test void passwordEncoderProducesDifferentValue() { assertNotEquals("secret", new SecurityConfig().passwordEncoder().encode("secret")); }
    // Confirms the encoder can verify an encoded password.
    @Test void passwordEncoderMatchesEncodedValue() { PasswordEncoder encoder = new SecurityConfig().passwordEncoder(); assertTrue(encoder.matches("secret", encoder.encode("secret"))); }
}
