package com.netflix.notification.service;

import com.netflix.common.event.NotificationEvent;
import com.netflix.notification.entity.Notification;
import com.netflix.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final PushSender pushSender;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @KafkaListener(topics = "notification.events", groupId = "notification-service-group")
    public void handleNotificationEvent(NotificationEvent event) {
        log.info("Received notification event for user: {}", event.getUserId());

        // Save in-app notification
        Notification notification = Notification.builder()
                .userId(event.getUserId())
                .type(event.getType())
                .title(event.getTitle())
                .message(event.getMessage())
                .build();
        notificationRepository.save(notification);

        // Route to channels
        if (event.getChannels() != null) {
            for (String channel : event.getChannels()) {
                switch (channel) {
                    case "EMAIL" -> sendEmail(event);
                    case "PUSH" -> sendPush(event);
                    case "IN_APP" -> log.debug("In-app notification saved");
                }
            }
        }
    }

    public void sendWelcomeNotification(String message) {
        try {
            com.netflix.common.event.SubscriptionEvent event = objectMapper.readValue(message,
                    com.netflix.common.event.SubscriptionEvent.class);
            String title = "Welcome to Netflix!";
            String body = "Your subscription to " + event.getPlanName() + " has started.";

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .userId(event.getUserId())
                    .type("WELCOME")
                    .title(title)
                    .message(body)
                    .channels(new String[] { "EMAIL", "IN_APP" })
                    .build();

            handleNotificationEvent(notificationEvent);
        } catch (Exception e) {
            log.error("Error sending welcome notification", e);
        }
    }

    public void sendCancellationNotification(String message) {
        try {
            com.netflix.common.event.SubscriptionEvent event = objectMapper.readValue(message,
                    com.netflix.common.event.SubscriptionEvent.class);
            String title = "Subscription Cancelled";
            String body = "Your subscription has been cancelled. We're sorry to see you go.";

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .userId(event.getUserId())
                    .type("CANCELLATION")
                    .title(title)
                    .message(body)
                    .channels(new String[] { "EMAIL", "IN_APP" })
                    .build();

            handleNotificationEvent(notificationEvent);
        } catch (Exception e) {
            log.error("Error sending cancellation notification", e);
        }
    }

    public void sendRenewalNotification(String message) {
        try {
            com.netflix.common.event.SubscriptionEvent event = objectMapper.readValue(message,
                    com.netflix.common.event.SubscriptionEvent.class);
            String title = "Subscription Renewed";
            String body = "Your subscription has been renewed for another period.";

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .userId(event.getUserId())
                    .type("RENEWAL")
                    .title(title)
                    .message(body)
                    .channels(new String[] { "EMAIL", "IN_APP" })
                    .build();

            handleNotificationEvent(notificationEvent);
        } catch (Exception e) {
            log.error("Error sending renewal notification", e);
        }
    }

    public void sendPaymentFailedNotification(String message) {
        try {
            com.netflix.common.event.SubscriptionEvent event = objectMapper.readValue(message,
                    com.netflix.common.event.SubscriptionEvent.class);
            String title = "Payment Failed";
            String body = "We were unable to process your payment. Please update your payment method.";

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .userId(event.getUserId())
                    .type("PAYMENT_FAILED")
                    .title(title)
                    .message(body)
                    .channels(new String[] { "EMAIL", "PUSH", "IN_APP" })
                    .build();

            handleNotificationEvent(notificationEvent);
        } catch (Exception e) {
            log.error("Error sending payment failed notification", e);
        }
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    private void sendEmail(NotificationEvent event) {
        emailService.send(event.getUserId(), event.getTitle(), event.getMessage());
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    private void sendPush(NotificationEvent event) {
        pushSender.send(event.getUserId(), event.getTitle(), event.getMessage());
    }

    public Page<Notification> getNotifications(String userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public Notification markAsRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }
}
