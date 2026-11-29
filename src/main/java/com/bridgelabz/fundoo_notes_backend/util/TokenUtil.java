package com.bridgelabz.fundoo_notes_backend.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import com.bridgelabz.fundoo_notes_backend.exception.InvalidCredentialsException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Generates and parses signed JWT tokens for authenticated Fundoo Notes users.
 * Uses configured signing credentials and expiration duration from application properties.
 */

// UC9: Implement NoteService and NoteController for Create and Read Operations
// UC6: Add Password Encoding and Token Generation Utility
@Component
public class TokenUtil {

    private final SecretKey signingKey;
    private final long expirationMs;

    // Injects JWT configuration and prepares the HMAC signing key.
    public TokenUtil(@Value("${jwt.secret.key}") String secretKey,
                     @Value("${jwt.expiration.ms}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    // Generates a signed JWT using the user ID as the subject.
    public String generateToken(Long userId) {
        Date issuedAt = new Date();
        Date expiresAt = new Date(issuedAt.getTime() + expirationMs);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(issuedAt)
                .expiration(expiresAt)
                .signWith(signingKey)
                .compact();
    }

    // Extracts and validates a Bearer token, then returns the user ID subject.
    public Long extractUserId(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new InvalidCredentialsException("Invalid or missing authorization token");
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) {
            throw new InvalidCredentialsException("Invalid or missing authorization token");
        }

        try {
            String subject = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Long.valueOf(subject);
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidCredentialsException("Invalid or expired authorization token");
        }
    }
}
