package com.netflix.subscription.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO representing the result of a payment operation.
 * 
 * Requirements: 5.5, 5.6, 5.7
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResult {
    private boolean success;
    private PaymentStatus status;
    private String paymentReferenceId;
    private String errorMessage;
    private String errorCode;
    private LocalDateTime processedAt;
    private long processingTimeMs;

    /**
     * Creates a successful payment result.
     */
    public static PaymentResult success(String paymentReferenceId) {
        return PaymentResult.builder()
                .success(true)
                .status(PaymentStatus.COMPLETED)
                .paymentReferenceId(paymentReferenceId)
                .processedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Creates a failed payment result.
     */
    public static PaymentResult failure(String errorCode, String errorMessage) {
        return PaymentResult.builder()
                .success(false)
                .status(PaymentStatus.FAILED)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .processedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Creates a declined payment result.
     */
    public static PaymentResult declined(String errorCode, String errorMessage) {
        return PaymentResult.builder()
                .success(false)
                .status(PaymentStatus.DECLINED)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .processedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Creates a processing error result.
     */
    public static PaymentResult processingError(String errorCode, String errorMessage) {
        return PaymentResult.builder()
                .success(false)
                .status(PaymentStatus.PROCESSING_ERROR)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .processedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Creates a 3DS required result.
     */
    public static PaymentResult requires3DS(String paymentReferenceId) {
        return PaymentResult.builder()
                .success(false)
                .status(PaymentStatus.REQUIRES_3DS)
                .paymentReferenceId(paymentReferenceId)
                .errorCode("3DS_REQUIRED")
                .errorMessage("Additional verification required. Please complete 3D Secure authentication.")
                .processedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Creates a refund result.
     */
    public static PaymentResult refunded(String paymentReferenceId) {
        return PaymentResult.builder()
                .success(true)
                .status(PaymentStatus.REFUNDED)
                .paymentReferenceId(paymentReferenceId)
                .processedAt(LocalDateTime.now())
                .build();
    }
}
