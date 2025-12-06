package com.netflix.auth.config;

import net.jqwik.api.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for Security Configuration.
 * 
 * Feature: cors-security-logging-audit, Property 3: OPTIONS Requests Bypass Authentication
 * Validates: Requirements 3.2
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestRedisConfiguration.class)
public class SecurityConfigPropertyTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String[] TEST_ENDPOINTS = {
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/admin/auth/login",
            "/api/v1/producer/auth/login",
            "/api/v1/users/profile",
            "/api/v1/protected/resource",
            "/actuator/health"
    };

    private static final String[] ALLOWED_ORIGINS = {
            "http://localhost:4200",
            "http://localhost:4300",
            "http://localhost:4400"
    };

    /**
     * Property 3: OPTIONS Requests Bypass Authentication
     * 
     * For any OPTIONS request to any endpoint, the request SHALL receive
     * a successful response (2xx) without requiring authentication headers.
     * 
     * Validates: Requirements 3.2
     */
    @Property(tries = 100)
    void optionsRequestsShouldBypassAuthentication(
            @ForAll("testEndpoints") String endpoint,
            @ForAll("allowedOrigins") String origin) throws Exception {
        
        // Given an OPTIONS preflight request without authentication
        // When the request is made
        // Then it should return a successful response (2xx)
        mockMvc.perform(options(endpoint)
                        .header(HttpHeaders.ORIGIN, origin)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization,Content-Type"))
                .andExpect(status().is2xxSuccessful());
    }

    /**
     * Test that OPTIONS requests work without any headers at all.
     */
    @Test
    void optionsRequestsWithoutHeadersShouldSucceed() throws Exception {
        for (String endpoint : TEST_ENDPOINTS) {
            mockMvc.perform(options(endpoint))
                    .andExpect(status().is2xxSuccessful());
        }
    }

    @Provide
    Arbitrary<String> testEndpoints() {
        return Arbitraries.of(TEST_ENDPOINTS);
    }

    @Provide
    Arbitrary<String> allowedOrigins() {
        return Arbitraries.of(ALLOWED_ORIGINS);
    }
}
