package com.netflix.subscription.payment;

/**
 * Enum representing the status of a payment transaction.
 * 
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.7
 */
public enum PaymentStatus {
    PENDING,
    COMPLETED,
    FAILED,
    DECLINED,
    PROCESSING_ERROR,
    REQUIRES_3DS,
    REFUNDED
}
