package com.netflix.subscription.payment;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for DummyPaymentProcessor.
 * 
 * **Feature: subscription-payment-flow, Property 5: Dummy Payment Processor Success**
 * **Validates: Requirements 3.2, 3.3**
 * 
 * Property: For any payment request with valid card format (16 digits, valid expiry, 
 * 3-4 digit CVV, non-empty name), the DummyPaymentProcessor SHALL return a successful 
 * payment result with a generated reference ID.
 */
public class DummyPaymentProcessorPropertyTest {

    private final DummyPaymentProcessor processor = new DummyPaymentProcessor();

    /**
     * Property 5: Dummy Payment Processor Success
     * 
     * For any payment request with valid card format, the processor should return
     * a successful payment result with a generated reference ID.
     */
    @Property(tries = 100)
    void validCardDetailsShouldResultInSuccessfulPayment(
            @ForAll("validCardNumbers") String cardNumber,
            @ForAll("validExpiryMonths") String expiryMonth,
            @ForAll("validExpiryYears") String expiryYear,
            @ForAll("validCvvs") String cvv,
            @ForAll("validCardholderNames") String cardholderName,
            @ForAll @BigRange(min = "1.00", max = "1000.00") BigDecimal amount) {
        
        CardDetails cardDetails = CardDetails.builder()
                .cardNumber(cardNumber)
                .expiryMonth(expiryMonth)
                .expiryYear(expiryYear)
                .cvv(cvv)
                .cardholderName(cardholderName)
                .build();
        
        PaymentRequest request = PaymentRequest.builder()
                .userId("user-123")
                .subscriptionId("sub-456")
                .amount(amount)
                .currency("USD")
                .cardDetails(cardDetails)
                .build();
        
        PaymentResult result = processor.processPayment(request);
        
        assertThat(result.isSuccess())
                .as("Payment with valid card details should succeed")
                .isTrue();
        assertThat(result.getStatus())
                .as("Payment status should be COMPLETED")
                .isEqualTo(PaymentStatus.COMPLETED);
        assertThat(result.getPaymentReferenceId())
                .as("Payment should have a reference ID")
                .isNotNull()
                .isNotBlank()
                .startsWith("PAY-");
        assertThat(result.getProcessedAt())
                .as("Payment should have a processed timestamp")
                .isNotNull();
    }

    /**
     * Property: Invalid card numbers should result in failed payment.
     */
    @Property(tries = 100)
    void invalidCardNumberShouldResultInFailedPayment(
            @ForAll("invalidCardNumbers") String cardNumber,
            @ForAll("validExpiryMonths") String expiryMonth,
            @ForAll("validExpiryYears") String expiryYear,
            @ForAll("validCvvs") String cvv,
            @ForAll("validCardholderNames") String cardholderName) {
        
        CardDetails cardDetails = CardDetails.builder()
                .cardNumber(cardNumber)
                .expiryMonth(expiryMonth)
                .expiryYear(expiryYear)
                .cvv(cvv)
                .cardholderName(cardholderName)
                .build();
        
        PaymentRequest request = PaymentRequest.builder()
                .userId("user-123")
                .amount(BigDecimal.valueOf(9.99))
                .currency("USD")
                .cardDetails(cardDetails)
                .build();
        
        PaymentResult result = processor.processPayment(request);
        
        assertThat(result.isSuccess())
                .as("Payment with invalid card number should fail")
                .isFalse();
        assertThat(result.getStatus())
                .as("Payment status should be FAILED")
                .isEqualTo(PaymentStatus.FAILED);
    }

    /**
     * Property: Invalid CVV should result in failed payment.
     */
    @Property(tries = 100)
    void invalidCvvShouldResultInFailedPayment(
            @ForAll("validCardNumbers") String cardNumber,
            @ForAll("validExpiryMonths") String expiryMonth,
            @ForAll("validExpiryYears") String expiryYear,
            @ForAll("invalidCvvs") String cvv,
            @ForAll("validCardholderNames") String cardholderName) {
        
        CardDetails cardDetails = CardDetails.builder()
                .cardNumber(cardNumber)
                .expiryMonth(expiryMonth)
                .expiryYear(expiryYear)
                .cvv(cvv)
                .cardholderName(cardholderName)
                .build();
        
        PaymentRequest request = PaymentRequest.builder()
                .userId("user-123")
                .amount(BigDecimal.valueOf(9.99))
                .currency("USD")
                .cardDetails(cardDetails)
                .build();
        
        PaymentResult result = processor.processPayment(request);
        
        assertThat(result.isSuccess())
                .as("Payment with invalid CVV should fail")
                .isFalse();
    }

    /**
     * Property: Card validation should be consistent with payment processing.
     */
    @Property(tries = 100)
    void cardValidationShouldBeConsistentWithPaymentProcessing(
            @ForAll("validCardNumbers") String cardNumber,
            @ForAll("validExpiryMonths") String expiryMonth,
            @ForAll("validExpiryYears") String expiryYear,
            @ForAll("validCvvs") String cvv,
            @ForAll("validCardholderNames") String cardholderName) {
        
        CardDetails cardDetails = CardDetails.builder()
                .cardNumber(cardNumber)
                .expiryMonth(expiryMonth)
                .expiryYear(expiryYear)
                .cvv(cvv)
                .cardholderName(cardholderName)
                .build();
        
        boolean isValid = processor.validateCard(cardDetails);
        
        PaymentRequest request = PaymentRequest.builder()
                .userId("user-123")
                .amount(BigDecimal.valueOf(9.99))
                .currency("USD")
                .cardDetails(cardDetails)
                .build();
        
        PaymentResult result = processor.processPayment(request);
        
        assertThat(result.isSuccess())
                .as("Payment success should match card validation result")
                .isEqualTo(isValid);
    }

    /**
     * Property: Each successful payment should have a unique reference ID.
     */
    @Property(tries = 50)
    void successfulPaymentsShouldHaveUniqueReferenceIds(
            @ForAll("validCardNumbers") String cardNumber,
            @ForAll("validExpiryMonths") String expiryMonth,
            @ForAll("validExpiryYears") String expiryYear,
            @ForAll("validCvvs") String cvv,
            @ForAll("validCardholderNames") String cardholderName) {
        
        CardDetails cardDetails = CardDetails.builder()
                .cardNumber(cardNumber)
                .expiryMonth(expiryMonth)
                .expiryYear(expiryYear)
                .cvv(cvv)
                .cardholderName(cardholderName)
                .build();
        
        PaymentRequest request = PaymentRequest.builder()
                .userId("user-123")
                .amount(BigDecimal.valueOf(9.99))
                .currency("USD")
                .cardDetails(cardDetails)
                .build();
        
        PaymentResult result1 = processor.processPayment(request);
        PaymentResult result2 = processor.processPayment(request);
        
        assertThat(result1.getPaymentReferenceId())
                .as("Each payment should have a unique reference ID")
                .isNotEqualTo(result2.getPaymentReferenceId());
    }

    // Providers for valid inputs
    
    @Provide
    Arbitrary<String> validCardNumbers() {
        return Arbitraries.strings()
                .numeric()
                .ofLength(16)
                .map(s -> s.replaceAll("^0+", "1234567890123456".substring(0, Math.max(1, 16 - s.replaceAll("^0+", "").length()))) + s.replaceAll("^0+", ""))
                .filter(s -> s.length() == 16 && s.matches("\\d{16}"))
                .map(s -> {
                    // Ensure we always have 16 digits
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < 16; i++) {
                        sb.append((char) ('0' + (i + Integer.parseInt(s.substring(i, i + 1))) % 10));
                    }
                    return sb.toString();
                });
    }
    
    @Provide
    Arbitrary<String> validExpiryMonths() {
        return Arbitraries.integers().between(1, 12)
                .map(m -> String.format("%02d", m));
    }
    
    @Provide
    Arbitrary<String> validExpiryYears() {
        int currentYear = YearMonth.now().getYear();
        return Arbitraries.integers().between(currentYear, currentYear + 10)
                .map(y -> String.valueOf(y % 100));
    }
    
    @Provide
    Arbitrary<String> validCvvs() {
        return Arbitraries.oneOf(
                Arbitraries.strings().numeric().ofLength(3),
                Arbitraries.strings().numeric().ofLength(4)
        );
    }
    
    @Provide
    Arbitrary<String> validCardholderNames() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(2)
                .ofMaxLength(50)
                .map(s -> s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase());
    }
    
    // Providers for invalid inputs
    
    @Provide
    Arbitrary<String> invalidCardNumbers() {
        return Arbitraries.oneOf(
                // Too short
                Arbitraries.strings().numeric().ofLength(15),
                // Too long
                Arbitraries.strings().numeric().ofLength(17),
                // Contains letters
                Arbitraries.strings().alpha().ofLength(16),
                // Empty
                Arbitraries.just(""),
                // Null-like
                Arbitraries.just("   ")
        );
    }
    
    @Provide
    Arbitrary<String> invalidCvvs() {
        return Arbitraries.oneOf(
                // Too short
                Arbitraries.strings().numeric().ofLength(2),
                // Too long
                Arbitraries.strings().numeric().ofLength(5),
                // Contains letters
                Arbitraries.strings().alpha().ofLength(3),
                // Empty
                Arbitraries.just(""),
                // Whitespace
                Arbitraries.just("   ")
        );
    }
}
