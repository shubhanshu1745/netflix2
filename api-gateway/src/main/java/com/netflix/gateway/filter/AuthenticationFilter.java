package com.netflix.gateway.filter;

import com.netflix.gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * Authentication filter for validating JWT tokens.
 * 
 * Requirements: 10.4 - Log authentication failures at WARN level
 */
@Component
@Slf4j
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Autowired
    private RouterValidator validator;

    @Autowired
    private JwtUtil jwtUtil;

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return ((exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            
            if (validator.isSecured.test(request)) {
                String traceId = request.getHeaders().getFirst("X-Trace-Id");
                String path = request.getPath().value();
                String method = request.getMethod() != null ? request.getMethod().name() : "UNKNOWN";
                
                // Check for Authorization header
                if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                    // Requirement 10.4: Log auth failures at WARN level with failure reason
                    log.warn("Authentication failed: Missing authorization header, path={}, method={}, traceId={}", 
                            path, method, traceId);
                    return onError(exchange.getResponse(), "Missing authorization header", 
                            HttpStatus.UNAUTHORIZED, "AUTH_TOKEN_MISSING", traceId);
                }

                String authHeader = request.getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    // Requirement 10.4: Log auth failures at WARN level with failure reason
                    log.warn("Authentication failed: Invalid authorization header format, path={}, method={}, traceId={}", 
                            path, method, traceId);
                    return onError(exchange.getResponse(), "Invalid authorization header format", 
                            HttpStatus.UNAUTHORIZED, "AUTH_TOKEN_INVALID", traceId);
                }
                
                String token = authHeader.substring(7);
                try {
                    jwtUtil.validateToken(token);
                } catch (Exception e) {
                    // Requirement 10.4: Log auth failures at WARN level with failure reason
                    log.warn("Authentication failed: Token validation failed, reason={}, path={}, method={}, traceId={}", 
                            e.getMessage(), path, method, traceId);
                    return onError(exchange.getResponse(), "Invalid or expired token", 
                            HttpStatus.UNAUTHORIZED, "AUTH_TOKEN_EXPIRED", traceId);
                }
            }
            return chain.filter(exchange);
        });
    }

    private Mono<Void> onError(ServerHttpResponse response, String message, HttpStatus status, 
                                String errorCode, String traceId) {
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        // Include traceId and timestamp in error response for debugging
        String body = String.format(
            "{\"success\":false,\"message\":\"%s\",\"errorCode\":\"%s\",\"traceId\":\"%s\",\"timestamp\":\"%s\"}",
            message,
            errorCode,
            traceId != null ? traceId : "",
            Instant.now().toString()
        );
        
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
    }
}
