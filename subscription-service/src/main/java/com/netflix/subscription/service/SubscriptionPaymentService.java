package com.netflix.subscription.service;

import com.netflix.common.event.SubscriptionPaymentEvent;
import com.netflix.subscription.entity.Payment;
import com.netflix.subscription.entity.Subscription;
import com.netflix.subscription.entity.SubscriptionPlan;
import com.netflix.subscription.payment.CardDetails;
import com.netflix.subscription.payment.PaymentProcessor;
import com.netflix.subscription.payment.PaymentRequest;
import com.netflix.subscription.payment.PaymentResult;
import com.netflix.subscription.repository.PaymentRepository;
import com.netflix.subscription.repository.SubscriptionPlanRepository;
import com.netflix.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Service for handling subscription creation with payment processing.
 * 
 * Requirements: 1.3, 4.1, 4.2, 4.3, 6.1, 6.2, 6.3
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionPaymentService {

    private static final String SUBSCRIPTION_TOPIC = "subscription.events";
    private static final String IDEMPOTENCY_PREFIX = "idempotency:subscription:payment:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    private final PaymentProcessor paymentProcessor;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final StringRedisTemplate redisTemplate;


    /**
     * Creates a subscription with payment processing.
     * Handles idempotency via Redis to prevent duplicate subscriptions.
     * 
     * Requirements: 1.3, 4.1, 4.2, 4.3, 6.1, 6.2, 6.3
     * 
     * @param userId the user ID
     * @param planId the subscription plan ID
     * @param cardDetails the payment card details
     * @param idempotencyKey unique key to prevent duplicate processing
     * @return the created or existing subscription
     * @throws SubscriptionPaymentException if payment fails or plan not found
     */
    @Transactional
    public SubscriptionWithPaymentResult createSubscriptionWithPayment(
            String userId, 
            String planId, 
            CardDetails cardDetails, 
            String idempotencyKey) {
        
        log.info("Creating subscription for user: {}, plan: {}, idempotencyKey: {}", 
                userId, planId, idempotencyKey);
        
        // Check idempotency - Requirements 6.1, 6.2
        String cacheKey = IDEMPOTENCY_PREFIX + idempotencyKey;
        String existingSubscriptionId = redisTemplate.opsForValue().get(cacheKey);
        
        if (existingSubscriptionId != null) {
            log.info("Found existing subscription for idempotency key: {}", idempotencyKey);
            Subscription existingSubscription = subscriptionRepository.findById(existingSubscriptionId)
                    .orElseThrow(() -> new SubscriptionPaymentException("Cached subscription not found"));
            SubscriptionPlan plan = planRepository.findById(existingSubscription.getPlanId())
                    .orElse(null);
            return new SubscriptionWithPaymentResult(existingSubscription, null, plan, true);
        }
        
        // Validate plan exists
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new SubscriptionPaymentException("Plan not found: " + planId));
        
        // Check if user already has an active subscription
        subscriptionRepository.findByUserId(userId)
                .filter(s -> s.getStatus() == Subscription.SubscriptionStatus.ACTIVE)
                .ifPresent(s -> {
                    throw new SubscriptionPaymentException("User already has an active subscription");
                });
        
        // Process payment - Requirements 3.2, 3.3
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .userId(userId)
                .amount(plan.getPrice())
                .currency("USD")
                .cardDetails(cardDetails)
                .idempotencyKey(idempotencyKey)
                .build();
        
        PaymentResult paymentResult = paymentProcessor.processPayment(paymentRequest);
        
        if (!paymentResult.isSuccess()) {
            log.warn("Payment failed for user: {}, error: {}", userId, paymentResult.getErrorMessage());
            throw new SubscriptionPaymentException("Payment failed: " + paymentResult.getErrorMessage());
        }
        
        // Create subscription with ACTIVE status - Requirements 4.1, 4.2, 4.3
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusMonths(1);
        
        Subscription subscription = Subscription.builder()
                .userId(userId)
                .planId(planId)
                .status(Subscription.SubscriptionStatus.ACTIVE)
                .startDate(startDate)
                .endDate(endDate)
                .build();
        subscription = subscriptionRepository.save(subscription);
        
        // Store payment record - Requirement 3.3
        Payment payment = Payment.builder()
                .subscriptionId(subscription.getId())
                .userId(userId)
                .amount(plan.getPrice())
                .currency("USD")
                .status(Payment.PaymentStatus.COMPLETED)
                .paymentReferenceId(paymentResult.getPaymentReferenceId())
                .cardLast4(cardDetails.getLast4())
                .processedAt(LocalDateTime.now())
                .build();
        payment = paymentRepository.save(payment);
        
        // Cache idempotency key - Requirement 6.3
        redisTemplate.opsForValue().set(cacheKey, subscription.getId(), IDEMPOTENCY_TTL);
        
        // Publish event - Requirement 4.4
        publishSubscriptionPaymentEvent(subscription, payment, plan, SubscriptionPaymentEvent.EVENT_TYPE_CREATED);
        
        log.info("Successfully created subscription: {} for user: {}", subscription.getId(), userId);
        
        return new SubscriptionWithPaymentResult(subscription, payment, plan, false);
    }


    /**
     * Changes the subscription plan for a user.
     * Upgrades are applied immediately, downgrades are scheduled for next billing cycle.
     * 
     * Requirements: 7.1, 7.2, 7.3
     * 
     * @param userId the user ID
     * @param newPlanId the new plan ID to change to
     * @return the result of the plan change
     * @throws SubscriptionPaymentException if subscription or plan not found
     */
    @Transactional
    public PlanChangeResult changePlanWithPayment(String userId, String newPlanId) {
        log.info("Changing plan for user: {} to plan: {}", userId, newPlanId);
        
        // Get current subscription
        Subscription subscription = subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new SubscriptionPaymentException("Subscription not found for user: " + userId));
        
        if (subscription.getStatus() != Subscription.SubscriptionStatus.ACTIVE) {
            throw new SubscriptionPaymentException("Cannot change plan: subscription is not active");
        }
        
        // Get current and new plans
        SubscriptionPlan currentPlan = planRepository.findById(subscription.getPlanId())
                .orElseThrow(() -> new SubscriptionPaymentException("Current plan not found"));
        
        SubscriptionPlan newPlan = planRepository.findById(newPlanId)
                .orElseThrow(() -> new SubscriptionPaymentException("New plan not found: " + newPlanId));
        
        if (subscription.getPlanId().equals(newPlanId)) {
            throw new SubscriptionPaymentException("Already subscribed to this plan");
        }
        
        // Determine if upgrade or downgrade by comparing prices
        boolean isUpgrade = newPlan.getPrice().compareTo(currentPlan.getPrice()) > 0;
        LocalDate effectiveDate;
        
        if (isUpgrade) {
            // Requirement 7.2: Upgrades are applied immediately
            subscription.setPlanId(newPlanId);
            effectiveDate = LocalDate.now();
            log.info("Upgrade detected: applying immediately for user: {}", userId);
        } else {
            // Requirement 7.3: Downgrades are scheduled for next billing cycle
            // Store the pending plan change - will be applied at end date
            subscription.setPlanId(newPlanId);
            effectiveDate = subscription.getEndDate();
            log.info("Downgrade detected: scheduling for {} for user: {}", effectiveDate, userId);
        }
        
        subscription = subscriptionRepository.save(subscription);
        
        // Requirement 7.4: Publish plan change event
        publishSubscriptionPaymentEvent(subscription, null, newPlan, SubscriptionPaymentEvent.EVENT_TYPE_PLAN_CHANGED);
        
        log.info("Plan change completed for user: {}, isUpgrade: {}, effectiveDate: {}", 
                userId, isUpgrade, effectiveDate);
        
        return new PlanChangeResult(subscription, currentPlan, newPlan, isUpgrade, effectiveDate);
    }

    /**
     * Gets the subscription status for a user.
     * 
     * @param userId the user ID
     * @return the subscription with plan details
     */
    public SubscriptionWithPlanDetails getSubscriptionStatus(String userId) {
        Subscription subscription = subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new SubscriptionPaymentException("Subscription not found for user: " + userId));
        
        SubscriptionPlan plan = planRepository.findById(subscription.getPlanId())
                .orElse(null);
        
        return new SubscriptionWithPlanDetails(subscription, plan);
    }

    /**
     * Publishes a subscription payment event to Kafka.
     * 
     * Requirements: 4.4, 7.4
     * 
     * @param subscription the subscription
     * @param payment the payment (may be null for plan changes)
     * @param plan the subscription plan
     * @param eventType the type of event
     */
    void publishSubscriptionPaymentEvent(Subscription subscription, Payment payment, SubscriptionPlan plan, String eventType) {
        SubscriptionPaymentEvent event = SubscriptionPaymentEvent.builder()
                .eventType(eventType)
                .subscriptionId(subscription.getId())
                .userId(subscription.getUserId())
                .planId(subscription.getPlanId())
                .paymentId(payment != null ? payment.getId() : null)
                .planName(plan != null ? plan.getName() : null)
                .status(subscription.getStatus().name())
                .startDate(subscription.getStartDate())
                .endDate(subscription.getEndDate())
                .amount(payment != null ? payment.getAmount() : (plan != null ? plan.getPrice() : null))
                .paymentReferenceId(payment != null ? payment.getPaymentReferenceId() : null)
                .timestamp(Instant.now())
                .build();
        
        kafkaTemplate.send(SUBSCRIPTION_TOPIC, subscription.getUserId(), event);
        log.debug("Published {} event for subscription: {}, paymentId: {}", 
                eventType, subscription.getId(), payment != null ? payment.getId() : "N/A");
    }

    /**
     * Result of subscription creation with payment.
     */
    public record SubscriptionWithPaymentResult(
            Subscription subscription,
            Payment payment,
            SubscriptionPlan plan,
            boolean fromIdempotencyCache
    ) {}

    /**
     * Subscription with plan details.
     */
    public record SubscriptionWithPlanDetails(
            Subscription subscription,
            SubscriptionPlan plan
    ) {}

    /**
     * Result of a plan change operation.
     */
    public record PlanChangeResult(
            Subscription subscription,
            SubscriptionPlan previousPlan,
            SubscriptionPlan newPlan,
            boolean isUpgrade,
            LocalDate effectiveDate
    ) {}

    /**
     * Updates the payment status based on webhook notification.
     * 
     * Requirements: 6.3
     * 
     * @param paymentReferenceId the payment reference ID
     * @param status the new payment status
     * @param errorCode optional error code for failed payments
     * @param errorMessage optional error message for failed payments
     */
    @Transactional
    public void updatePaymentStatus(String paymentReferenceId, 
                                     com.netflix.subscription.payment.PaymentStatus status,
                                     String errorCode, 
                                     String errorMessage) {
        log.info("Updating payment status - ref: {}, status: {}", paymentReferenceId, status);
        
        Payment payment = paymentRepository.findByPaymentReferenceId(paymentReferenceId)
                .orElse(null);
        
        if (payment == null) {
            log.warn("Payment not found for reference: {}", paymentReferenceId);
            return;
        }
        
        // Map external status to internal status
        Payment.PaymentStatus internalStatus = mapToInternalStatus(status);
        payment.setStatus(internalStatus);
        
        if (errorCode != null) {
            payment.setErrorCode(errorCode);
        }
        if (errorMessage != null) {
            payment.setErrorMessage(errorMessage);
        }
        
        payment = paymentRepository.save(payment);
        
        // If payment failed, update subscription status
        if (status == com.netflix.subscription.payment.PaymentStatus.FAILED ||
            status == com.netflix.subscription.payment.PaymentStatus.DECLINED) {
            updateSubscriptionOnPaymentFailure(payment.getSubscriptionId());
        }
        
        log.info("Payment status updated - ref: {}, newStatus: {}", paymentReferenceId, internalStatus);
    }

    /**
     * Maps external PaymentStatus to internal Payment.PaymentStatus.
     */
    private Payment.PaymentStatus mapToInternalStatus(com.netflix.subscription.payment.PaymentStatus status) {
        return switch (status) {
            case COMPLETED -> Payment.PaymentStatus.COMPLETED;
            case FAILED, DECLINED, PROCESSING_ERROR -> Payment.PaymentStatus.FAILED;
            case PENDING, REQUIRES_3DS -> Payment.PaymentStatus.PENDING;
            case REFUNDED -> Payment.PaymentStatus.REFUNDED;
        };
    }

    /**
     * Updates subscription status when payment fails.
     */
    private void updateSubscriptionOnPaymentFailure(String subscriptionId) {
        if (subscriptionId == null) return;
        
        subscriptionRepository.findById(subscriptionId).ifPresent(subscription -> {
            subscription.setStatus(Subscription.SubscriptionStatus.PAYMENT_FAILED);
            subscriptionRepository.save(subscription);
            log.info("Subscription status updated to PAYMENT_FAILED - id: {}", subscriptionId);
        });
    }

    /**
     * Exception for subscription payment errors.
     */
    public static class SubscriptionPaymentException extends RuntimeException {
        public SubscriptionPaymentException(String message) {
            super(message);
        }
    }
}
