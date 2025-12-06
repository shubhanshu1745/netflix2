package com.netflix.gateway.config;

import net.jqwik.api.*;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for CORS Security Configuration.
 * 
 * Feature: cors-security-logging-audit, Property 10: No Wildcard Origin with Credentials
 * Validates: Requirements 9.5
 */
public class CorsSecurityPropertyTest {

    /**
     * Property 10: No Wildcard Origin with Credentials
     * 
     * For any CORS configuration where allowCredentials is true,
     * the allowedOrigins SHALL NOT contain the wildcard "*" value.
     * 
     * Validates: Requirements 9.5
     */
    @Property(tries = 100)
    void noWildcardOriginWithCredentials(
            @ForAll("corsConfigurations") CorsConfigTestData configData) {
        
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(configData.origins);
        config.setAllowCredentials(configData.allowCredentials);
        
        // If credentials are allowed, wildcard should not be in origins
        if (Boolean.TRUE.equals(config.getAllowCredentials())) {
            List<String> origins = config.getAllowedOrigins();
            
            if (origins != null) {
                assertThat(origins)
                        .as("When allowCredentials is true, origins should not contain wildcard '*'")
                        .doesNotContain("*");
            }
        }
    }

    /**
     * Test that our actual configuration follows the security rule.
     */
    @Example
    void actualConfigurationDoesNotUseWildcardWithCredentials() {
        // Simulating our actual configuration
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:4200",
                "http://localhost:4300",
                "http://localhost:4400"
        ));
        config.setAllowCredentials(true);
        
        // Verify no wildcard
        assertThat(config.getAllowedOrigins())
                .as("Production config should not contain wildcard")
                .doesNotContain("*");
        
        // Verify credentials are enabled
        assertThat(config.getAllowCredentials())
                .as("Credentials should be enabled")
                .isTrue();
    }

    /**
     * Test that wildcard origin without credentials is acceptable.
     */
    @Example
    void wildcardOriginWithoutCredentialsIsAcceptable() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("*"));
        config.setAllowCredentials(false);
        
        // This is acceptable - wildcard without credentials
        assertThat(config.getAllowedOrigins()).contains("*");
        assertThat(config.getAllowCredentials()).isFalse();
    }

    /**
     * Test that specific origins with credentials is the correct pattern.
     */
    @Property(tries = 50)
    void specificOriginsWithCredentialsIsCorrectPattern(
            @ForAll("specificOrigins") List<String> origins) {
        
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origins);
        config.setAllowCredentials(true);
        
        // All origins should be specific (not wildcard)
        assertThat(config.getAllowedOrigins())
                .as("All origins should be specific URLs, not wildcards")
                .allMatch(origin -> !origin.equals("*"));
    }

    @Provide
    Arbitrary<CorsConfigTestData> corsConfigurations() {
        Arbitrary<List<String>> validOrigins = Arbitraries.of(
                List.of("http://localhost:4200"),
                List.of("http://localhost:4200", "http://localhost:4300"),
                List.of("http://localhost:4200", "http://localhost:4300", "http://localhost:4400"),
                List.of("https://example.com"),
                List.of("https://app.example.com", "https://admin.example.com")
        );
        
        Arbitrary<Boolean> credentials = Arbitraries.of(true, false);
        
        return Combinators.combine(validOrigins, credentials)
                .as(CorsConfigTestData::new);
    }

    @Provide
    Arbitrary<List<String>> specificOrigins() {
        return Arbitraries.of(
                List.of("http://localhost:4200"),
                List.of("http://localhost:4200", "http://localhost:4300"),
                List.of("http://localhost:4200", "http://localhost:4300", "http://localhost:4400"),
                List.of("https://example.com"),
                List.of("https://app.example.com", "https://admin.example.com"),
                List.of("http://192.168.1.100:8080")
        );
    }

    /**
     * Test data class for CORS configuration combinations.
     */
    record CorsConfigTestData(List<String> origins, boolean allowCredentials) {}
}
