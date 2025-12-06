package com.netflix.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Event published when subscription state changes.
 * Used for notifications and user service updates.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubscriptionEvent {
    
    /**
     * Type of event: CREATED, RENEWED, CANCELLED, EXPIRED, PAYMENT_FAILED
     */
    private String eventType;
    
    private String subscriptionId;
    private String userId;
    private String planId;
    private String planName;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private Instant timestamp;
}
