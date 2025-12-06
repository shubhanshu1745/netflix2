package com.netflix.subscription.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.subscription.dto.AdminSubscriptionDto;
import com.netflix.subscription.service.AdminSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Admin Subscription Controller - Provides CRUD operations for subscription plan management.
 * 
 * Endpoints:
 * - GET /api/v1/admin/subscription-plans - List plans with metrics
 * - POST /api/v1/admin/subscription-plans - Create plan
 * - GET /api/v1/admin/subscription-plans/{id} - Get plan by ID
 * - PUT /api/v1/admin/subscription-plans/{id} - Update plan
 * - PUT /api/v1/admin/subscription-plans/{id}/disable - Disable plan
 * - PUT /api/v1/admin/subscription-plans/{id}/enable - Enable plan
 * - GET /api/v1/admin/subscription-plans/{id}/metrics - Get plan metrics
 * 
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5
 */
@RestController
@RequestMapping("/api/v1/admin/subscription-plans")
@RequiredArgsConstructor
@Slf4j
public class AdminSubscriptionController {

    private final AdminSubscriptionService adminSubscriptionService;

    /**
     * List all subscription plans with metrics.
     * Requirements: 6.1, 6.5
     */
    @GetMapping
    public ApiResponse<AdminSubscriptionDto.PlanListResponse> listPlans() {
        log.info("Admin listing subscription plans");
        return ApiResponse.success(
                adminSubscriptionService.listPlans(),
                "Subscription plans retrieved successfully"
        );
    }

    /**
     * Get subscription plan by ID with metrics.
     */
    @GetMapping("/{id}")
    public ApiResponse<AdminSubscriptionDto.PlanWithMetricsResponse> getPlan(@PathVariable String id) {
        log.info("Admin getting subscription plan: {}", id);
        return ApiResponse.success(
                adminSubscriptionService.getPlan(id),
                "Subscription plan retrieved successfully"
        );
    }

    /**
     * Create a new subscription plan.
     * Requirements: 6.2
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AdminSubscriptionDto.PlanResponse> createPlan(
            @RequestBody AdminSubscriptionDto.CreatePlanRequest request) {
        log.info("Admin creating subscription plan: {}", request.getName());
        return ApiResponse.success(
                adminSubscriptionService.createPlan(request),
                "Subscription plan created successfully"
        );
    }

    /**
     * Update an existing subscription plan.
     * Requirements: 6.3
     */
    @PutMapping("/{id}")
    public ApiResponse<AdminSubscriptionDto.PlanResponse> updatePlan(
            @PathVariable String id,
            @RequestBody AdminSubscriptionDto.UpdatePlanRequest request) {
        log.info("Admin updating subscription plan: {}", id);
        return ApiResponse.success(
                adminSubscriptionService.updatePlan(id, request),
                "Subscription plan updated successfully"
        );
    }

    /**
     * Disable a subscription plan.
     * Requirements: 6.4
     * Prevents new subscriptions while maintaining existing ones.
     */
    @PutMapping("/{id}/disable")
    public ApiResponse<AdminSubscriptionDto.PlanResponse> disablePlan(@PathVariable String id) {
        log.info("Admin disabling subscription plan: {}", id);
        return ApiResponse.success(
                adminSubscriptionService.disablePlan(id),
                "Subscription plan disabled successfully"
        );
    }

    /**
     * Enable a subscription plan.
     */
    @PutMapping("/{id}/enable")
    public ApiResponse<AdminSubscriptionDto.PlanResponse> enablePlan(@PathVariable String id) {
        log.info("Admin enabling subscription plan: {}", id);
        return ApiResponse.success(
                adminSubscriptionService.enablePlan(id),
                "Subscription plan enabled successfully"
        );
    }

    /**
     * Get metrics for a specific subscription plan.
     * Requirements: 6.5
     */
    @GetMapping("/{id}/metrics")
    public ApiResponse<AdminSubscriptionDto.PlanMetricsResponse> getPlanMetrics(@PathVariable String id) {
        log.info("Admin getting metrics for subscription plan: {}", id);
        return ApiResponse.success(
                adminSubscriptionService.getPlanMetrics(id),
                "Plan metrics retrieved successfully"
        );
    }
}
