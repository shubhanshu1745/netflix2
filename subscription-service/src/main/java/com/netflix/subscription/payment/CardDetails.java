package com.netflix.subscription.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing card payment details.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardDetails {
    private String cardNumber;
    private String expiryMonth;
    private String expiryYear;
    private String cvv;
    private String cardholderName;
    
    /**
     * Returns the last 4 digits of the card number.
     */
    public String getLast4() {
        if (cardNumber == null || cardNumber.length() < 4) {
            return null;
        }
        String digitsOnly = cardNumber.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 4) {
            return null;
        }
        return digitsOnly.substring(digitsOnly.length() - 4);
    }
}
