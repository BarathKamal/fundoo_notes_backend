package com.bridgelabz.fundoo_api_gateway;

import com.bridgelabz.fundoo_api_gateway.filter.JwtAuthenticationFilter;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies UC22 JWT public, protected, valid, missing, and invalid route behavior.
 * It executes the filter directly without requiring Eureka or a running backend.
 */

// UC22: API Gateway and Service Discovery
class GatewaySecurityFilterTest {

    private static final String SECRET = "fundoo-notes-development-secret-key-at-least-32-bytes-long";

    // Verifies registration and login paths remain public.
    @Test
    void publicRoutesDoNotRequireJwt() {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);

        MockServerWebExchange register = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/users/register").build());
        assertEquals(HttpStatus.OK.value(),
                executePublicFilter(filter, register));

        MockServerWebExchange login = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/users/login").build());
        assertEquals(HttpStatus.OK.value(),
                executePublicFilter(filter, login));
    }

    // Verifies a missing bearer header returns HTTP 401.
    @Test
    void missingJwtReturnsUnauthorized() {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/notes").build());

        filter.filter(exchange, nextExchange -> {
            nextExchange.getResponse().setStatusCode(HttpStatus.OK);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    // Verifies a correctly signed unexpired JWT is accepted.
    @Test
    void validJwtAllowsRequest() {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);
        String token = createToken(false);

        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, nextExchange -> {
            nextExchange.getResponse().setStatusCode(HttpStatus.OK);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertEquals(HttpStatus.OK, exchange.getResponse().getStatusCode());
    }

    // Verifies invalid or expired JWT values return HTTP 401.
    @Test
    void invalidOrExpiredJwtReturnsUnauthorized() {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);

        MockServerWebExchange invalid = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                        .build());
        filter.filter(invalid, nextExchange -> reactor.core.publisher.Mono.empty()).block();
        assertEquals(HttpStatus.UNAUTHORIZED, invalid.getResponse().getStatusCode());

        MockServerWebExchange expired = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + createToken(true))
                        .build());
        filter.filter(expired, nextExchange -> reactor.core.publisher.Mono.empty()).block();
        assertEquals(HttpStatus.UNAUTHORIZED, expired.getResponse().getStatusCode());
    }

    // Creates valid or expired test JWT strings.
    private String createToken(boolean expired) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject("1")
                .issuedAt(new Date(now - 1000))
                .expiration(new Date(expired ? now - 1000 : now + 60000))
                .signWith(key)
                .compact();
    }

    // Executes a public request and provides a default 200 response if forwarded.
    private int executePublicFilter(JwtAuthenticationFilter filter,
                                    MockServerWebExchange exchange) {
        filter.filter(exchange, nextExchange -> {
            nextExchange.getResponse().setStatusCode(HttpStatus.OK);
            return reactor.core.publisher.Mono.empty();
        }).block();
        return exchange.getResponse().getStatusCode() == null
                ? 0
                : exchange.getResponse().getStatusCode().value();
    }
}
