package com.netflix.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

/**
 * Redis-based sliding window rate limiter.
 * Supports per-user and per-IP rate limiting.
 * Returns 429 with Retry-After header when exceeded.
 */
@Component
@Slf4j
public class RateLimitFilter implements GlobalFilter, Ordered {

    private final ReactiveStringRedisTemplate redisTemplate;

    @Value("${rate-limit.requests-per-second:10}")
    private int requestsPerSecond;

    @Value("${rate-limit.window-seconds:1}")
    private int windowSeconds;

    public RateLimitFilter(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Skip rate limiting for OPTIONS (CORS preflight) requests
        if (exchange.getRequest().getMethod() == org.springframework.http.HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }
        
        // Skip rate limiting for auth endpoints (public)
        String path = exchange.getRequest().getPath().value();
        if (path.startsWith("/api/v1/auth/")) {
            return chain.filter(exchange);
        }
        
        String clientId = resolveClientId(exchange);
        String key = "ratelimit:" + clientId + ":" + getCurrentWindow();

        return redisTemplate.opsForValue().increment(key)
                .flatMap(count -> {
                    if (count == 1) {
                        redisTemplate.expire(key, Duration.ofSeconds(windowSeconds * 2L)).subscribe();
                    }
                    if (count > requestsPerSecond * windowSeconds) {
                        return handleRateLimitExceeded(exchange);
                    }
                    return chain.filter(exchange);
                })
                .onErrorResume(e -> {
                    // If Redis is unavailable, allow the request through
                    log.warn("Rate limiting unavailable (Redis error): {}", e.getMessage());
                    return chain.filter(exchange);
                });
    }

    private String resolveClientId(ServerWebExchange exchange) {
        // Try to get user ID from header (set by auth filter)
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
        if (userId != null && !userId.isEmpty()) {
            return "user:" + userId;
        }
        // Fall back to IP address
        String ip = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                : "unknown";
        return "ip:" + ip;
    }

    private long getCurrentWindow() {
        return Instant.now().getEpochSecond() / windowSeconds;
    }

    private Mono<Void> handleRateLimitExceeded(ServerWebExchange exchange) {
        log.warn("Rate limit exceeded for client: {}", resolveClientId(exchange));
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().add("Retry-After", String.valueOf(windowSeconds));
        exchange.getResponse().getHeaders().add("X-RateLimit-Limit", 
                String.valueOf(requestsPerSecond * windowSeconds));
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
