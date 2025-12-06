package com.netflix.subscription.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Payment receipt model containing all transaction details.
 * Generated after successful payment processing.
 * 
 * Requirements: 5.5, 7.3
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentReceipt {
    
    private String transactionId;
    private String paymentReferenceId;
    private BigDecimal amount;
    private String currency;
    private LocalDateTime timestamp;
    private PaymentStatus status;
    private String maskedCardNumber;
    private String cardBrand;
    private String cardholderName;
    private String userId;
    private String subscriptionId;

    /**
     * Generate a unique transaction ID.
     */
    public static String generateTransactionId() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "TXN-" + timestamp + "-" + random;
    }

    /**
     * Create a receipt from payment result and request.
     */
    public static PaymentReceipt fromPayment(PaymentResult result, PaymentRequest request, String cardBrand, String maskedCard) {
        return PaymentReceipt.builder()
                .transactionId(generateTransactionId())
                .paymentReferenceId(result.getPaymentReferenceId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .timestamp(result.getProcessedAt() != null ? result.getProcessedAt() : LocalDateTime.now())
                .status(result.getStatus())
                .maskedCardNumber(maskedCard)
                .cardBrand(cardBrand)
                .cardholderName(maskName(request.getCardDetails().getCardholderName()))
                .userId(request.getUserId())
                .subscriptionId(request.getSubscriptionId())
                .build();
    }

    /**
     * Mask cardholder name for privacy.
     */
    private static String maskName(String name) {
        if (name == null || name.length() < 2) {
            return "***";
        }
        return name.charAt(0) + "***" + name.charAt(name.length() - 1);
    }

    /**
     * Format receipt as a string for display/logging.
     */
    public String toFormattedString() {
        return String.format(
            "=== PAYMENT RECEIPT ===\n" +
            "Transaction ID: %s\n" +
            "Reference: %s\n" +
            "Amount: %s %s\n" +
            "Status: %s\n" +
            "Card: %s (%s)\n" +
            "Date: %s\n" +
            "=======================",
            transactionId,
            paymentReferenceId,
            amount, currency,
            status,
            maskedCardNumber, cardBrand,
            timestamp != null ? timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "N/A"
        );
    }
}
