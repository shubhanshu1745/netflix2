package com.netflix.subscription.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.subscription.dto.CreateSubscriptionWithPaymentRequest;
import com.netflix.subscription.dto.SubscriptionStatusResponse;
import com.netflix.subscription.dto.SubscriptionWithPaymentResponse;
import com.netflix.subscription.entity.Payment;
import com.netflix.subscription.entity.Subscription;
import com.netflix.subscription.entity.SubscriptionPlan;
import com.netflix.subscription.repository.PaymentRepository;
import com.netflix.subscription.service.SubscriptionPaymentService;
import com.netflix.subscription.service.SubscriptionPaymentService.SubscriptionWithPaymentResult;
import com.netflix.subscription.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for subscription management.
 * 
 * Requirements: 7.2
 */
@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@Slf4j
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionPaymentService subscriptionPaymentService;
    private final PaymentRepository paymentRepository;

    @GetMapping("/plans")
    public ApiResponse<List<SubscriptionPlan>> getPlans() {
        log.info("GET /api/v1/subscriptions/plans - Fetching available subscription plans");
        List<SubscriptionPlan> plans = subscriptionService.getPlans();
        log.debug("Retrieved {} subscription plans", plans.size());
        return ApiResponse.success(plans, "Plans retrieved");
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SubscriptionWithPaymentResponse> checkout(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreateSubscriptionWithPaymentRequest request) {
        
        log.info("POST /api/v1/subscriptions/checkout - userId: {}, planId: {}, idempotencyKey: {}", 
                userId, request.planId(), idempotencyKey);
        
        SubscriptionWithPaymentResult result = subscriptionPaymentService.createSubscriptionWithPayment(
                userId,
                request.planId(),
                request.cardDetails().toCardDetails(),
                idempotencyKey
        );
        
        if (result.fromIdempotencyCache()) {
            log.info("Checkout completed - returning cached subscription for userId: {}, subscriptionId: {}", 
                    userId, result.subscription().getId());
        } else {
            log.info("Checkout completed - new subscription created for userId: {}, subscriptionId: {}, paymentRef: {}", 
                    userId, result.subscription().getId(), 
                    result.payment() != null ? result.payment().getPaymentReferenceId() : "N/A");
        }
        
        return ApiResponse.success(
                SubscriptionWithPaymentResponse.from(result),
                result.fromIdempotencyCache() ? "Existing subscription returned" : "Subscription created successfully"
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Subscription> createSubscription(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody Map<String, String> request) {
        
        String planId = request.get("planId");
        log.info("POST /api/v1/subscriptions - userId: {}, planId: {}, idempotencyKey: {}", 
                userId, planId, idempotencyKey);
        
        Subscription subscription = subscriptionService.createSubscription(userId, planId, idempotencyKey);
        log.info("Subscription created - userId: {}, subscriptionId: {}, status: {}", 
                userId, subscription.getId(), subscription.getStatus());
        
        return ApiResponse.success(subscription, "Subscription created");
    }

    @GetMapping("/{userId}")
    public ApiResponse<Subscription> getSubscription(@PathVariable String userId) {
        log.info("GET /api/v1/subscriptions/{} - Fetching subscription", userId);
        Subscription subscription = subscriptionService.getSubscription(userId);
        log.debug("Subscription found for userId: {}, status: {}, planId: {}", 
                userId, subscription.getStatus(), subscription.getPlanId());
        return ApiResponse.success(subscription, "Subscription found");
    }

    @GetMapping("/status")
    public ApiResponse<SubscriptionStatusResponse> getSubscriptionStatus(
            @RequestHeader("X-User-Id") String userId) {
        
        log.info("GET /api/v1/subscriptions/status - userId: {}", userId);
        
        var details = subscriptionPaymentService.getSubscriptionStatus(userId);
        log.debug("Subscription status for userId: {} - isActive: {}, planName: {}", 
                userId, details.subscription().getStatus(), 
                details.plan() != null ? details.plan().getName() : "N/A");
        
        return ApiResponse.success(
                SubscriptionStatusResponse.from(details),
                "Subscription status retrieved"
        );
    }

    @PostMapping("/webhook")
    public ApiResponse<String> handleWebhook(@RequestBody Map<String, String> payload) {
        String subscriptionId = payload.get("subscriptionId");
        String status = payload.get("status");
        
        log.info("POST /api/v1/subscriptions/webhook - subscriptionId: {}, status: {}", subscriptionId, status);
        subscriptionService.handlePaymentWebhook(subscriptionId, status);
        log.info("Webhook processed successfully for subscriptionId: {}", subscriptionId);
        
        return ApiResponse.success("Webhook processed", "OK");
    }

    @DeleteMapping("/{userId}")
    public ApiResponse<Subscription> cancelSubscription(@PathVariable String userId) {
        log.info("DELETE /api/v1/subscriptions/{} - Cancelling subscription", userId);
        Subscription subscription = subscriptionService.cancelSubscription(userId);
        log.info("Subscription cancelled for userId: {}, subscriptionId: {}", userId, subscription.getId());
        return ApiResponse.success(subscription, "Subscription cancelled");
    }

    @PutMapping("/{userId}/plan")
    public ApiResponse<Subscription> changePlan(@PathVariable String userId, @RequestBody Map<String, String> request) {
        String newPlanId = request.get("planId");
        log.info("PUT /api/v1/subscriptions/{}/plan - Changing to planId: {}", userId, newPlanId);
        Subscription subscription = subscriptionService.changePlan(userId, newPlanId);
        log.info("Plan changed for userId: {}, new planId: {}", userId, subscription.getPlanId());
        return ApiResponse.success(subscription, "Plan changed");
    }

    /**
     * Get payment history for a user.
     * GET /api/v1/subscriptions/users/{userId}/payment-history
     * 
     * Requirements: 7.2
     */
    @GetMapping("/users/{userId}/payment-history")
    public ApiResponse<List<Payment>> getPaymentHistory(@PathVariable String userId) {
        log.info("GET /api/v1/subscriptions/users/{}/payment-history - Fetching payment history", userId);
        List<Payment> payments = paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        log.debug("Found {} payments for userId: {}", payments.size(), userId);
        return ApiResponse.success(payments, "Payment history retrieved");
    }

    /**
     * Get payment history for the authenticated user.
     * GET /api/v1/subscriptions/payment-history
     * 
     * Requirements: 7.2
     */
    @GetMapping("/payment-history")
    public ApiResponse<List<Payment>> getMyPaymentHistory(@RequestHeader("X-User-Id") String userId) {
        log.info("GET /api/v1/subscriptions/payment-history - Fetching payment history for userId: {}", userId);
        List<Payment> payments = paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        log.debug("Found {} payments for userId: {}", payments.size(), userId);
        return ApiResponse.success(payments, "Payment history retrieved");
    }
}
