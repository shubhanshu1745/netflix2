package com.netflix.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway route configuration for all backend services.
 * Routes are defined both here and in application.yml for flexibility.
 * The YAML configuration takes precedence for route definitions.
 * 
 * This class provides programmatic route configuration capabilities
 * and can be extended for dynamic route management.
 */
@Configuration
public class GatewayConfig {

    /**
     * Service route constants for documentation and reference.
     * Actual routes are configured in application.yml with load balancing (lb://).
     */
    public static final String AUTH_SERVICE = "auth-service";
    public static final String USER_SERVICE = "user-service";
    public static final String VIDEO_CATALOG_SERVICE = "video-catalog-service";
    public static final String VIDEO_PROCESSING_SERVICE = "video-processing-service";
    public static final String STREAMING_SERVICE = "streaming-service";
    public static final String RECOMMENDATION_SERVICE = "recommendation-service";
    public static final String SEARCH_SERVICE = "search-service";
    public static final String SUBSCRIPTION_SERVICE = "subscription-service";
    public static final String ANALYTICS_SERVICE = "analytics-service";
    public static final String NOTIFICATION_SERVICE = "notification-service";

    /**
     * Path prefixes for each service.
     */
    public static final String AUTH_PATH = "/api/v1/auth/**";
    public static final String USER_PATH = "/api/v1/users/**";
    public static final String VIDEO_CATALOG_PATH = "/api/v1/videos/**";
    public static final String VIDEO_PROCESSING_PATH = "/api/v1/processing/**";
    public static final String STREAMING_PATH = "/api/v1/stream/**";
    public static final String RECOMMENDATION_PATH = "/api/v1/recommendations/**";
    public static final String SEARCH_PATH = "/api/v1/search/**";
    public static final String SUBSCRIPTION_PATH = "/api/v1/subscriptions/**";
    public static final String ANALYTICS_PATH = "/api/v1/analytics/**";
    public static final String NOTIFICATION_PATH = "/api/v1/notifications/**";
}
