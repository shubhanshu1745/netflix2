package com.netflix.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

/**
 * Fallback controller for circuit breaker responses.
 * Returns graceful degradation responses when services are unavailable.
 * Uses @RequestMapping to handle all HTTP methods (GET, POST, PUT, DELETE, etc.)
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping(value = "/auth", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> authFallback() {
        return createFallbackResponse("auth-service", "Authentication service is temporarily unavailable");
    }

    @RequestMapping(value = "/user", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> userFallback() {
        return createFallbackResponse("user-service", "User service is temporarily unavailable");
    }

    @RequestMapping(value = "/video", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> videoFallback() {
        return createFallbackResponse("video-catalog-service", "Video catalog is temporarily unavailable");
    }

    @RequestMapping(value = "/stream", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> streamFallback() {
        return createFallbackResponse("streaming-service", "Streaming service is temporarily unavailable");
    }

    @RequestMapping(value = "/recommendation", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> recommendationFallback() {
        return createFallbackResponse("recommendation-service", "Recommendations temporarily unavailable");
    }

    @RequestMapping(value = "/search", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> searchFallback() {
        return createFallbackResponse("search-service", "Search service is temporarily unavailable");
    }

    @RequestMapping(value = "/subscription", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> subscriptionFallback() {
        return createFallbackResponse("subscription-service", "Subscription service is temporarily unavailable");
    }

    @RequestMapping(value = "/analytics", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> analyticsFallback() {
        return createFallbackResponse("analytics-service", "Analytics service is temporarily unavailable");
    }

    @RequestMapping(value = "/notification", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> notificationFallback() {
        return createFallbackResponse("notification-service", "Notification service is temporarily unavailable");
    }

    @RequestMapping(value = "/global", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public Mono<ResponseEntity<Map<String, Object>>> globalFallback() {
        return createFallbackResponse("gateway", "Service is temporarily unavailable. Please try again later.");
    }

    private Mono<ResponseEntity<Map<String, Object>>> createFallbackResponse(String service, String message) {
        Map<String, Object> response = Map.of(
                "success", false,
                "message", message,
                "errorCode", "SERVICE_UNAVAILABLE",
                "service", service,
                "timestamp", Instant.now().toString()
        );
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response));
    }
}
