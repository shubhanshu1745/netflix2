package com.netflix.subscription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Subscription DTOs for request/response handling
 */
public class SubscriptionDto {

    // ========================================
    // Request DTOs
    // ========================================

    /**
     * Request to create a new subscription
     */
    public record CreateSubscriptionRequest(
        @NotBlank(message = "User ID is required")
        String userId,
        
        @NotBlank(message = "Plan ID is required")
        String planId,
        
        String paymentMethodId,
        
        String promoCode
    ) {}

    /**
     * Request to update subscription
     */
    public record UpdateSubscriptionRequest(
        String planId,
        Boolean autoRenew
    ) {}

    /**
     * Request to cancel subscription
     */
    public record CancelSubscriptionRequest(
        @NotBlank(message = "Reason is required")
        String reason,
        
        boolean immediate
    ) {}

    // ========================================
    // Response DTOs
    // ========================================

    /**
     * Subscription plan response
     */
    public record PlanResponse(
        String id,
        String name,
        String tier,
        BigDecimal price,
        String currency,
        String billingPeriod,
        String maxQuality,
        int maxStreams,
        boolean downloadEnabled,
        boolean adsEnabled,
        List<String> features,
        boolean isPopular,
        boolean isActive
    ) {}

    /**
     * User subscription response
     */
    public record SubscriptionResponse(
        String id,
        String userId,
        PlanResponse plan,
        String status,
        LocalDateTime startDate,
        LocalDateTime endDate,
        boolean autoRenew,
        LocalDateTime nextBillingDate,
        LocalDateTime cancelledAt
    ) {}

    /**
     * Subscription status response
     */
    public record SubscriptionStatusResponse(
        boolean isActive,
        String tier,
        String maxQuality,
        int maxStreams,
        int daysRemaining,
        boolean canStream
    ) {}

    /**
     * Payment response
     */
    public record PaymentResponse(
        String id,
        String subscriptionId,
        BigDecimal amount,
        String currency,
        String status,
        LocalDateTime paidAt,
        String receiptUrl
    ) {}
}
