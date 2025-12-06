package com.netflix.gateway.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * CORS configuration properties for API Gateway.
 * 
 * IMPORTANT: CORS is handled by Spring Cloud Gateway's globalcors configuration
 * in application.yml. This class only provides access to the allowed origins
 * for other components that may need to reference them.
 * 
 * The CorsWebFilter bean has been REMOVED to avoid conflicts with the gateway's
 * built-in CORS handling. Spring Cloud Gateway's globalcors configuration:
 * - Handles OPTIONS preflight requests automatically
 * - Adds CORS headers to all responses
 * - Is configured in application.yml under spring.cloud.gateway.globalcors
 * 
 * Requirements: 4.1, 4.2, 4.3
 */
@Configuration
@ConfigurationProperties(prefix = "cors")
@Getter
public class CorsConfig {

    /**
     * Default allowed origins - used as fallback if not configured in YAML.
     * The actual CORS handling uses the values from application.yml.
     */
    private List<String> allowedOrigins = Arrays.asList(
            "http://localhost",
            "http://localhost:80",
            "http://localhost:8080",
            "http://localhost:4200",
            "http://localhost:4300",
            "http://localhost:4400",
            "http://frontend",
            "http://frontend:80"
    );

    private List<String> allowedMethods = Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
    );

    private List<String> allowedHeaders = Arrays.asList(
            "Authorization", "Content-Type", "X-Requested-With", "X-Idempotency-Key"
    );

    private List<String> exposedHeaders = Arrays.asList(
            "Authorization", "X-Trace-Id"
    );

    private boolean allowCredentials = true;
    private long maxAge = 3600L;

    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    public void setAllowedMethods(List<String> allowedMethods) {
        this.allowedMethods = allowedMethods;
    }

    public void setAllowedHeaders(List<String> allowedHeaders) {
        this.allowedHeaders = allowedHeaders;
    }

    public void setExposedHeaders(List<String> exposedHeaders) {
        this.exposedHeaders = exposedHeaders;
    }

    public void setAllowCredentials(boolean allowCredentials) {
        this.allowCredentials = allowCredentials;
    }

    public void setMaxAge(long maxAge) {
        this.maxAge = maxAge;
    }
}
