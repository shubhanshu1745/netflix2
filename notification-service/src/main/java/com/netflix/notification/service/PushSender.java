package com.netflix.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Mock push notification sender for learning purposes.
 * In production, would use FCM or APNs.
 */
@Component
@Slf4j
public class PushSender {

    public void send(String userId, String title, String message) {
        // Mock implementation
        log.info("Sending push to user {}: {} - {}", userId, title, message);
    }
}
