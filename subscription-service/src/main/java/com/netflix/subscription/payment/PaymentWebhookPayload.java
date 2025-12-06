package com.netflix.subscription.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payload for payment webhook notifications.
 * Used to simulate async payment confirmations from payment gateways.
 * 
 * Requirements: 6.1, 6.2, 6.3
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentWebhookPayload {
    
    private String webhookId;
    private String eventType;
    private String paymentReferenceId;
    private PaymentStatus status;
    private LocalDateTime timestamp;
    private String signature;
    
    // Additional metadata
    private String userId;
    private String subscriptionId;
    private String errorCode;
    private String errorMessage;

    /**
     * Event types for webhook notifications.
     */
    public static final String EVENT_PAYMENT_COMPLETED = "payment.completed";
    public static final String EVENT_PAYMENT_FAILED = "payment.failed";
    public static final String EVENT_PAYMENT_REFUNDED = "payment.refunded";
    public static final String EVENT_3DS_COMPLETED = "payment.3ds_completed";
    public static final String EVENT_3DS_FAILED = "payment.3ds_failed";

    /**
     * Generate a unique webhook ID.
     */
    public static String generateWebhookId() {
        return "WHK-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    /**
     * Generate a dummy signature for the webhook.
     * In production, this would be a cryptographic signature.
     */
    public static String generateSignature(String paymentReferenceId, String eventType) {
        // Dummy signature - in production use HMAC-SHA256 with secret key
        return "sig_" + UUID.randomUUID().toString().replace("-", "").substring(0, 32);
    }

    /**
     * Create a payment completed webhook payload.
     */
    public static PaymentWebhookPayload paymentCompleted(String paymentReferenceId, String userId, String subscriptionId) {
        return PaymentWebhookPayload.builder()
                .webhookId(generateWebhookId())
                .eventType(EVENT_PAYMENT_COMPLETED)
                .paymentReferenceId(paymentReferenceId)
                .status(PaymentStatus.COMPLETED)
                .timestamp(LocalDateTime.now())
                .signature(generateSignature(paymentReferenceId, EVENT_PAYMENT_COMPLETED))
                .userId(userId)
                .subscriptionId(subscriptionId)
                .build();
    }

    /**
     * Create a payment failed webhook payload.
     */
    public static PaymentWebhookPayload paymentFailed(String paymentReferenceId, String userId, 
                                                       String subscriptionId, String errorCode, String errorMessage) {
        return PaymentWebhookPayload.builder()
                .webhookId(generateWebhookId())
                .eventType(EVENT_PAYMENT_FAILED)
                .paymentReferenceId(paymentReferenceId)
                .status(PaymentStatus.FAILED)
                .timestamp(LocalDateTime.now())
                .signature(generateSignature(paymentReferenceId, EVENT_PAYMENT_FAILED))
                .userId(userId)
                .subscriptionId(subscriptionId)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build();
    }

    /**
     * Create a 3DS completed webhook payload.
     */
    public static PaymentWebhookPayload threeDSCompleted(String paymentReferenceId, String userId, String subscriptionId) {
        return PaymentWebhookPayload.builder()
                .webhookId(generateWebhookId())
                .eventType(EVENT_3DS_COMPLETED)
                .paymentReferenceId(paymentReferenceId)
                .status(PaymentStatus.COMPLETED)
                .timestamp(LocalDateTime.now())
                .signature(generateSignature(paymentReferenceId, EVENT_3DS_COMPLETED))
                .userId(userId)
                .subscriptionId(subscriptionId)
                .build();
    }

    /**
     * Create a refund completed webhook payload.
     */
    public static PaymentWebhookPayload refundCompleted(String paymentReferenceId, String userId, String subscriptionId) {
        return PaymentWebhookPayload.builder()
                .webhookId(generateWebhookId())
                .eventType(EVENT_PAYMENT_REFUNDED)
                .paymentReferenceId(paymentReferenceId)
                .status(PaymentStatus.REFUNDED)
                .timestamp(LocalDateTime.now())
                .signature(generateSignature(paymentReferenceId, EVENT_PAYMENT_REFUNDED))
                .userId(userId)
                .subscriptionId(subscriptionId)
                .build();
    }

    /**
     * Verify the webhook signature (dummy implementation).
     * In production, this would verify HMAC-SHA256 signature.
     */
    public boolean verifySignature(String secretKey) {
        // Dummy verification - always returns true for valid format
        return signature != null && signature.startsWith("sig_") && signature.length() == 36;
    }
}
