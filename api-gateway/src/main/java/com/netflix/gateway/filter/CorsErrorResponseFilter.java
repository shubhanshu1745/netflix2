package com.netflix.gateway.filter;

import com.netflix.gateway.config.CorsConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * DEPRECATED: This filter is no longer needed.
 * CORS is now handled by Spring's built-in CorsWebFilter in CorsConfig.
 * 
 * The CorsWebFilter properly handles:
 * - OPTIONS preflight requests
 * - CORS headers on all responses (including errors)
 * - Runs at HIGHEST_PRECEDENCE before authentication
 * 
 * This filter is disabled by commenting out @Component annotation.
 * Keeping the code for reference but it should not be active.
 * 
 * Requirements: 3.5, 8.5
 */
// @Component  // DISABLED - Using Spring's CorsWebFilter instead
@Slf4j
public class CorsErrorResponseFilter implements GlobalFilter, Ordered {

    private final CorsConfig corsConfig;

    public CorsErrorResponseFilter(CorsConfig corsConfig) {
        this.corsConfig = corsConfig;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        String origin = request.getHeaders().getFirst(HttpHeaders.ORIGIN);

        log.debug("CorsErrorResponseFilter - Origin: {}, Method: {}, Path: {}", 
                  origin, request.getMethod(), request.getPath());

        List<String> allowedOrigins = corsConfig.getAllowedOrigins();
        boolean isAllowedOrigin = origin != null && allowedOrigins != null && allowedOrigins.contains(origin);

        log.debug("CorsErrorResponseFilter - isAllowedOrigin: {}, allowedOrigins: {}", 
                  isAllowedOrigin, allowedOrigins);

        // Handle preflight OPTIONS request immediately
        if (isAllowedOrigin && request.getMethod() == HttpMethod.OPTIONS) {
            log.debug("CorsErrorResponseFilter - Handling OPTIONS preflight request");
            HttpHeaders headers = response.getHeaders();
            headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin);
            headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");
            headers.set(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization,X-Trace-Id");
            headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET,POST,PUT,DELETE,PATCH,OPTIONS");
            headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Authorization,Content-Type,X-Requested-With,X-Idempotency-Key");
            headers.set(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600");
            response.setStatusCode(HttpStatus.OK);
            return Mono.empty();
        }

        // For non-OPTIONS requests, add CORS headers using beforeCommit to ensure they're added
        // right before the response is sent, after all other processing
        if (isAllowedOrigin) {
            final String allowedOrigin = origin;
            log.debug("CorsErrorResponseFilter - Registering beforeCommit callback for origin: {}", allowedOrigin);
            response.beforeCommit(() -> {
                HttpHeaders headers = response.getHeaders();
                log.debug("CorsErrorResponseFilter - beforeCommit callback executing. Current headers: {}", 
                          headers.keySet());
                // Only add if not already present (avoid duplicates)
                if (!headers.containsKey(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN)) {
                    log.debug("CorsErrorResponseFilter - Adding CORS headers for origin: {}", allowedOrigin);
                    headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowedOrigin);
                    headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");
                    headers.set(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization,X-Trace-Id");
                } else {
                    log.debug("CorsErrorResponseFilter - CORS headers already present, skipping");
                }
                return Mono.empty();
            });
        } else {
            log.warn("CorsErrorResponseFilter - Origin not allowed or missing: {}", origin);
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // Run FIRST before any other filter (including TraceIdFilter)
        return Ordered.HIGHEST_PRECEDENCE - 1;
    }
}
