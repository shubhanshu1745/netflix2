package com.netflix.recommendation.consumer;

import com.netflix.recommendation.service.RecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for video events
 * Updates recommendations when videos are created, updated, or viewed
 */
@Component
public class VideoEventConsumer {
    
    private static final Logger log = LoggerFactory.getLogger(VideoEventConsumer.class);
    private final RecommendationService recommendationService;
    
    public VideoEventConsumer(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }
    
    @KafkaListener(topics = "video-created", groupId = "recommendation-service")
    public void handleVideoCreated(String message) {
        log.info("Received video-created event: {}", message);
        try {
            recommendationService.updateRecommendationsForNewVideo(message);
        } catch (Exception e) {
            log.error("Error processing video-created event", e);
        }
    }
    
    @KafkaListener(topics = "video-viewed", groupId = "recommendation-service")
    public void handleVideoViewed(String message) {
        log.info("Received video-viewed event: {}", message);
        try {
            recommendationService.updateUserRecommendations(message);
        } catch (Exception e) {
            log.error("Error processing video-viewed event", e);
        }
    }
    
    @KafkaListener(topics = "video-rated", groupId = "recommendation-service")
    public void handleVideoRated(String message) {
        log.info("Received video-rated event: {}", message);
        try {
            recommendationService.updateTrendingVideos(message);
        } catch (Exception e) {
            log.error("Error processing video-rated event", e);
        }
    }
}
