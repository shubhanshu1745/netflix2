package com.netflix.analytics.consumer;

import com.netflix.analytics.service.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for viewing events
 * Processes viewing data for analytics
 */
@Component
public class ViewingEventConsumer {
    
    private static final Logger log = LoggerFactory.getLogger(ViewingEventConsumer.class);
    private final AnalyticsService analyticsService;
    
    public ViewingEventConsumer(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }
    
    @KafkaListener(topics = "video-started", groupId = "analytics-service")
    public void handleVideoStarted(String message) {
        log.info("Received video-started event: {}", message);
        try {
            analyticsService.recordViewStart(message);
        } catch (Exception e) {
            log.error("Error processing video-started event", e);
        }
    }
    
    @KafkaListener(topics = "video-progress", groupId = "analytics-service")
    public void handleVideoProgress(String message) {
        log.debug("Received video-progress event: {}", message);
        try {
            analyticsService.updateViewProgress(message);
        } catch (Exception e) {
            log.error("Error processing video-progress event", e);
        }
    }
    
    @KafkaListener(topics = "video-completed", groupId = "analytics-service")
    public void handleVideoCompleted(String message) {
        log.info("Received video-completed event: {}", message);
        try {
            analyticsService.recordViewCompletion(message);
        } catch (Exception e) {
            log.error("Error processing video-completed event", e);
        }
    }
    
    @KafkaListener(topics = "video-paused", groupId = "analytics-service")
    public void handleVideoPaused(String message) {
        log.debug("Received video-paused event: {}", message);
        try {
            analyticsService.recordPauseEvent(message);
        } catch (Exception e) {
            log.error("Error processing video-paused event", e);
        }
    }
}
