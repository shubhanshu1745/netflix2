package com.netflix.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Event published when subscription payment-related state changes occur.
 * Used for tracking subscription creation and plan changes with payment information.
 * 
 * Requirements: 4.4, 7.4
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubscriptionPaymentEvent {
    
    /**
     * Type of event: SUBSCRIPTION_CREATED, PLAN_CHANGED
     */
    private String eventType;
    
    /**
     * Unique identifier for the subscription
     */
    private String subscriptionId;
    
    /**
     * User ID associated with the subscription
     */
    private String userId;
    
    /**
     * Plan ID for the subscription
     */
    private String planId;
    
    /**
     * Payment ID associated with this event (may be null for plan changes)
     */
    private String paymentId;
    
    /**
     * Plan name for display purposes
     */
    private String planName;
    
    /**
     * Current subscription status
     */
    private String status;
    
    /**
     * Subscription start date
     */
    private LocalDate startDate;
    
    /**
     * Subscription end date
     */
    private LocalDate endDate;
    
    /**
     * Payment amount (if applicable)
     */
    private BigDecimal amount;
    
    /**
     * Payment reference ID from payment processor
     */
    private String paymentReferenceId;
    
    /**
     * Timestamp when the event was created
     */
    private Instant timestamp;
    
    /**
     * Event type constants
     */
    public static final String EVENT_TYPE_CREATED = "SUBSCRIPTION_CREATED";
    public static final String EVENT_TYPE_PLAN_CHANGED = "PLAN_CHANGED";
}
