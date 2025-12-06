package com.netflix.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AnalyticsDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoAnalytics {
        private String videoId;
        private long viewCount;
        private long uniqueViewers;
        private Double averageWatchTime;
        private Double averageCompletionRate;
        private Map<Integer, Long> peakHours;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserAnalytics {
        private String userId;
        private long totalWatchTime;
        private List<String> favoriteGenres;
        private Map<String, Long> viewingPatterns;
    }
    
    /**
     * Platform overview metrics (Requirements: 9.1)
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlatformOverview {
        private long totalViews;
        private long uniqueViewers;
        private Double averageWatchTime;
        private Double totalWatchTimeHours;
        private LocalDate startDate;
        private LocalDate endDate;
    }
    
    /**
     * Top content metrics (Requirements: 9.2)
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopContent {
        private String videoId;
        private String title;
        private long viewCount;
        private double completionRate;
        private Double averageWatchPercent;
        private double engagementScore;
    }
    
    /**
     * User engagement metrics (Requirements: 9.3)
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserEngagement {
        private double averageDailyActiveUsers;
        private double averageSessionDurationSeconds;
        private double retentionRate;
        private double averageVideosPerUser;
        private long totalUniqueUsers;
        private LocalDate startDate;
        private LocalDate endDate;
    }
    
    /**
     * Time series data point (Requirements: 9.5)
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TimeSeriesPoint {
        private String timestamp;
        private long views;
        private long uniqueUsers;
        private long watchTimeSeconds;
    }
    
    /**
     * Content performance metrics (Requirements: 9.4)
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContentPerformance {
        private String videoId;
        private long viewCount;
        private long uniqueViewers;
        private double completionRate;
        private Double averageWatchTimeSeconds;
        private double engagementScore;
        private Map<Integer, Long> peakHours;
        private LocalDate startDate;
        private LocalDate endDate;
    }
}
