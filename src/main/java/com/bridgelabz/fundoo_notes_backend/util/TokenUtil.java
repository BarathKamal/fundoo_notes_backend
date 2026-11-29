package com.bridgelabz.fundoo_notes_backend.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Generates signed JWT tokens for authenticated Fundoo Notes users.
 * Reads the signing secret and expiration duration from application properties.
 */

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
}
