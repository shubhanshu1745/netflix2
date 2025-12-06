package com.netflix.notification.consumer;

import com.netflix.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for subscription events
 * Sends notifications for subscription changes
 */
@Component
public class SubscriptionEventConsumer {
    
    private static final Logger log = LoggerFactory.getLogger(SubscriptionEventConsumer.class);
    private final NotificationService notificationService;
    
    public SubscriptionEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
    
    @KafkaListener(topics = "subscription-created", groupId = "notification-service")
    public void handleSubscriptionCreated(String message) {
        log.info("Received subscription-created event: {}", message);
        try {
            notificationService.sendWelcomeNotification(message);
        } catch (Exception e) {
            log.error("Error processing subscription-created event", e);
        }
    }
    
    @KafkaListener(topics = "subscription-cancelled", groupId = "notification-service")
    public void handleSubscriptionCancelled(String message) {
        log.info("Received subscription-cancelled event: {}", message);
        try {
            notificationService.sendCancellationNotification(message);
        } catch (Exception e) {
            log.error("Error processing subscription-cancelled event", e);
        }
    }
    
    @KafkaListener(topics = "subscription-renewed", groupId = "notification-service")
    public void handleSubscriptionRenewed(String message) {
        log.info("Received subscription-renewed event: {}", message);
        try {
            notificationService.sendRenewalNotification(message);
        } catch (Exception e) {
            log.error("Error processing subscription-renewed event", e);
        }
    }
    
    @KafkaListener(topics = "payment-failed", groupId = "notification-service")
    public void handlePaymentFailed(String message) {
        log.info("Received payment-failed event: {}", message);
        try {
            notificationService.sendPaymentFailedNotification(message);
        } catch (Exception e) {
            log.error("Error processing payment-failed event", e);
        }
    }
}
