package com.netflix.gateway.filter;

import com.netflix.gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Gateway filter for admin authentication and authorization.
 * Validates admin JWT tokens and checks role-based permissions for each endpoint.
 */
@Component
@Slf4j
public class AdminAuthFilter extends AbstractGatewayFilterFactory<AdminAuthFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    // Admin endpoints that don't require authentication (login, etc.)
    private static final Set<String> OPEN_ADMIN_ENDPOINTS = Set.of(
            "/api/v1/admin/auth/login"
    );

    // Permission requirements for admin endpoints
    private static final Map<String, List<String>> ENDPOINT_PERMISSIONS = Map.ofEntries(
            // Video management
            Map.entry("/api/v1/admin/videos", List.of("VIDEO_READ")),
            Map.entry("/api/v1/admin/videos/create", List.of("VIDEO_CREATE")),
            Map.entry("/api/v1/admin/videos/update", List.of("VIDEO_UPDATE")),
            Map.entry("/api/v1/admin/videos/delete", List.of("VIDEO_DELETE")),
            
            // Category management
            Map.entry("/api/v1/admin/categories", List.of("CATEGORY_READ")),
            Map.entry("/api/v1/admin/categories/create", List.of("CATEGORY_CREATE")),
            Map.entry("/api/v1/admin/categories/update", List.of("CATEGORY_UPDATE")),
            Map.entry("/api/v1/admin/categories/delete", List.of("CATEGORY_DELETE")),

            // User management
            Map.entry("/api/v1/admin/users", List.of("USER_READ")),
            Map.entry("/api/v1/admin/users/suspend", List.of("USER_SUSPEND")),
            Map.entry("/api/v1/admin/users/activate", List.of("USER_UPDATE")),
            Map.entry("/api/v1/admin/users/delete", List.of("USER_DELETE")),
            
            // Subscription management
            Map.entry("/api/v1/admin/subscription-plans", List.of("SUBSCRIPTION_READ")),
            Map.entry("/api/v1/admin/subscription-plans/create", List.of("SUBSCRIPTION_CREATE")),
            Map.entry("/api/v1/admin/subscription-plans/update", List.of("SUBSCRIPTION_UPDATE")),
            Map.entry("/api/v1/admin/subscription-plans/disable", List.of("SUBSCRIPTION_UPDATE")),
            
            // Analytics
            Map.entry("/api/v1/admin/analytics", List.of("ANALYTICS_READ")),
            Map.entry("/api/v1/admin/dashboard", List.of("ANALYTICS_READ")),
            
            // Audit logs
            Map.entry("/api/v1/admin/audit-logs", List.of("AUDIT_READ")),
            Map.entry("/api/v1/admin/audit-logs/export", List.of("AUDIT_EXPORT")),
            
            // Producer management
            Map.entry("/api/v1/admin/producers", List.of("PRODUCER_READ")),
            Map.entry("/api/v1/admin/producers/create", List.of("PRODUCER_CREATE")),
            Map.entry("/api/v1/admin/producers/verify", List.of("PRODUCER_VERIFY")),
            Map.entry("/api/v1/admin/producers/suspend", List.of("PRODUCER_SUSPEND")),
            
            // Content review
            Map.entry("/api/v1/admin/review-queue", List.of("CONTENT_REVIEW_READ")),
            Map.entry("/api/v1/admin/review/approve", List.of("CONTENT_REVIEW_APPROVE")),
            Map.entry("/api/v1/admin/review/reject", List.of("CONTENT_REVIEW_REJECT")),
            
            // Bulk operations
            Map.entry("/api/v1/admin/bulk", List.of("BULK_OPERATIONS"))
    );

    public AdminAuthFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return ((exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            
            // Allow OPTIONS requests (CORS preflight)
            if (request.getMethod() == HttpMethod.OPTIONS) {
                return chain.filter(exchange);
            }
            
            // Check if this is an admin endpoint
            if (!path.startsWith("/api/v1/admin")) {
                return chain.filter(exchange);
            }
            
            // Check if this is an open admin endpoint (login)
            if (isOpenAdminEndpoint(path)) {
                return chain.filter(exchange);
            }
            
            // Validate Authorization header
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                log.warn("Missing authorization header for admin path: {}", path);
                return onError(exchange.getResponse(), "Missing authorization header", HttpStatus.UNAUTHORIZED);
            }
            
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Invalid authorization header format for admin path: {}", path);
                return onError(exchange.getResponse(), "Invalid authorization header format", HttpStatus.UNAUTHORIZED);
            }
            
            String token = authHeader.substring(7);
            
            try {
                // Validate the token
                jwtUtil.validateToken(token);
                
                // Check if it's an admin token
                if (!jwtUtil.isAdminToken(token)) {
                    log.warn("Non-admin token used for admin endpoint: {}", path);
                    return onError(exchange.getResponse(), "Admin access required", HttpStatus.FORBIDDEN);
                }
                
                // Check role-based permissions
                List<String> userPermissions = jwtUtil.extractAdminPermissions(token);
                String adminRole = jwtUtil.extractAdminRole(token);
                
                if (!hasRequiredPermission(path, request.getMethod(), userPermissions, adminRole)) {
                    log.warn("Insufficient permissions for admin path: {} by role: {}", path, adminRole);
                    return onError(exchange.getResponse(), "Insufficient permissions", HttpStatus.FORBIDDEN);
                }
                
                // Add admin info to headers for downstream services
                ServerHttpRequest modifiedRequest = request.mutate()
                        .header("X-Admin-Id", jwtUtil.extractSubject(token))
                        .header("X-Admin-Role", adminRole)
                        .build();
                
                return chain.filter(exchange.mutate().request(modifiedRequest).build());
                
            } catch (Exception e) {
                log.warn("Admin token validation failed: {}", e.getMessage());
                return onError(exchange.getResponse(), "Invalid or expired token", HttpStatus.UNAUTHORIZED);
            }
        });
    }


    /**
     * Check if the path is an open admin endpoint that doesn't require authentication.
     */
    private boolean isOpenAdminEndpoint(String path) {
        return OPEN_ADMIN_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    /**
     * Check if the user has the required permission for the endpoint.
     * SUPER_ADMIN role has access to all endpoints.
     */
    private boolean hasRequiredPermission(String path, HttpMethod method, List<String> userPermissions, String role) {
        // SUPER_ADMIN has full access
        if ("SUPER_ADMIN".equals(role)) {
            return true;
        }
        
        // Find required permissions for this endpoint
        List<String> requiredPermissions = findRequiredPermissions(path, method);
        
        // If no specific permissions required, allow access (default to read for GET)
        if (requiredPermissions.isEmpty()) {
            return true;
        }
        
        // Check if user has any of the required permissions
        return requiredPermissions.stream().anyMatch(userPermissions::contains);
    }

    /**
     * Find the required permissions for a given path and HTTP method.
     */
    private List<String> findRequiredPermissions(String path, HttpMethod method) {
        // First, try exact match
        for (Map.Entry<String, List<String>> entry : ENDPOINT_PERMISSIONS.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        // Infer permissions based on HTTP method and path pattern
        if (path.contains("/videos")) {
            return inferVideoPermissions(method);
        } else if (path.contains("/categories")) {
            return inferCategoryPermissions(method);
        } else if (path.contains("/users")) {
            return inferUserPermissions(method, path);
        } else if (path.contains("/subscription")) {
            return inferSubscriptionPermissions(method);
        } else if (path.contains("/producers")) {
            return inferProducerPermissions(method, path);
        } else if (path.contains("/review")) {
            return List.of("CONTENT_REVIEW_READ");
        } else if (path.contains("/audit")) {
            return List.of("AUDIT_READ");
        } else if (path.contains("/analytics") || path.contains("/dashboard")) {
            return List.of("ANALYTICS_READ");
        } else if (path.contains("/bulk")) {
            return List.of("BULK_OPERATIONS");
        }
        
        return List.of();
    }

    private List<String> inferVideoPermissions(HttpMethod method) {
        if (method == HttpMethod.GET) return List.of("VIDEO_READ");
        if (method == HttpMethod.POST) return List.of("VIDEO_CREATE");
        if (method == HttpMethod.PUT || method == HttpMethod.PATCH) return List.of("VIDEO_UPDATE");
        if (method == HttpMethod.DELETE) return List.of("VIDEO_DELETE");
        return List.of("VIDEO_READ");
    }

    private List<String> inferCategoryPermissions(HttpMethod method) {
        if (method == HttpMethod.GET) return List.of("CATEGORY_READ");
        if (method == HttpMethod.POST) return List.of("CATEGORY_CREATE");
        if (method == HttpMethod.PUT || method == HttpMethod.PATCH) return List.of("CATEGORY_UPDATE");
        if (method == HttpMethod.DELETE) return List.of("CATEGORY_DELETE");
        return List.of("CATEGORY_READ");
    }

    private List<String> inferUserPermissions(HttpMethod method, String path) {
        if (path.contains("/suspend")) return List.of("USER_SUSPEND");
        if (path.contains("/delete")) return List.of("USER_DELETE");
        if (method == HttpMethod.GET) return List.of("USER_READ");
        if (method == HttpMethod.PUT || method == HttpMethod.PATCH) return List.of("USER_UPDATE");
        return List.of("USER_READ");
    }

    private List<String> inferSubscriptionPermissions(HttpMethod method) {
        if (method == HttpMethod.GET) return List.of("SUBSCRIPTION_READ");
        if (method == HttpMethod.POST) return List.of("SUBSCRIPTION_CREATE");
        if (method == HttpMethod.PUT || method == HttpMethod.PATCH) return List.of("SUBSCRIPTION_UPDATE");
        if (method == HttpMethod.DELETE) return List.of("SUBSCRIPTION_DELETE");
        return List.of("SUBSCRIPTION_READ");
    }

    private List<String> inferProducerPermissions(HttpMethod method, String path) {
        if (path.contains("/verify")) return List.of("PRODUCER_VERIFY");
        if (path.contains("/suspend")) return List.of("PRODUCER_SUSPEND");
        if (method == HttpMethod.GET) return List.of("PRODUCER_READ");
        if (method == HttpMethod.POST) return List.of("PRODUCER_CREATE");
        return List.of("PRODUCER_READ");
    }

    private Mono<Void> onError(ServerHttpResponse response, String message, HttpStatus status) {
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        String body = String.format(
            "{\"success\":false,\"message\":\"%s\",\"code\":\"%s\"}",
            message,
            status.name()
        );
        
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Configuration properties can be added here if needed
    }
}
