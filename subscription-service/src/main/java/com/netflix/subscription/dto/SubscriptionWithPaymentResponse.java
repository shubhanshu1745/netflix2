package com.netflix.subscription.dto;

import com.netflix.subscription.entity.Payment;
import com.netflix.subscription.entity.Subscription;
import com.netflix.subscription.entity.SubscriptionPlan;
import com.netflix.subscription.service.SubscriptionPaymentService.SubscriptionWithPaymentResult;

import java.time.LocalDate;

/**
 * Response DTO for subscription creation with payment.
 * 
 * Requirements: 1.3, 4.1, 4.2, 4.3
 */
public record SubscriptionWithPaymentResponse(
    String subscriptionId,
    String planId,
    String planName,
    String status,
    LocalDate startDate,
    LocalDate endDate,
    String paymentReferenceId
) {
    /**
     * Creates a response from the subscription with payment result.
     */
    public static SubscriptionWithPaymentResponse from(SubscriptionWithPaymentResult result) {
        Subscription subscription = result.subscription();
        SubscriptionPlan plan = result.plan();
        Payment payment = result.payment();
        
        return new SubscriptionWithPaymentResponse(
            subscription.getId(),
            subscription.getPlanId(),
            plan != null ? plan.getName() : null,
            subscription.getStatus().name(),
            subscription.getStartDate(),
            subscription.getEndDate(),
            payment != null ? payment.getPaymentReferenceId() : null
        );
    }
}
