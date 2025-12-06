package com.netflix.gateway.filter;

import com.netflix.gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Gateway filter for producer authentication.
 * Validates producer JWT tokens for producer portal endpoints.
 * Requirements: 10.1
 */
@Component
@Slf4j
public class ProducerAuthFilter extends AbstractGatewayFilterFactory<ProducerAuthFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    // Producer endpoints that don't require authentication
    private static final Set<String> OPEN_PRODUCER_ENDPOINTS = Set.of(
            "/api/v1/producer/auth/login",
            "/api/v1/producer/auth/register"
    );

    public ProducerAuthFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return ((exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            
            // Allow OPTIONS requests (CORS preflight)
            if (request.getMethod() == HttpMethod.OPTIONS) {
                return chain.filter(exchange);
            }
            
            // Check if this is a producer endpoint
            if (!path.startsWith("/api/v1/producer")) {
                return chain.filter(exchange);
            }
            
            // Check if this is an open producer endpoint (login/register)
            if (isOpenProducerEndpoint(path)) {
                return chain.filter(exchange);
            }
            
            // Validate Authorization header
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                log.warn("Missing authorization header for producer path: {}", path);
                return onError(exchange.getResponse(), "Missing authorization header", HttpStatus.UNAUTHORIZED);
            }
            
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Invalid authorization header format for producer path: {}", path);
                return onError(exchange.getResponse(), "Invalid authorization header format", HttpStatus.UNAUTHORIZED);
            }
            
            String token = authHeader.substring(7);
            
            try {
                // Validate the token
                jwtUtil.validateToken(token);
                
                // Check if it's a producer token
                if (!jwtUtil.isProducerToken(token)) {
                    log.warn("Non-producer token used for producer endpoint: {}", path);
                    return onError(exchange.getResponse(), "Producer access required", HttpStatus.FORBIDDEN);
                }
                
                // Check if producer is verified (for non-auth endpoints)
                if (!jwtUtil.isProducerVerified(token)) {
                    log.warn("Unverified producer attempting to access: {}", path);
                    return onError(exchange.getResponse(), "Producer account not verified", HttpStatus.FORBIDDEN);
                }
                
                // Add producer info to headers for downstream services
                ServerHttpRequest modifiedRequest = request.mutate()
                        .header("X-Producer-Id", jwtUtil.extractSubject(token))
                        .header("X-Producer-Status", jwtUtil.extractProducerStatus(token))
                        .build();
                
                return chain.filter(exchange.mutate().request(modifiedRequest).build());
                
            } catch (Exception e) {
                log.warn("Producer token validation failed: {}", e.getMessage());
                return onError(exchange.getResponse(), "Invalid or expired token", HttpStatus.UNAUTHORIZED);
            }
        });
    }

    private boolean isOpenProducerEndpoint(String path) {
        return OPEN_PRODUCER_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> onError(ServerHttpResponse response, String message, HttpStatus status) {
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        String body = String.format(
            "{\"success\":false,\"message\":\"%s\",\"code\":\"%s\"}",
            message,
            status.name()
        );
        
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Configuration properties can be added here if needed
    }
}
