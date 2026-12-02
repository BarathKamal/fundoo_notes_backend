package com.bridgelabz.fundoo_api_gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Logs gateway request method, path, and resulting response status.
 * It deliberately excludes headers and authorization values.
 */

// UC22: API Gateway and Service Discovery
@Component
public class GatewayRequestLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(GatewayRequestLoggingFilter.class);

    // Logs request and response metadata without sensitive header contents.
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getPath();

        log.info("Gateway request: {} {}", method, path);
        return chain.filter(exchange).doFinally(signalType -> {
            int status = exchange.getResponse().getStatusCode() == null
                    ? 0
                    : exchange.getResponse().getStatusCode().value();
            log.info("Gateway response: {} {} -> {}", method, path, status);
        });
    }

    // Runs after authentication and route selection metadata are established.
    @Override
    public int getOrder() {
        return -50;
    }
}
