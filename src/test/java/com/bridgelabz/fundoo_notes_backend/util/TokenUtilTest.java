package com.bridgelabz.fundoo_notes_backend.util;

import com.bridgelabz.fundoo_notes_backend.exception.InvalidCredentialsException;
import com.bridgelabz.fundoo_notes_backend.service.TokenAndOtpCacheService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests JWT generation, claim extraction, and Redis blacklist enforcement.
 * Ensures signed tokens identify users and blacklisted tokens are rejected.
 */
class TokenUtilTest {
    private static final String SECRET = "fundoo-test-signing-secret-key-0123456789";
    private TokenAndOtpCacheService cache;
    private TokenUtil tokenUtil;
    // Creates the token utility with a mocked blacklist cache.
    @BeforeEach void setUp() { cache = mock(TokenAndOtpCacheService.class); tokenUtil = new TokenUtil(SECRET, 60_000, cache); }
    // Confirms token generation returns a nonempty compact token.
    @Test void generateTokenReturnsCompactValue() { assertFalse(tokenUtil.generateToken(9L).isBlank()); }
    // Confirms the generated token uses the user's ID as subject.
    @Test void tokenSubjectContainsUserId() { assertEquals("9", claims(tokenUtil.generateToken(9L)).getSubject()); }
    // Confirms generated tokens contain issue and expiry dates in order.
    @Test void tokenContainsOrderedTimestamps() { var claims = claims(tokenUtil.generateToken(9L)); assertAll(() -> assertNotNull(claims.getIssuedAt()), () -> assertTrue(claims.getExpiration().after(claims.getIssuedAt()))); }
    // Confirms token extraction returns the numeric user subject.
    @Test void extractUserIdReturnsSubject() { String token = tokenUtil.generateToken(9L); assertEquals(9L, tokenUtil.extractUserId("Bearer " + token)); verify(cache).isBlacklisted(token); }
    // Confirms an invalid bearer header is rejected before cache lookup.
    @Test void rejectsMalformedAuthorizationHeader() { assertThrows(InvalidCredentialsException.class, () -> tokenUtil.extractUserId("token")); verifyNoInteractions(cache); }
    // Confirms a token found on the blacklist is rejected.
    @Test void rejectsBlacklistedToken() { String token = tokenUtil.generateToken(9L); when(cache.isBlacklisted(token)).thenReturn(true); assertThrows(InvalidCredentialsException.class, () -> tokenUtil.extractUserId("Bearer " + token)); }
    // Confirms logout stores a valid token in the blacklist until expiry.
    @Test void blacklistTokenStoresTokenWithRemainingTtl() { String token = tokenUtil.generateToken(9L); tokenUtil.blacklistToken("Bearer " + token); verify(cache).blacklistToken(eq(token), argThat(ttl -> !ttl.isZero() && !ttl.isNegative())); }
    // Parses a generated token with the matching HMAC key.
    private io.jsonwebtoken.Claims claims(String token) { SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)); return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
