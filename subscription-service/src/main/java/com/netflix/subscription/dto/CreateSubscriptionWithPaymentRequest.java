package com.netflix.subscription.dto;

import com.netflix.subscription.payment.CardDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating a subscription with payment.
 * 
 * Requirements: 1.3, 6.1
 */
public record CreateSubscriptionWithPaymentRequest(
    @NotBlank(message = "Plan ID is required")
    String planId,
    
    @NotNull(message = "Card details are required")
    @Valid
    CardDetailsDto cardDetails
) {
    /**
     * Card details DTO for the request.
     */
    public record CardDetailsDto(
        @NotBlank(message = "Card number is required")
        String cardNumber,
        
        @NotBlank(message = "Expiry month is required")
        String expiryMonth,
        
        @NotBlank(message = "Expiry year is required")
        String expiryYear,
        
        @NotBlank(message = "CVV is required")
        String cvv,
        
        @NotBlank(message = "Cardholder name is required")
        String cardholderName
    ) {
        /**
         * Converts this DTO to the payment CardDetails object.
         */
        public CardDetails toCardDetails() {
            return CardDetails.builder()
                    .cardNumber(cardNumber)
                    .expiryMonth(expiryMonth)
                    .expiryYear(expiryYear)
                    .cvv(cvv)
                    .cardholderName(cardholderName)
                    .build();
        }
    }
}
