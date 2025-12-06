package com.netflix.subscription.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dummy payment processor implementation for development and testing.
 * Simulates real payment gateway behavior with card validation, processing delays,
 * and professional-looking transaction references.
 * 
 * IMPORTANT: This is a DUMMY processor - NO real payments are processed.
 * For production, replace with actual payment gateway integration (Stripe, etc.)
 * 
 * Test Cards:
 * - 4111111111111111 = SUCCESS (standard success)
 * - 4000000000000002 = DECLINED (card declined)
 * - 4000000000000119 = PROCESSING_ERROR (gateway error)
 * - 4242424242424242 = REQUIRES_3DS (3D Secure simulation)
 * - Any other valid card = SUCCESS
 * 
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 5.8
 */
@Slf4j
@Component
public class DummyPaymentProcessor implements PaymentProcessor {

    // Test card numbers for different scenarios
    public static final String SUCCESS_CARD = "4111111111111111";
    public static final String DECLINED_CARD = "4000000000000002";
    public static final String PROCESSING_ERROR_CARD = "4000000000000119";
    public static final String REQUIRES_3DS_CARD = "4242424242424242";

    // Configurable delay range (500ms - 2000ms)
    @Value("${payment.processing.delay.min:500}")
    private int minDelayMs = 500;

    @Value("${payment.processing.delay.max:2000}")
    private int maxDelayMs = 2000;

    private final Random random = new Random();
    
    // Store processed payments for refund validation
    private final Map<String, PaymentRequest> processedPayments = new ConcurrentHashMap<>();

    @Override
    public PaymentResult processPayment(PaymentRequest request) {
        String traceId = generateTraceId();
        long startTime = System.currentTimeMillis();
        
        log.info("[PAYMENT] Processing payment request - traceId: {}, userId: {}, amount: {} {}, subscriptionId: {}", 
                traceId, request.getUserId(), request.getAmount(), request.getCurrency(), request.getSubscriptionId());
        
        CardDetails card = request.getCardDetails();
        if (card == null) {
            log.warn("[PAYMENT] Payment failed - traceId: {}, reason: Card details missing", traceId);
            return PaymentResult.failure("CARD_MISSING", "Card details are required");
        }
        
        String cardBrand = detectCardBrand(card.getCardNumber());
        String maskedCard = maskCardNumber(card.getCardNumber());
        log.info("[PAYMENT] Card details - traceId: {}, brand: {}, maskedCard: {}, cardholder: {}", 
                traceId, cardBrand, maskedCard, maskName(card.getCardholderName()));
        
        if (!validateCard(card)) {
            log.warn("[PAYMENT] Payment declined - traceId: {}, reason: Invalid card details", traceId);
            return PaymentResult.failure("CARD_INVALID", "Card validation failed. Please check your card details.");
        }
        
        // Simulate realistic processing delay (500ms - 2000ms)
        log.debug("[PAYMENT] Simulating payment gateway processing - traceId: {}", traceId);
        simulateProcessingDelay();
        
        // Check for test card scenarios
        String cardNumber = normalizeCardNumber(card.getCardNumber());
        PaymentResult result = processTestCardScenario(cardNumber, traceId);
        
        if (result != null) {
            result.setProcessingTimeMs(System.currentTimeMillis() - startTime);
            return result;
        }
        
        // Default: successful payment
        String referenceId = generatePaymentReference();
        String authCode = generateAuthCode();
        
        log.info("[PAYMENT] Payment SUCCESS - traceId: {}, referenceId: {}, authCode: {}, brand: {}, last4: {}, amount: {} {}", 
                traceId, referenceId, authCode, cardBrand, card.getLast4(), request.getAmount(), request.getCurrency());
        
        // Store payment for potential refund
        processedPayments.put(referenceId, request);
        
        return PaymentResult.builder()
                .success(true)
                .status(PaymentStatus.COMPLETED)
                .paymentReferenceId(referenceId)
                .processedAt(LocalDateTime.now())
                .processingTimeMs(System.currentTimeMillis() - startTime)
                .build();
    }

    /**
     * Process test card scenarios based on card number.
     * Returns null for non-test cards (default success path).
     */
    private PaymentResult processTestCardScenario(String cardNumber, String traceId) {
        if (cardNumber.equals(DECLINED_CARD)) {
            log.warn("[PAYMENT] Payment DECLINED - traceId: {}, reason: Test decline card", traceId);
            return PaymentResult.declined("CARD_DECLINED", 
                    "Your card was declined. Please try another payment method.");
        }
        
        if (cardNumber.equals(PROCESSING_ERROR_CARD)) {
            log.error("[PAYMENT] Payment PROCESSING_ERROR - traceId: {}, reason: Test error card", traceId);
            return PaymentResult.processingError("GATEWAY_ERROR", 
                    "Payment processing failed. Please try again later.");
        }
        
        if (cardNumber.equals(REQUIRES_3DS_CARD)) {
            String referenceId = generatePaymentReference();
            log.info("[PAYMENT] Payment REQUIRES_3DS - traceId: {}, referenceId: {}", traceId, referenceId);
            return PaymentResult.requires3DS(referenceId);
        }
        
        // SUCCESS_CARD and other valid cards return null (handled by default success path)
        return null;
    }

    private String normalizeCardNumber(String cardNumber) {
        return cardNumber != null ? cardNumber.replaceAll("[\\s-]", "") : "";
    }

    @Override
    public PaymentResult refundPayment(String paymentReferenceId) {
        String traceId = generateTraceId();
        long startTime = System.currentTimeMillis();
        
        log.info("[REFUND] Processing refund request - traceId: {}, originalPaymentRef: {}", 
                traceId, paymentReferenceId);
        
        if (paymentReferenceId == null || paymentReferenceId.isBlank()) {
            log.warn("[REFUND] Refund failed - traceId: {}, reason: Invalid payment reference", traceId);
            return PaymentResult.failure("INVALID_REFERENCE", "Invalid payment reference ID");
        }
        
        // Validate that the payment exists (in real system, would check database)
        if (!processedPayments.containsKey(paymentReferenceId) && !paymentReferenceId.startsWith("PAY-")) {
            log.warn("[REFUND] Refund failed - traceId: {}, reason: Payment not found", traceId);
            return PaymentResult.failure("PAYMENT_NOT_FOUND", "Original payment not found");
        }
        
        log.debug("[REFUND] Simulating refund processing - traceId: {}", traceId);
        simulateProcessingDelay();
        
        String refundReferenceId = generateRefundReference();
        
        // Remove from processed payments
        processedPayments.remove(paymentReferenceId);
        
        log.info("[REFUND] Refund SUCCESS - traceId: {}, refundRef: {}, originalPaymentRef: {}", 
                traceId, refundReferenceId, paymentReferenceId);
        
        PaymentResult result = PaymentResult.refunded(refundReferenceId);
        result.setProcessingTimeMs(System.currentTimeMillis() - startTime);
        return result;
    }

    @Override
    public boolean validateCard(CardDetails card) {
        if (card == null) {
            log.debug("[VALIDATION] Card is null");
            return false;
        }
        
        boolean numberValid = validateCardNumber(card.getCardNumber());
        boolean expiryValid = validateExpiry(card.getExpiryMonth(), card.getExpiryYear());
        boolean cvvValid = validateCvv(card.getCvv());
        boolean nameValid = validateCardholderName(card.getCardholderName());
        
        log.debug("[VALIDATION] Card validation results - number: {}, expiry: {}, cvv: {}, name: {}", 
                numberValid, expiryValid, cvvValid, nameValid);
        
        return numberValid && expiryValid && cvvValid && nameValid;
    }
    
    public String detectCardBrand(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return "UNKNOWN";
        }
        
        String digitsOnly = cardNumber.replaceAll("[\\s-]", "");
        
        if (digitsOnly.startsWith("4")) {
            return "VISA";
        } else if (digitsOnly.matches("^5[1-5].*")) {
            return "MASTERCARD";
        } else if (digitsOnly.matches("^3[47].*")) {
            return "AMEX";
        } else if (digitsOnly.matches("^6(?:011|5).*")) {
            return "DISCOVER";
        } else if (digitsOnly.matches("^35(?:2[89]|[3-8][0-9]).*")) {
            return "JCB";
        } else if (digitsOnly.matches("^3(?:0[0-5]|[68]).*")) {
            return "DINERS";
        }
        
        return "UNKNOWN";
    }
    
    boolean validateCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            return false;
        }
        String digitsOnly = cardNumber.replaceAll("[\\s-]", "");
        
        if (!digitsOnly.matches("\\d{13,19}")) {
            return false;
        }
        
        return luhnCheck(digitsOnly);
    }
    
    private boolean luhnCheck(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return sum % 10 == 0;
    }
    
    boolean validateExpiry(String month, String year) {
        if (month == null || year == null) {
            return false;
        }
        
        try {
            int monthInt = Integer.parseInt(month);
            int yearInt = Integer.parseInt(year);
            
            if (monthInt < 1 || monthInt > 12) {
                return false;
            }
            
            if (yearInt < 100) {
                yearInt += 2000;
            }
            
            YearMonth expiry = YearMonth.of(yearInt, monthInt);
            YearMonth now = YearMonth.now();
            
            return !expiry.isBefore(now);
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    boolean validateCvv(String cvv) {
        if (cvv == null || cvv.isBlank()) {
            return false;
        }
        return cvv.matches("\\d{3,4}");
    }
    
    boolean validateCardholderName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        return name.trim().length() >= 2 && name.matches("^[a-zA-Z\\s\\-'.]+$");
    }
    
    /**
     * Check if a card number is a test card.
     */
    public boolean isTestCard(String cardNumber) {
        String normalized = normalizeCardNumber(cardNumber);
        return normalized.equals(SUCCESS_CARD) ||
               normalized.equals(DECLINED_CARD) ||
               normalized.equals(PROCESSING_ERROR_CARD) ||
               normalized.equals(REQUIRES_3DS_CARD);
    }
    
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        String digitsOnly = cardNumber.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 4) {
            return "****";
        }
        return "**** **** **** " + digitsOnly.substring(digitsOnly.length() - 4);
    }
    
    private String maskName(String name) {
        if (name == null || name.length() < 2) {
            return "***";
        }
        return name.charAt(0) + "***" + name.charAt(name.length() - 1);
    }
    
    private void simulateProcessingDelay() {
        try {
            // Random delay between minDelayMs and maxDelayMs (default 500-2000ms)
            int delay = minDelayMs + random.nextInt(maxDelayMs - minDelayMs + 1);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Set delay range for testing purposes.
     */
    public void setDelayRange(int minMs, int maxMs) {
        this.minDelayMs = minMs;
        this.maxDelayMs = maxMs;
    }
    
    private String generateTraceId() {
        return "TRC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private String generatePaymentReference() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "PAY-" + timestamp + "-" + random;
    }
    
    private String generateRefundReference() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "REF-" + timestamp + "-" + random;
    }
    
    private String generateAuthCode() {
        return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    @Override
    public PaymentReceipt generateReceipt(PaymentResult result, PaymentRequest request) {
        if (result == null || request == null) {
            throw new IllegalArgumentException("PaymentResult and PaymentRequest cannot be null");
        }
        
        CardDetails card = request.getCardDetails();
        String cardBrand = card != null ? detectCardBrand(card.getCardNumber()) : "UNKNOWN";
        String maskedCard = card != null ? maskCardNumber(card.getCardNumber()) : "****";
        
        PaymentReceipt receipt = PaymentReceipt.fromPayment(result, request, cardBrand, maskedCard);
        
        log.info("[RECEIPT] Generated receipt - transactionId: {}, referenceId: {}, amount: {} {}, status: {}",
                receipt.getTransactionId(), receipt.getPaymentReferenceId(), 
                receipt.getAmount(), receipt.getCurrency(), receipt.getStatus());
        
        return receipt;
    }
}
