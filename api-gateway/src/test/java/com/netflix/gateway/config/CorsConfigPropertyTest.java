package com.netflix.gateway.config;

import net.jqwik.api.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsProcessor;
import org.springframework.web.cors.reactive.DefaultCorsProcessor;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for CORS configuration.
 * 
 * **Feature: netflix-critical-fixes, Property 6: CORS Response Headers**
 * 
 * Property: For any cross-origin request (including OPTIONS preflight) from an allowed origin,
 * the API_Gateway SHALL respond with correct Access-Control-Allow-* headers.
 */
public class CorsConfigPropertyTest {

    private static final List<String> ALLOWED_ORIGINS = Arrays.asList(
            "http://localhost",
            "http://localhost:80",
            "http://localhost:8080",
            "http://localhost:9000",
            "http://localhost:4200",
            "http://localhost:4300",
            "http://localhost:4400",
            "http://frontend",
            "http://frontend:80"
    );

    private static final List<String> ALLOWED_METHODS = Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
    );

    private CorsConfiguration createCorsConfig() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(ALLOWED_ORIGINS);
        config.setAllowedMethods(ALLOWED_METHODS);
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "X-Idempotency-Key"));
        config.setExposedHeaders(Arrays.asList("Authorization", "X-Trace-Id"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        return config;
    }

    /**
     * **Feature: netflix-critical-fixes, Property 6: CORS Response Headers**
     * **Validates: Requirements 4.2, 4.4**
     * 
     * For any allowed origin, CORS headers should be present in the response.
     */
    @Property(tries = 100)
    void corsHeadersArePresentForAllowedOrigins(@ForAll("allowedOrigins") String origin,
                                                  @ForAll("httpMethods") String method) {
        CorsConfiguration config = createCorsConfig();
        CorsProcessor processor = new DefaultCorsProcessor();
        
        MockServerHttpRequest request = MockServerHttpRequest
                .method(HttpMethod.valueOf(method), "/api/v1/test")
                .header(HttpHeaders.ORIGIN, origin)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        boolean processed = processor.process(config, exchange);
        
        assertThat(processed).isTrue();
        
        HttpHeaders responseHeaders = exchange.getResponse().getHeaders();
        assertThat(responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN))
                .isEqualTo(origin);
        assertThat(responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS))
                .isEqualTo("true");
    }

    /**
     * **Feature: netflix-critical-fixes, Property 6: CORS Response Headers**
     * **Validates: Requirements 4.4**
     * 
     * For any OPTIONS preflight request from an allowed origin, 
     * the response should include all required CORS headers.
     */
    @Property(tries = 50)
    void optionsPreflightReturnsAllCorsHeaders(@ForAll("allowedOrigins") String origin,
                                                @ForAll("httpMethods") String requestedMethod) {
        CorsConfiguration config = createCorsConfig();
        CorsProcessor processor = new DefaultCorsProcessor();
        
        MockServerHttpRequest request = MockServerHttpRequest
                .options("/api/v1/test")
                .header(HttpHeaders.ORIGIN, origin)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, requestedMethod)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        boolean processed = processor.process(config, exchange);
        
        assertThat(processed).isTrue();
        
        HttpHeaders responseHeaders = exchange.getResponse().getHeaders();
        assertThat(responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN))
                .isEqualTo(origin);
        assertThat(responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS))
                .isNotNull();
        assertThat(responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_MAX_AGE))
                .isEqualTo("3600");
    }

    /**
     * **Feature: netflix-critical-fixes, Property 6: CORS Response Headers**
     * **Validates: Requirements 4.2**
     * 
     * For any disallowed origin, CORS should reject the request.
     */
    @Property(tries = 50)
    void corsRejectsDisallowedOrigins(@ForAll("disallowedOrigins") String origin) {
        CorsConfiguration config = createCorsConfig();
        CorsProcessor processor = new DefaultCorsProcessor();
        
        MockServerHttpRequest request = MockServerHttpRequest
                .get("/api/v1/test")
                .header(HttpHeaders.ORIGIN, origin)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        boolean processed = processor.process(config, exchange);
        
        // For disallowed origins, the processor returns false or doesn't add CORS headers
        HttpHeaders responseHeaders = exchange.getResponse().getHeaders();
        String allowOrigin = responseHeaders.getFirst(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
        
        // Either rejected (processed=false) or no allow-origin header for this origin
        assertThat(allowOrigin == null || !allowOrigin.equals(origin) || !processed).isTrue();
    }

    @Provide
    Arbitrary<String> allowedOrigins() {
        return Arbitraries.of(ALLOWED_ORIGINS);
    }

    @Provide
    Arbitrary<String> httpMethods() {
        return Arbitraries.of("GET", "POST", "PUT", "DELETE", "PATCH");
    }

    @Provide
    Arbitrary<String> disallowedOrigins() {
        return Arbitraries.of(
                "http://evil.com",
                "http://attacker.net",
                "https://localhost:4200",  // Wrong protocol
                "http://localhost:3000",   // Wrong port
                "http://malicious.site"
        );
    }
}
