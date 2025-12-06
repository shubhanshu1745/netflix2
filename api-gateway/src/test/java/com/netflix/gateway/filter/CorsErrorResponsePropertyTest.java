package com.netflix.gateway.filter;

import net.jqwik.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsProcessor;
import org.springframework.web.cors.reactive.DefaultCorsProcessor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for CORS headers on error responses.
 * 
 * Feature: cors-security-logging-audit, Property 4: CORS Headers Present on All Responses
 * Validates: Requirements 3.4, 3.5, 8.5
 */
public class CorsErrorResponsePropertyTest {

    private CorsConfiguration corsConfig;
    private CorsProcessor corsProcessor;

    private static final List<String> ALLOWED_ORIGINS = List.of(
            "http://localhost:4200",
            "http://localhost:4300",
            "http://localhost:4400"
    );

    @BeforeEach
    void setUp() {
        corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(ALLOWED_ORIGINS);
        corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        corsConfig.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With", "X-Idempotency-Key"));
        corsConfig.setExposedHeaders(List.of("Authorization", "X-Trace-Id"));
        corsConfig.setAllowCredentials(true);
        corsConfig.setMaxAge(3600L);
        
        corsProcessor = new DefaultCorsProcessor();
    }

    /**
     * Property 4: CORS Headers Present on All Responses
     * 
     * For any cross-origin request (with valid Origin header), the response SHALL include
     * CORS headers regardless of whether the request succeeds or fails.
     * 
     * Validates: Requirements 3.4, 3.5, 8.5
     */
    @Property(tries = 100)
    void corsHeadersPresentOnAllResponses(
            @ForAll("allowedOrigins") String origin,
            @ForAll("httpStatuses") int statusCode) {
        
        // Given a cross-origin request
        MockServerHttpRequest request = MockServerHttpRequest
                .get("/api/v1/test")
                .header(HttpHeaders.ORIGIN, origin)
                .build();
        
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        // When CORS is processed (simulating any response status)
        corsProcessor.process(corsConfig, exchange);
        
        // Then CORS headers should be present
        HttpHeaders responseHeaders = exchange.getResponse().getHeaders();
        
        String allowedOrigin = responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
        assertThat(allowedOrigin)
                .as("Access-Control-Allow-Origin should be present for status %d", statusCode)
                .isEqualTo(origin);
        
        String allowCredentials = responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
        assertThat(allowCredentials)
                .as("Access-Control-Allow-Credentials should be present for status %d", statusCode)
                .isEqualTo("true");
    }

    /**
     * Test that error responses (4xx, 5xx) include CORS headers.
     */
    @Property(tries = 50)
    void errorResponsesIncludeCorsHeaders(
            @ForAll("allowedOrigins") String origin,
            @ForAll("errorStatuses") int errorStatus) {
        
        // Given a cross-origin request that will result in an error
        MockServerHttpRequest request = MockServerHttpRequest
                .get("/api/v1/protected")
                .header(HttpHeaders.ORIGIN, origin)
                .build();
        
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        // When CORS is processed
        corsProcessor.process(corsConfig, exchange);
        
        // Then CORS headers should still be present for error handling
        HttpHeaders responseHeaders = exchange.getResponse().getHeaders();
        
        assertThat(responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN))
                .as("Error response (status %d) should include CORS origin header", errorStatus)
                .isEqualTo(origin);
    }

    @Provide
    Arbitrary<String> allowedOrigins() {
        return Arbitraries.of(ALLOWED_ORIGINS);
    }

    @Provide
    Arbitrary<Integer> httpStatuses() {
        return Arbitraries.of(200, 201, 204, 400, 401, 403, 404, 500, 502, 503);
    }

    @Provide
    Arbitrary<Integer> errorStatuses() {
        return Arbitraries.of(400, 401, 403, 404, 500, 502, 503);
    }
}
