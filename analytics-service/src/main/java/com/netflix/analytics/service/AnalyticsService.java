package com.netflix.analytics.service;

import com.netflix.analytics.dto.AnalyticsDto;
import com.netflix.analytics.entity.ViewingEventEntity;
import com.netflix.analytics.repository.ViewingEventRepository;
import com.netflix.common.event.ViewingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final ViewingEventRepository eventRepository;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @KafkaListener(topics = "viewing.events", groupId = "analytics-service-group")
    public void handleViewingEvent(ViewingEvent event) {
        processEvent(event);
    }

    public void recordViewStart(String message) {
        try {
            ViewingEvent event = objectMapper.readValue(message, ViewingEvent.class);
            event.setEventType("START");
            processEvent(event);
        } catch (Exception e) {
            log.error("Error parsing view start event", e);
            throw new RuntimeException("Error parsing view start event", e);
        }
    }

    public void updateViewProgress(String message) {
        try {
            ViewingEvent event = objectMapper.readValue(message, ViewingEvent.class);
            event.setEventType("PROGRESS");
            processEvent(event);
        } catch (Exception e) {
            log.error("Error parsing view progress event", e);
            throw new RuntimeException("Error parsing view progress event", e);
        }
    }

    public void recordViewCompletion(String message) {
        try {
            ViewingEvent event = objectMapper.readValue(message, ViewingEvent.class);
            event.setEventType("COMPLETE");
            processEvent(event);
        } catch (Exception e) {
            log.error("Error parsing view completion event", e);
            throw new RuntimeException("Error parsing view completion event", e);
        }
    }

    public void recordPauseEvent(String message) {
        try {
            ViewingEvent event = objectMapper.readValue(message, ViewingEvent.class);
            event.setEventType("PAUSE");
            processEvent(event);
        } catch (Exception e) {
            log.error("Error parsing pause event", e);
            throw new RuntimeException("Error parsing pause event", e);
        }
    }

    private void processEvent(ViewingEvent event) {
        String messageId = event.getUserId() + ":" + event.getVideoId() + ":" + event.getTimestamp();

        // Idempotency check
        if (eventRepository.findByMessageId(messageId).isPresent()) {
            log.debug("Duplicate event ignored: {}", messageId);
            return;
        }

        ViewingEventEntity entity = ViewingEventEntity.builder()
                .userId(event.getUserId())
                .videoId(event.getVideoId())
                .eventType(event.getEventType())
                .duration(event.getDuration())
                .position(event.getPosition())
                .timestamp(event.getTimestamp())
                .messageId(messageId)
                .build();
        eventRepository.save(entity);
        log.debug("Saved viewing event: {}", messageId);
    }

    public AnalyticsDto.VideoAnalytics getVideoAnalytics(String videoId) {
        List<ViewingEventEntity> events = eventRepository.findByVideoId(videoId);
        long viewCount = events.stream().filter(e -> "START".equals(e.getEventType())).count();
        long uniqueViewers = eventRepository.countUniqueViewersByVideoId(videoId);
        Double avgWatchTime = eventRepository.getAverageWatchTimeByVideoId(videoId);

        // Calculate peak hours
        Map<Integer, Long> peakHours = events.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getTimestamp().atZone(java.time.ZoneId.systemDefault()).getHour(),
                        Collectors.counting()));

        return AnalyticsDto.VideoAnalytics.builder()
                .videoId(videoId)
                .viewCount(viewCount)
                .uniqueViewers(uniqueViewers)
                .averageWatchTime(avgWatchTime)
                .peakHours(peakHours)
                .build();
    }

    public AnalyticsDto.UserAnalytics getUserAnalytics(String userId) {
        List<ViewingEventEntity> events = eventRepository.findByUserId(userId);
        Long totalWatchTime = eventRepository.getTotalWatchTimeByUserId(userId);

        // Calculate viewing patterns by day of week
        Map<String, Long> patterns = events.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getTimestamp().atZone(java.time.ZoneId.systemDefault()).getDayOfWeek().name(),
                        Collectors.counting()));

        return AnalyticsDto.UserAnalytics.builder()
                .userId(userId)
                .totalWatchTime(totalWatchTime != null ? totalWatchTime : 0)
                .viewingPatterns(patterns)
                .favoriteGenres(List.of()) // Would need video catalog integration
                .build();
    }
}
