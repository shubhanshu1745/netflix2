package com.netflix.subscription.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Event model for payment events published to Kafka.
 * Used for payment history tracking and analytics.
 * 
 * Requirements: 7.1
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentEvent {
    
    private String eventId;
    private String eventType;
    private String userId;
    private String subscriptionId;
    private String paymentReferenceId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private LocalDateTime timestamp;
    
    @Builder.Default
    private Map<String, String> metadata = new HashMap<>();

    // Event types
    public static final String EVENT_PAYMENT_INITIATED = "PAYMENT_INITIATED";
    public static final String EVENT_PAYMENT_COMPLETED = "PAYMENT_COMPLETED";
    public static final String EVENT_PAYMENT_FAILED = "PAYMENT_FAILED";
    public static final String EVENT_PAYMENT_DECLINED = "PAYMENT_DECLINED";
    public static final String EVENT_REFUND_INITIATED = "REFUND_INITIATED";
    public static final String EVENT_REFUND_COMPLETED = "REFUND_COMPLETED";

    /**
     * Generate a unique event ID.
     */
    public static String generateEventId() {
        return "EVT-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    /**
     * Create a payment initiated event.
     */
    public static PaymentEvent paymentInitiated(String userId, String subscriptionId, 
                                                 BigDecimal amount, String currency) {
        return PaymentEvent.builder()
                .eventId(generateEventId())
                .eventType(EVENT_PAYMENT_INITIATED)
                .userId(userId)
                .subscriptionId(subscriptionId)
                .amount(amount)
                .currency(currency)
                .status(PaymentStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create a payment completed event.
     */
    public static PaymentEvent paymentCompleted(String userId, String subscriptionId,
                                                 String paymentReferenceId, BigDecimal amount, String currency) {
        return PaymentEvent.builder()
                .eventId(generateEventId())
                .eventType(EVENT_PAYMENT_COMPLETED)
                .userId(userId)
                .subscriptionId(subscriptionId)
                .paymentReferenceId(paymentReferenceId)
                .amount(amount)
                .currency(currency)
                .status(PaymentStatus.COMPLETED)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create a payment failed event.
     */
    public static PaymentEvent paymentFailed(String userId, String subscriptionId,
                                              String errorCode, String errorMessage) {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("errorCode", errorCode);
        metadata.put("errorMessage", errorMessage);
        
        return PaymentEvent.builder()
                .eventId(generateEventId())
                .eventType(EVENT_PAYMENT_FAILED)
                .userId(userId)
                .subscriptionId(subscriptionId)
                .status(PaymentStatus.FAILED)
                .timestamp(LocalDateTime.now())
                .metadata(metadata)
                .build();
    }

    /**
     * Create a refund completed event.
     */
    public static PaymentEvent refundCompleted(String userId, String subscriptionId,
                                                String paymentReferenceId, BigDecimal amount, String currency) {
        return PaymentEvent.builder()
                .eventId(generateEventId())
                .eventType(EVENT_REFUND_COMPLETED)
                .userId(userId)
                .subscriptionId(subscriptionId)
                .paymentReferenceId(paymentReferenceId)
                .amount(amount)
                .currency(currency)
                .status(PaymentStatus.REFUNDED)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
