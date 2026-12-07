package com.bridgelabz.fundoo_notes_backend.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests JWT creation and claims produced by TokenUtil.
 * Checks token signature, subject, timestamps, and weak-key rejection.
 */
class TokenUtilTest {
    private static final String SECRET = "fundoo-test-signing-secret-key-0123456789";
    // Confirms token generation returns a nonempty compact token.
    @Test void generateTokenReturnsCompactValue() { assertFalse(new TokenUtil(SECRET, 60_000).generateToken(9L).isBlank()); }
    // Confirms the generated token uses the user's ID as subject.
    @Test void tokenSubjectContainsUserId() { assertEquals("9", claims(new TokenUtil(SECRET, 60_000).generateToken(9L)).getSubject()); }
    // Confirms generated tokens include an issued-at claim.
    @Test void tokenContainsIssuedAtClaim() { assertNotNull(claims(new TokenUtil(SECRET, 60_000).generateToken(9L)).getIssuedAt()); }
    // Confirms generated tokens include an expiration claim.
    @Test void tokenContainsExpirationClaim() { assertNotNull(claims(new TokenUtil(SECRET, 60_000).generateToken(9L)).getExpiration()); }
    // Confirms expiration follows the issued-at timestamp.
    @Test void expirationFollowsIssuedAt() { var claims = claims(new TokenUtil(SECRET, 60_000).generateToken(9L)); assertTrue(claims.getExpiration().after(claims.getIssuedAt())); }
    // Confirms the utility rejects a secret that is too short for HMAC.
    @Test void rejectsWeakSigningSecret() { assertThrows(io.jsonwebtoken.security.WeakKeyException.class, () -> new TokenUtil("short", 60_000)); }
    // Parses a generated token with the matching HMAC key.
    private io.jsonwebtoken.Claims claims(String token) { SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)); return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
