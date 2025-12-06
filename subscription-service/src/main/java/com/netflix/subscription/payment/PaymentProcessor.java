package com.netflix.subscription.payment;

/**
 * Interface for payment processing operations.
 * This abstraction allows for easy replacement of the payment provider.
 * 
 * Requirements: 3.1, 3.4, 5.5, 7.3
 */
public interface PaymentProcessor {
    
    /**
     * Processes a payment request.
     *
     * @param request the payment request containing card details and amount
     * @return the result of the payment operation
     */
    PaymentResult processPayment(PaymentRequest request);
    
    /**
     * Refunds a previously processed payment.
     *
     * @param paymentReferenceId the reference ID of the payment to refund
     * @return the result of the refund operation
     */
    PaymentResult refundPayment(String paymentReferenceId);
    
    /**
     * Validates card details without processing a payment.
     *
     * @param card the card details to validate
     * @return true if the card details are valid, false otherwise
     */
    boolean validateCard(CardDetails card);

    /**
     * Generates a payment receipt from a payment result and request.
     *
     * @param result the payment result
     * @param request the original payment request
     * @return the generated payment receipt
     */
    PaymentReceipt generateReceipt(PaymentResult result, PaymentRequest request);
}
