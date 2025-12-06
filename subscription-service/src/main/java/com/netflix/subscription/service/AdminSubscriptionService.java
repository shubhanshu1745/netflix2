package com.netflix.subscription.service;

import com.netflix.common.exception.BadRequestException;
import com.netflix.common.exception.ResourceNotFoundException;
import com.netflix.subscription.dto.AdminSubscriptionDto;
import com.netflix.subscription.entity.Subscription;
import com.netflix.subscription.entity.SubscriptionPlan;
import com.netflix.subscription.repository.SubscriptionPlanRepository;
import com.netflix.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin Subscription Service - Handles subscription plan management operations.
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminSubscriptionService {

    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;

    /**
     * List all subscription plans with metrics.
     * Requirements: 6.1, 6.5
     */
    @Transactional(readOnly = true)
    public AdminSubscriptionDto.PlanListResponse listPlans() {
        List<SubscriptionPlan> plans = planRepository.findAll();
        
        List<AdminSubscriptionDto.PlanWithMetricsResponse> planResponses = plans.stream()
                .map(this::mapToResponseWithMetrics)
                .collect(Collectors.toList());
        
        // Calculate summary metrics
        long totalSubscribers = planResponses.stream()
                .mapToLong(AdminSubscriptionDto.PlanWithMetricsResponse::getActiveSubscribers)
                .sum();
        
        BigDecimal totalRevenue = planResponses.stream()
                .map(AdminSubscriptionDto.PlanWithMetricsResponse::getEstimatedMonthlyRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        AdminSubscriptionDto.PlanSummaryMetrics summary = AdminSubscriptionDto.PlanSummaryMetrics.builder()
                .totalPlans(plans.size())
                .activePlans(plans.stream().filter(p -> Boolean.TRUE.equals(p.getActive())).count())
                .totalSubscribers(totalSubscribers)
                .totalMonthlyRevenue(totalRevenue)
                .build();
        
        return AdminSubscriptionDto.PlanListResponse.builder()
                .plans(planResponses)
                .totalCount(plans.size())
                .summary(summary)
                .build();
    }


    /**
     * Get a single plan by ID.
     */
    @Transactional(readOnly = true)
    public AdminSubscriptionDto.PlanWithMetricsResponse getPlan(String id) {
        SubscriptionPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found with id: " + id));
        return mapToResponseWithMetrics(plan);
    }

    /**
     * Create a new subscription plan.
     * Requirements: 6.2
     */
    @Transactional
    public AdminSubscriptionDto.PlanResponse createPlan(AdminSubscriptionDto.CreatePlanRequest request) {
        // Validate name
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BadRequestException("Plan name is required");
        }
        
        // Check for duplicate name
        if (planRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new BadRequestException("Plan with name '" + request.getName() + "' already exists");
        }
        
        // Validate price
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Valid price is required");
        }
        
        SubscriptionPlan plan = SubscriptionPlan.builder()
                .name(request.getName().trim())
                .price(request.getPrice())
                .maxQuality(request.getMaxQuality() != null ? request.getMaxQuality() : "1080p")
                .maxStreams(request.getMaxStreams() != null ? request.getMaxStreams() : 1)
                .features(request.getFeatures())
                .effectiveDate(request.getEffectiveDate())
                .active(true)
                .build();
        
        SubscriptionPlan saved = planRepository.save(plan);
        log.info("Created subscription plan: {} ({})", saved.getName(), saved.getId());
        
        return mapToResponse(saved);
    }

    /**
     * Update an existing subscription plan.
     * Requirements: 6.3
     */
    @Transactional
    public AdminSubscriptionDto.PlanResponse updatePlan(String id, AdminSubscriptionDto.UpdatePlanRequest request) {
        SubscriptionPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found with id: " + id));
        
        // Validate name if provided
        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            if (planRepository.existsByNameIgnoreCaseAndIdNot(request.getName().trim(), id)) {
                throw new BadRequestException("Plan with name '" + request.getName() + "' already exists");
            }
            plan.setName(request.getName().trim());
        }
        
        if (request.getPrice() != null) {
            if (request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new BadRequestException("Price cannot be negative");
            }
            plan.setPrice(request.getPrice());
        }
        
        if (request.getMaxQuality() != null) {
            plan.setMaxQuality(request.getMaxQuality());
        }
        
        if (request.getMaxStreams() != null) {
            plan.setMaxStreams(request.getMaxStreams());
        }
        
        if (request.getFeatures() != null) {
            plan.setFeatures(request.getFeatures());
        }
        
        if (request.getEffectiveDate() != null) {
            plan.setEffectiveDate(request.getEffectiveDate());
        }
        
        SubscriptionPlan saved = planRepository.save(plan);
        log.info("Updated subscription plan: {} ({})", saved.getName(), saved.getId());
        
        return mapToResponse(saved);
    }

    /**
     * Disable a subscription plan.
     * Requirements: 6.4
     * Prevents new subscriptions while maintaining existing ones.
     */
    @Transactional
    public AdminSubscriptionDto.PlanResponse disablePlan(String id) {
        SubscriptionPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found with id: " + id));
        
        plan.setActive(false);
        SubscriptionPlan saved = planRepository.save(plan);
        log.info("Disabled subscription plan: {} ({})", saved.getName(), saved.getId());
        
        return mapToResponse(saved);
    }

    /**
     * Enable a subscription plan.
     */
    @Transactional
    public AdminSubscriptionDto.PlanResponse enablePlan(String id) {
        SubscriptionPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found with id: " + id));
        
        plan.setActive(true);
        SubscriptionPlan saved = planRepository.save(plan);
        log.info("Enabled subscription plan: {} ({})", saved.getName(), saved.getId());
        
        return mapToResponse(saved);
    }

    /**
     * Get metrics for a specific plan.
     * Requirements: 6.5
     */
    @Transactional(readOnly = true)
    public AdminSubscriptionDto.PlanMetricsResponse getPlanMetrics(String id) {
        SubscriptionPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found with id: " + id));
        
        long activeSubscribers = subscriptionRepository.countByPlanIdAndStatus(id, Subscription.SubscriptionStatus.ACTIVE);
        long totalSubscribers = subscriptionRepository.countByPlanId(id);
        BigDecimal monthlyRevenue = plan.getPrice().multiply(BigDecimal.valueOf(activeSubscribers));
        
        return AdminSubscriptionDto.PlanMetricsResponse.builder()
                .planId(id)
                .planName(plan.getName())
                .totalSubscribers(totalSubscribers)
                .activeSubscribers(activeSubscribers)
                .monthlyRevenue(monthlyRevenue)
                .build();
    }

    private AdminSubscriptionDto.PlanResponse mapToResponse(SubscriptionPlan plan) {
        return AdminSubscriptionDto.PlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .price(plan.getPrice())
                .maxQuality(plan.getMaxQuality())
                .maxStreams(plan.getMaxStreams())
                .features(plan.getFeatures())
                .active(plan.getActive())
                .effectiveDate(plan.getEffectiveDate())
                .createdAt(plan.getCreatedAt())
                .modifiedAt(plan.getModifiedAt())
                .build();
    }

    private AdminSubscriptionDto.PlanWithMetricsResponse mapToResponseWithMetrics(SubscriptionPlan plan) {
        long activeSubscribers = subscriptionRepository.countByPlanIdAndStatus(plan.getId(), Subscription.SubscriptionStatus.ACTIVE);
        long totalSubscribers = subscriptionRepository.countByPlanId(plan.getId());
        BigDecimal monthlyRevenue = plan.getPrice().multiply(BigDecimal.valueOf(activeSubscribers));
        
        return AdminSubscriptionDto.PlanWithMetricsResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .price(plan.getPrice())
                .maxQuality(plan.getMaxQuality())
                .maxStreams(plan.getMaxStreams())
                .features(plan.getFeatures())
                .active(plan.getActive())
                .effectiveDate(plan.getEffectiveDate())
                .createdAt(plan.getCreatedAt())
                .modifiedAt(plan.getModifiedAt())
                .subscriberCount(totalSubscribers)
                .activeSubscribers(activeSubscribers)
                .estimatedMonthlyRevenue(monthlyRevenue)
                .build();
    }
}
