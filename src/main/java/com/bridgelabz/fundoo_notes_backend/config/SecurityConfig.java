package com.bridgelabz.fundoo_notes_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configures application security components used for credential protection.
 * Exposes a BCrypt password encoder as a reusable Spring bean.
 */

// UC19: Excel Integration
// UC18: Spring Batch Integration
// UC17: Token and OTP Caching
// UC9: Implement NoteService and NoteController for Create and Read Operations
// UC15: Redis Integration
// UC6: Add Password Encoding and Token Generation Utility
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Configures public authentication endpoints while protecting all other requests.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST,
                                "/api/users/register",
                                "/api/users/login",
                                "/api/users/logout",
                                "/api/users/password-reset/request",
                                "/api/users/password-reset/confirm").permitAll()
                        .requestMatchers("/api/notes/**").permitAll()
                        .requestMatchers("/api/redis-test/**").permitAll()
                        .requestMatchers("/api/batch/jobs/notes/**").permitAll()
                        .requestMatchers("/api/batch/excel/notes/**").permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }

    // Creates the password encoder used for registration and login verification.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
