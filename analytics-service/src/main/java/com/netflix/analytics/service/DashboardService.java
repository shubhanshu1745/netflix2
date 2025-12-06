package com.netflix.analytics.service;

import com.netflix.analytics.dto.AnalyticsDto;
import com.netflix.analytics.entity.ViewingEventEntity;
import com.netflix.analytics.repository.ViewingEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Dashboard Service for analytics aggregations
 * Provides platform overview, top content, user engagement, and time-series metrics
 * 
 * Requirements: 9.1, 9.2, 9.3, 9.4, 9.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final ViewingEventRepository eventRepository;

    /**
     * Get platform overview metrics (Requirements: 9.1, 9.2)
     */
    public AnalyticsDto.PlatformOverview getPlatformOverview(LocalDate startDate, LocalDate endDate) {
        log.info("Generating platform overview for {} to {}", startDate, endDate);
        
        Instant startInstant = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endInstant = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        
        List<ViewingEventEntity> events = eventRepository.findByTimestampBetween(startInstant, endInstant);
        
        // Total views (START events)
        long totalViews = events.stream()
            .filter(e -> "START".equals(e.getEventType()))
            .count();
        
        // Unique viewers
        long uniqueViewers = events.stream()
            .map(ViewingEventEntity::getUserId)
            .distinct()
            .count();
        
        // Average watch time (from COMPLETE events with duration)
        Double avgWatchTime = events.stream()
            .filter(e -> e.getDuration() != null && e.getDuration() > 0)
            .mapToLong(ViewingEventEntity::getDuration)
            .average()
            .orElse(0.0);
        
        // Total watch time
        long totalWatchTime = events.stream()
            .filter(e -> e.getDuration() != null)
            .mapToLong(ViewingEventEntity::getDuration)
            .sum();
        
        return AnalyticsDto.PlatformOverview.builder()
            .totalViews(totalViews)
            .uniqueViewers(uniqueViewers)
            .averageWatchTime(avgWatchTime)
            .totalWatchTimeHours(totalWatchTime / 3600.0)
            .startDate(startDate)
            .endDate(endDate)
            .build();
    }


    /**
     * Get top content by views (Requirements: 9.2, 9.4)
     */
    public List<AnalyticsDto.TopContent> getTopContent(LocalDate startDate, LocalDate endDate, int limit) {
        log.info("Getting top {} content for {} to {}", limit, startDate, endDate);
        
        Instant startInstant = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endInstant = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        
        List<ViewingEventEntity> events = eventRepository.findByTimestampBetween(startInstant, endInstant);
        
        // Group by videoId
        Map<String, List<ViewingEventEntity>> eventsByVideo = events.stream()
            .collect(Collectors.groupingBy(ViewingEventEntity::getVideoId));
        
        return eventsByVideo.entrySet().stream()
            .map(entry -> {
                String videoId = entry.getKey();
                List<ViewingEventEntity> videoEvents = entry.getValue();
                
                // View count (START events)
                long viewCount = videoEvents.stream()
                    .filter(e -> "START".equals(e.getEventType()))
                    .count();
                
                // Completion rate
                long completions = videoEvents.stream()
                    .filter(e -> "COMPLETE".equals(e.getEventType()))
                    .count();
                double completionRate = viewCount > 0 ? (double) completions / viewCount * 100 : 0;
                
                // Average watch percentage
                Double avgWatchPercent = videoEvents.stream()
                    .filter(e -> e.getPosition() != null && e.getDuration() != null && e.getDuration() > 0)
                    .mapToDouble(e -> (double) e.getPosition() / e.getDuration() * 100)
                    .average()
                    .orElse(0.0);
                
                // Engagement score (views * completion rate)
                double engagementScore = viewCount * (completionRate / 100);
                
                return AnalyticsDto.TopContent.builder()
                    .videoId(videoId)
                    .viewCount(viewCount)
                    .completionRate(completionRate)
                    .averageWatchPercent(avgWatchPercent)
                    .engagementScore(engagementScore)
                    .build();
            })
            .sorted((a, b) -> Long.compare(b.getViewCount(), a.getViewCount()))
            .limit(limit)
            .collect(Collectors.toList());
    }

    /**
     * Get user engagement metrics (Requirements: 9.3)
     */
    public AnalyticsDto.UserEngagement getUserEngagement(LocalDate startDate, LocalDate endDate) {
        log.info("Getting user engagement for {} to {}", startDate, endDate);
        
        Instant startInstant = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endInstant = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        
        List<ViewingEventEntity> events = eventRepository.findByTimestampBetween(startInstant, endInstant);
        
        // Daily active users
        Map<LocalDate, Set<String>> dailyUsers = events.stream()
            .collect(Collectors.groupingBy(
                e -> e.getTimestamp().atZone(ZoneId.systemDefault()).toLocalDate(),
                Collectors.mapping(ViewingEventEntity::getUserId, Collectors.toSet())
            ));
        
        double avgDailyActiveUsers = dailyUsers.values().stream()
            .mapToInt(Set::size)
            .average()
            .orElse(0.0);
        
        // Average session duration (time between first and last event per user per day)
        Map<String, List<ViewingEventEntity>> eventsByUser = events.stream()
            .collect(Collectors.groupingBy(ViewingEventEntity::getUserId));
        
        double avgSessionDuration = eventsByUser.values().stream()
            .filter(userEvents -> userEvents.size() > 1)
            .mapToLong(userEvents -> {
                Instant first = userEvents.stream().map(ViewingEventEntity::getTimestamp).min(Instant::compareTo).orElse(Instant.now());
                Instant last = userEvents.stream().map(ViewingEventEntity::getTimestamp).max(Instant::compareTo).orElse(Instant.now());
                return ChronoUnit.SECONDS.between(first, last);
            })
            .average()
            .orElse(0.0);
        
        // Retention rate (users who watched on multiple days)
        long totalUsers = eventsByUser.size();
        long returningUsers = eventsByUser.entrySet().stream()
            .filter(entry -> {
                Set<LocalDate> uniqueDays = entry.getValue().stream()
                    .map(e -> e.getTimestamp().atZone(ZoneId.systemDefault()).toLocalDate())
                    .collect(Collectors.toSet());
                return uniqueDays.size() > 1;
            })
            .count();
        double retentionRate = totalUsers > 0 ? (double) returningUsers / totalUsers * 100 : 0;
        
        // Videos per user
        double avgVideosPerUser = eventsByUser.values().stream()
            .mapToLong(userEvents -> userEvents.stream()
                .map(ViewingEventEntity::getVideoId)
                .distinct()
                .count())
            .average()
            .orElse(0.0);
        
        return AnalyticsDto.UserEngagement.builder()
            .averageDailyActiveUsers(avgDailyActiveUsers)
            .averageSessionDurationSeconds(avgSessionDuration)
            .retentionRate(retentionRate)
            .averageVideosPerUser(avgVideosPerUser)
            .totalUniqueUsers(totalUsers)
            .startDate(startDate)
            .endDate(endDate)
            .build();
    }


    /**
     * Get time-series metrics (Requirements: 9.5)
     */
    public List<AnalyticsDto.TimeSeriesPoint> getTimeSeries(
            LocalDate startDate, LocalDate endDate, String granularity) {
        log.info("Getting time series ({}) for {} to {}", granularity, startDate, endDate);
        
        Instant startInstant = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endInstant = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        
        List<ViewingEventEntity> events = eventRepository.findByTimestampBetween(startInstant, endInstant);
        
        // Group by time bucket based on granularity
        Map<String, List<ViewingEventEntity>> groupedEvents;
        
        if ("hourly".equalsIgnoreCase(granularity)) {
            groupedEvents = events.stream()
                .collect(Collectors.groupingBy(e -> {
                    ZonedDateTime zdt = e.getTimestamp().atZone(ZoneId.systemDefault());
                    return zdt.toLocalDate() + "T" + String.format("%02d:00", zdt.getHour());
                }));
        } else {
            // Default to daily
            groupedEvents = events.stream()
                .collect(Collectors.groupingBy(e -> 
                    e.getTimestamp().atZone(ZoneId.systemDefault()).toLocalDate().toString()
                ));
        }
        
        return groupedEvents.entrySet().stream()
            .map(entry -> {
                String timestamp = entry.getKey();
                List<ViewingEventEntity> bucketEvents = entry.getValue();
                
                long views = bucketEvents.stream()
                    .filter(e -> "START".equals(e.getEventType()))
                    .count();
                
                long uniqueUsers = bucketEvents.stream()
                    .map(ViewingEventEntity::getUserId)
                    .distinct()
                    .count();
                
                long totalWatchTime = bucketEvents.stream()
                    .filter(e -> e.getDuration() != null)
                    .mapToLong(ViewingEventEntity::getDuration)
                    .sum();
                
                return AnalyticsDto.TimeSeriesPoint.builder()
                    .timestamp(timestamp)
                    .views(views)
                    .uniqueUsers(uniqueUsers)
                    .watchTimeSeconds(totalWatchTime)
                    .build();
            })
            .sorted(Comparator.comparing(AnalyticsDto.TimeSeriesPoint::getTimestamp))
            .collect(Collectors.toList());
    }

    /**
     * Get content performance metrics (Requirements: 9.4)
     */
    public AnalyticsDto.ContentPerformance getContentPerformance(String videoId, LocalDate startDate, LocalDate endDate) {
        log.info("Getting content performance for video {} from {} to {}", videoId, startDate, endDate);
        
        Instant startInstant = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endInstant = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        
        List<ViewingEventEntity> events = eventRepository.findByVideoIdAndTimestampBetween(
            videoId, startInstant, endInstant);
        
        // View count
        long viewCount = events.stream()
            .filter(e -> "START".equals(e.getEventType()))
            .count();
        
        // Unique viewers
        long uniqueViewers = events.stream()
            .map(ViewingEventEntity::getUserId)
            .distinct()
            .count();
        
        // Completion rate
        long completions = events.stream()
            .filter(e -> "COMPLETE".equals(e.getEventType()))
            .count();
        double completionRate = viewCount > 0 ? (double) completions / viewCount * 100 : 0;
        
        // Average watch time
        Double avgWatchTime = events.stream()
            .filter(e -> e.getDuration() != null && e.getDuration() > 0)
            .mapToLong(ViewingEventEntity::getDuration)
            .average()
            .orElse(0.0);
        
        // Peak viewing hours
        Map<Integer, Long> hourlyViews = events.stream()
            .filter(e -> "START".equals(e.getEventType()))
            .collect(Collectors.groupingBy(
                e -> e.getTimestamp().atZone(ZoneId.systemDefault()).getHour(),
                Collectors.counting()
            ));
        
        // Engagement score
        double engagementScore = viewCount * (completionRate / 100) * (avgWatchTime / 3600);
        
        return AnalyticsDto.ContentPerformance.builder()
            .videoId(videoId)
            .viewCount(viewCount)
            .uniqueViewers(uniqueViewers)
            .completionRate(completionRate)
            .averageWatchTimeSeconds(avgWatchTime)
            .engagementScore(engagementScore)
            .peakHours(hourlyViews)
            .startDate(startDate)
            .endDate(endDate)
            .build();
    }
}
