package com.netflix.subscription.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO representing a payment request.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequest {
    private String userId;
    private String subscriptionId;
    private BigDecimal amount;
    private String currency;
    private CardDetails cardDetails;
    private String idempotencyKey;
}
