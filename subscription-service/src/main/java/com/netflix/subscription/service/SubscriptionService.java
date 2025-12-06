package com.netflix.subscription.service;

import com.netflix.common.event.SubscriptionEvent;
import com.netflix.subscription.entity.Subscription;
import com.netflix.subscription.entity.SubscriptionPlan;
import com.netflix.subscription.repository.SubscriptionPlanRepository;
import com.netflix.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private static final String SUBSCRIPTION_TOPIC = "subscription.events";
    private static final String IDEMPOTENCY_PREFIX = "idempotency:subscription:";

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final StringRedisTemplate redisTemplate;

    public List<SubscriptionPlan> getPlans() {
        return planRepository.findAll();
    }

    @Transactional
    public Subscription createSubscription(String userId, String planId, String idempotencyKey) {
        // Check idempotency
        String cacheKey = IDEMPOTENCY_PREFIX + idempotencyKey;
        String existingId = redisTemplate.opsForValue().get(cacheKey);
        if (existingId != null) {
            return subscriptionRepository.findById(existingId).orElseThrow();
        }

        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        Subscription subscription = Subscription.builder()
                .userId(userId)
                .planId(planId)
                .status(Subscription.SubscriptionStatus.ACTIVE)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(1))
                .build();
        subscription = subscriptionRepository.save(subscription);

        // Cache for idempotency
        redisTemplate.opsForValue().set(cacheKey, subscription.getId(), Duration.ofHours(24));

        publishEvent(subscription, plan, "CREATED");
        return subscription;
    }

    public Subscription getSubscription(String userId) {
        return subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
    }

    @Transactional
    public Subscription updateStatus(String subscriptionId, Subscription.SubscriptionStatus status) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        subscription.setStatus(status);
        return subscriptionRepository.save(subscription);
    }

    @Transactional
    public void handlePaymentWebhook(String subscriptionId, String paymentStatus) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        switch (paymentStatus) {
            case "succeeded" -> {
                subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);
                subscription.setEndDate(LocalDate.now().plusMonths(1));
            }
            case "failed" -> subscription.setStatus(Subscription.SubscriptionStatus.PAST_DUE);
            case "cancelled" -> subscription.setStatus(Subscription.SubscriptionStatus.CANCELLED);
        }
        subscriptionRepository.save(subscription);
    }

    @Scheduled(cron = "0 0 0 * * *") // Daily at midnight
    @Transactional
    public void checkExpiredSubscriptions() {
        List<Subscription> expired = subscriptionRepository
                .findByStatusAndEndDateBefore(Subscription.SubscriptionStatus.ACTIVE, LocalDate.now());

        for (Subscription sub : expired) {
            sub.setStatus(Subscription.SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(sub);
            SubscriptionPlan plan = planRepository.findById(sub.getPlanId()).orElse(null);
            publishEvent(sub, plan, "EXPIRED");
            log.info("Expired subscription: {}", sub.getId());
        }
    }

    @Transactional
    public Subscription cancelSubscription(String userId) {
        Subscription subscription = subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        if (subscription.getStatus() == Subscription.SubscriptionStatus.CANCELLED ||
                subscription.getStatus() == Subscription.SubscriptionStatus.EXPIRED) {
            throw new RuntimeException("Subscription is not active");
        }

        subscription.setStatus(Subscription.SubscriptionStatus.CANCELLED);
        subscription.setEndDate(LocalDate.now());
        subscription = subscriptionRepository.save(subscription);

        SubscriptionPlan plan = planRepository.findById(subscription.getPlanId()).orElse(null);
        publishEvent(subscription, plan, "CANCELLED");

        return subscription;
    }

    @Transactional
    public Subscription changePlan(String userId, String newPlanId) {
        Subscription subscription = subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        if (subscription.getStatus() != Subscription.SubscriptionStatus.ACTIVE) {
            throw new RuntimeException("Subscription is not active");
        }

        SubscriptionPlan newPlan = planRepository.findById(newPlanId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        subscription.setPlanId(newPlanId);
        // Logic for pro-ration or immediate change could go here.
        // For simplicity, we just update the plan and keep dates.
        subscription = subscriptionRepository.save(subscription);

        publishEvent(subscription, newPlan, "PLAN_CHANGED");

        return subscription;
    }

    private void publishEvent(Subscription sub, SubscriptionPlan plan, String eventType) {
        SubscriptionEvent event = SubscriptionEvent.builder()
                .eventType(eventType)
                .subscriptionId(sub.getId())
                .userId(sub.getUserId())
                .planId(sub.getPlanId())
                .planName(plan != null ? plan.getName() : null)
                .status(sub.getStatus().name())
                .startDate(sub.getStartDate())
                .endDate(sub.getEndDate())
                .timestamp(Instant.now())
                .build();
        kafkaTemplate.send(SUBSCRIPTION_TOPIC, sub.getUserId(), event);
    }
}
