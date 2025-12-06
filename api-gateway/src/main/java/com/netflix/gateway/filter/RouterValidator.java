package com.netflix.gateway.filter;

import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouterValidator {

    public static final List<String> openApiEndpoints = List.of(
            // Auth endpoints
            "/api/v1/auth/register",
            "/api/v1/auth/login",
            "/api/v1/auth/refresh",
            "/api/v1/auth/validate",
            // Admin auth endpoints (admin login is open, other admin endpoints are secured by AdminAuthFilter)
            "/api/v1/admin/auth/login",
            // Producer auth endpoints (login/register are open, other producer endpoints are secured by ProducerAuthFilter)
            "/api/v1/producer/auth/login",
            "/api/v1/producer/auth/register",
            // Public video endpoints (browse, trending, etc.)
            "/api/v1/videos/browse",
            "/api/v1/videos/trending",
            "/api/v1/videos/top-10",
            "/api/v1/videos/new-releases",
            "/api/v1/videos/genres",
            "/api/v1/videos/search",
            // Public subscription plans
            "/api/v1/subscriptions/plans",
            // Health & monitoring
            "/actuator",
            "/eureka"
    );

    public Predicate<ServerHttpRequest> isSecured =
            request -> {
                // Allow all OPTIONS requests (CORS preflight)
                if (request.getMethod() == HttpMethod.OPTIONS) {
                    return false;
                }
                
                // Check if the path matches any open endpoint
                return openApiEndpoints
                        .stream()
                        .noneMatch(uri -> request.getURI().getPath().contains(uri));
            };
}
