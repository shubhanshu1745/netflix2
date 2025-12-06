package com.netflix.subscription.controller;

import com.netflix.subscription.payment.PaymentStatus;
import com.netflix.subscription.payment.PaymentWebhookPayload;
import com.netflix.subscription.service.SubscriptionPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for handling payment webhook notifications.
 * Receives async payment confirmations from payment gateways.
 * 
 * Requirements: 6.2, 6.3
 */
@RestController
@RequestMapping("/api/v1/subscriptions/webhooks")
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookController {

    private final SubscriptionPaymentService paymentService;

    /**
     * Receive payment webhook notification.
     * POST /api/v1/subscriptions/webhooks/payment
     */
    @PostMapping("/payment")
    public ResponseEntity<Map<String, Object>> handlePaymentWebhook(
            @RequestBody PaymentWebhookPayload payload,
            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature) {
        
        log.info("[WEBHOOK] Received payment webhook - webhookId: {}, eventType: {}, paymentRef: {}",
                payload.getWebhookId(), payload.getEventType(), payload.getPaymentReferenceId());
        
        // Verify signature (dummy verification)
        if (!payload.verifySignature("dummy-secret-key")) {
            log.warn("[WEBHOOK] Invalid signature for webhook: {}", payload.getWebhookId());
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Invalid webhook signature"
            ));
        }
        
        try {
            // Process the webhook based on event type
            processWebhookEvent(payload);
            
            log.info("[WEBHOOK] Successfully processed webhook - webhookId: {}", payload.getWebhookId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "webhookId", payload.getWebhookId(),
                    "message", "Webhook processed successfully"
            ));
        } catch (Exception e) {
            log.error("[WEBHOOK] Failed to process webhook - webhookId: {}, error: {}", 
                    payload.getWebhookId(), e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "Failed to process webhook: " + e.getMessage()
            ));
        }
    }

    /**
     * Process webhook event and update payment status.
     */
    private void processWebhookEvent(PaymentWebhookPayload payload) {
        String eventType = payload.getEventType();
        
        switch (eventType) {
            case PaymentWebhookPayload.EVENT_PAYMENT_COMPLETED:
                log.info("[WEBHOOK] Processing payment completed - ref: {}", payload.getPaymentReferenceId());
                paymentService.updatePaymentStatus(
                        payload.getPaymentReferenceId(), 
                        PaymentStatus.COMPLETED,
                        null, null);
                break;
                
            case PaymentWebhookPayload.EVENT_PAYMENT_FAILED:
                log.info("[WEBHOOK] Processing payment failed - ref: {}, error: {}", 
                        payload.getPaymentReferenceId(), payload.getErrorCode());
                paymentService.updatePaymentStatus(
                        payload.getPaymentReferenceId(), 
                        PaymentStatus.FAILED,
                        payload.getErrorCode(), 
                        payload.getErrorMessage());
                break;
                
            case PaymentWebhookPayload.EVENT_3DS_COMPLETED:
                log.info("[WEBHOOK] Processing 3DS completed - ref: {}", payload.getPaymentReferenceId());
                paymentService.updatePaymentStatus(
                        payload.getPaymentReferenceId(), 
                        PaymentStatus.COMPLETED,
                        null, null);
                break;
                
            case PaymentWebhookPayload.EVENT_3DS_FAILED:
                log.info("[WEBHOOK] Processing 3DS failed - ref: {}", payload.getPaymentReferenceId());
                paymentService.updatePaymentStatus(
                        payload.getPaymentReferenceId(), 
                        PaymentStatus.FAILED,
                        "3DS_FAILED", 
                        "3D Secure authentication failed");
                break;
                
            case PaymentWebhookPayload.EVENT_PAYMENT_REFUNDED:
                log.info("[WEBHOOK] Processing refund completed - ref: {}", payload.getPaymentReferenceId());
                paymentService.updatePaymentStatus(
                        payload.getPaymentReferenceId(), 
                        PaymentStatus.REFUNDED,
                        null, null);
                break;
                
            default:
                log.warn("[WEBHOOK] Unknown event type: {}", eventType);
        }
    }

    /**
     * Health check endpoint for webhook receiver.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "service", "payment-webhook-receiver"
        ));
    }
}
