package com.netflix.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Event published to trigger notifications.
 * Consumed by notification service for email, push, and in-app delivery.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationEvent {
    
    private String notificationId;
    private String userId;
    
    /**
     * Type of notification: NEW_CONTENT, SUBSCRIPTION_UPDATE, RECOMMENDATION, SYSTEM
     */
    private String type;
    
    /**
     * Channels to deliver: EMAIL, PUSH, IN_APP
     */
    private String[] channels;
    
    private String title;
    private String message;
    private Map<String, Object> metadata;
    private Instant timestamp;
}
