package com.netflix.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global filter for request/response logging.
 * Logs request details at DEBUG level and response timing.
 * CORS headers are logged at TRACE level.
 * 
 * Requirements: 10.1, 10.2, 10.3, 10.5
 */
@Component
@Slf4j
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    private static final String START_TIME_ATTR = "requestStartTime";

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Store start time for timing calculation
        exchange.getAttributes().put(START_TIME_ATTR, System.currentTimeMillis());
        
        // Requirement 10.1: Log request method, path, and headers at DEBUG level
        logRequest(request);
        
        return chain.filter(exchange)
                .then(Mono.fromRunnable(() -> logResponse(exchange)));
    }

    private void logRequest(ServerHttpRequest request) {
        String method = request.getMethod() != null ? request.getMethod().name() : "UNKNOWN";
        String path = request.getPath().value();
        String traceId = request.getHeaders().getFirst("X-Trace-Id");
        
        log.debug("Incoming request: method={}, path={}, traceId={}", method, path, traceId);
        
        // Log headers at DEBUG level (excluding sensitive data in production)
        if (log.isDebugEnabled() && !isProduction()) {
            HttpHeaders headers = request.getHeaders();
            headers.forEach((name, values) -> {
                // Don't log Authorization header content for security
                if ("Authorization".equalsIgnoreCase(name)) {
                    log.debug("  Header: {}=[REDACTED]", name);
                } else {
                    log.debug("  Header: {}={}", name, values);
                }
            });
        }
    }

    private void logResponse(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        ServerHttpRequest request = exchange.getRequest();
        
        Long startTime = exchange.getAttribute(START_TIME_ATTR);
        long duration = startTime != null ? System.currentTimeMillis() - startTime : -1;
        
        String method = request.getMethod() != null ? request.getMethod().name() : "UNKNOWN";
        String path = request.getPath().value();
        int status = response.getStatusCode() != null ? response.getStatusCode().value() : 0;
        String traceId = request.getHeaders().getFirst("X-Trace-Id");
        
        // Requirement 10.2: Log response status and timing at DEBUG level
        log.debug("Outgoing response: method={}, path={}, status={}, duration={}ms, traceId={}", 
                method, path, status, duration, traceId);
        
        // Requirement 10.3: Log CORS headers at TRACE level
        if (log.isTraceEnabled()) {
            logCorsHeaders(response);
        }
    }

    private void logCorsHeaders(ServerHttpResponse response) {
        HttpHeaders headers = response.getHeaders();
        
        String allowOrigin = headers.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
        if (allowOrigin != null) {
            log.trace("CORS header: Access-Control-Allow-Origin={}", allowOrigin);
        }
        
        String allowMethods = headers.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS);
        if (allowMethods != null) {
            log.trace("CORS header: Access-Control-Allow-Methods={}", allowMethods);
        }
        
        String allowHeaders = headers.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS);
        if (allowHeaders != null) {
            log.trace("CORS header: Access-Control-Allow-Headers={}", allowHeaders);
        }
        
        String allowCredentials = headers.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
        if (allowCredentials != null) {
            log.trace("CORS header: Access-Control-Allow-Credentials={}", allowCredentials);
        }
    }

    /**
     * Requirement 10.5: Disable request body logging in production
     */
    private boolean isProduction() {
        return "prod".equalsIgnoreCase(activeProfile) || "production".equalsIgnoreCase(activeProfile);
    }

    @Override
    public int getOrder() {
        // Run early to capture timing, but after TraceIdFilter
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
