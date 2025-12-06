package com.netflix.subscription.dto;

import com.netflix.subscription.entity.Subscription;
import com.netflix.subscription.entity.SubscriptionPlan;
import com.netflix.subscription.service.SubscriptionPaymentService.SubscriptionWithPlanDetails;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for subscription status.
 * 
 * Requirements: 5.1, 5.2, 5.3
 */
public record SubscriptionStatusResponse(
    String subscriptionId,
    String status,
    LocalDate startDate,
    LocalDate endDate,
    LocalDate renewalDate,
    boolean autoRenew,
    PlanDetails plan
) {
    /**
     * Plan details nested in the status response.
     */
    public record PlanDetails(
        String id,
        String name,
        BigDecimal price,
        String maxQuality,
        Integer maxStreams,
        List<String> features
    ) {
        public static PlanDetails from(SubscriptionPlan plan) {
            if (plan == null) {
                return null;
            }
            return new PlanDetails(
                plan.getId(),
                plan.getName(),
                plan.getPrice(),
                plan.getMaxQuality(),
                plan.getMaxStreams(),
                plan.getFeatures()
            );
        }
    }
    
    /**
     * Creates a response from the subscription with plan details.
     */
    public static SubscriptionStatusResponse from(SubscriptionWithPlanDetails details) {
        Subscription subscription = details.subscription();
        SubscriptionPlan plan = details.plan();
        
        // Renewal date is the end date for active subscriptions
        LocalDate renewalDate = subscription.getStatus() == Subscription.SubscriptionStatus.ACTIVE 
            ? subscription.getEndDate() 
            : null;
        
        return new SubscriptionStatusResponse(
            subscription.getId(),
            subscription.getStatus().name(),
            subscription.getStartDate(),
            subscription.getEndDate(),
            renewalDate,
            true, // Default to auto-renew for now
            PlanDetails.from(plan)
        );
    }
}
