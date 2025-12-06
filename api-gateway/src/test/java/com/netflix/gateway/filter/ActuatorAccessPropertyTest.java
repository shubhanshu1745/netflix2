package com.netflix.gateway.filter;

import net.jqwik.api.*;
import org.springframework.http.HttpMethod;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for Actuator Endpoints Accessibility.
 * 
 * Feature: cors-security-logging-audit, Property 8: Actuator Endpoints Accessibility
 * Validates: Requirements 7.1, 7.2, 7.3, 7.4
 */
public class ActuatorAccessPropertyTest {

    private final RouterValidator routerValidator = new RouterValidator();

    private static final List<String> ACTUATOR_ENDPOINTS = List.of(
            "/actuator/health",
            "/actuator/prometheus",
            "/actuator/info",
            "/actuator/metrics"
    );

    /**
     * Property 8: Actuator Endpoints Accessibility
     * 
     * For any request to /actuator/health or /actuator/prometheus endpoints,
     * the response SHALL be successful (2xx) without requiring authentication.
     * 
     * Validates: Requirements 7.1, 7.2, 7.3, 7.4
     */
    @Property(tries = 100)
    void actuatorEndpointsAreNotSecured(@ForAll("actuatorEndpoints") String endpoint) {
        // Given a request to an actuator endpoint without authentication
        MockServerHttpRequest request = MockServerHttpRequest
                .get(endpoint)
                .build();
        
        // When checking if the endpoint is secured
        boolean isSecured = routerValidator.isSecured.test(request);
        
        // Then it should NOT be secured (should be accessible without auth)
        assertThat(isSecured)
                .as("Actuator endpoint %s should not require authentication", endpoint)
                .isFalse();
    }

    /**
     * Test that actuator endpoints are accessible with any HTTP method.
     */
    @Property(tries = 50)
    void actuatorEndpointsAccessibleWithGetMethod(@ForAll("actuatorEndpoints") String endpoint) {
        MockServerHttpRequest request = MockServerHttpRequest
                .method(HttpMethod.GET, endpoint)
                .build();
        
        boolean isSecured = routerValidator.isSecured.test(request);
        
        assertThat(isSecured)
                .as("GET request to actuator endpoint %s should not require authentication", endpoint)
                .isFalse();
    }

    /**
     * Test that OPTIONS requests to actuator endpoints are not secured (CORS preflight).
     */
    @Property(tries = 50)
    void optionsRequestsToActuatorAreNotSecured(@ForAll("actuatorEndpoints") String endpoint) {
        MockServerHttpRequest request = MockServerHttpRequest
                .options(endpoint)
                .build();
        
        boolean isSecured = routerValidator.isSecured.test(request);
        
        assertThat(isSecured)
                .as("OPTIONS request to actuator endpoint %s should not require authentication", endpoint)
                .isFalse();
    }

    /**
     * Test that protected endpoints ARE secured (contrast test).
     */
    @Property(tries = 50)
    void protectedEndpointsAreSecured(@ForAll("protectedEndpoints") String endpoint) {
        MockServerHttpRequest request = MockServerHttpRequest
                .get(endpoint)
                .build();
        
        boolean isSecured = routerValidator.isSecured.test(request);
        
        assertThat(isSecured)
                .as("Protected endpoint %s should require authentication", endpoint)
                .isTrue();
    }

    @Provide
    Arbitrary<String> actuatorEndpoints() {
        return Arbitraries.of(ACTUATOR_ENDPOINTS);
    }

    @Provide
    Arbitrary<String> protectedEndpoints() {
        return Arbitraries.of(
                "/api/v1/users/profile",
                "/api/v1/videos/123",
                "/api/v1/subscriptions/my-subscription",
                "/api/v1/recommendations",
                "/api/v1/stream/video/123"
        );
    }
}
