package com.netflix.common.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Common observability configuration for all services.
 * Provides Prometheus metrics, health checks, and custom business metrics.
 */
@Configuration
public class ObservabilityConfig {

    @Bean
    public Timer.Builder requestTimerBuilder() {
        return Timer.builder("http.server.requests")
                .description("HTTP request duration");
    }

    @Bean
    public HealthIndicator customHealthIndicator() {
        return () -> Health.up()
                .withDetail("status", "Service is healthy")
                .build();
    }
}
