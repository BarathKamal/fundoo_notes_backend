package com.bridgelabz.fundoo_api_gateway.filter;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * Validates bearer JWTs for protected Gateway routes and allows public authentication routes.
 * It never logs authorization values or JWT contents.
 */

// UC22: API Gateway and Service Discovery
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final SecretKey signingKey;

    // Injects the gateway JWT signing secret from environment configuration.
    public JwtAuthenticationFilter(@Value("${jwt.secret.key}") String secretKey) {
        this.signingKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    // Checks public paths or validates the bearer token before forwarding a request.
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            log.warn("Rejected gateway request because authorization header is missing or malformed: {} {}",
                    exchange.getRequest().getMethod(), path);
            return unauthorized(exchange);
        }

        String token = authorization.substring(7).trim();
        if (token.isEmpty()) {
            return unauthorized(exchange);
        }

        try {
            Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token);
            return chain.filter(exchange);
        } catch (JwtException | IllegalArgumentException exception) {
            log.warn("Rejected gateway request due to invalid or expired JWT: {} {}",
                    exchange.getRequest().getMethod(), path);
            return unauthorized(exchange);
        }
    }

    // Allows registration and login routes without bearer authentication.
    private boolean isPublicPath(String path) {
        return path.equals("/api/users/register")
                || path.equals("/api/users/login");
    }

    // Writes a non-sensitive 401 JSON response for rejected requests.
    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        byte[] body = "{\"message\":\"Unauthorized\",\"statusCode\":401}".getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
    }

    // Runs authentication before route-specific filters.
    @Override
    public int getOrder() {
        return -100;
    }
}
