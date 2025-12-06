package com.netflix.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTOs for Admin Subscription Plan Management.
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5
 */
public class AdminSubscriptionDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreatePlanRequest {
        private String name;
        private BigDecimal price;
        private String maxQuality;
        private Integer maxStreams;
        private List<String> features;
        private LocalDate effectiveDate;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpdatePlanRequest {
        private String name;
        private BigDecimal price;
        private String maxQuality;
        private Integer maxStreams;
        private List<String> features;
        private LocalDate effectiveDate;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanResponse {
        private String id;
        private String name;
        private BigDecimal price;
        private String maxQuality;
        private Integer maxStreams;
        private List<String> features;
        private Boolean active;
        private LocalDate effectiveDate;
        private LocalDateTime createdAt;
        private LocalDateTime modifiedAt;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanWithMetricsResponse {
        private String id;
        private String name;
        private BigDecimal price;
        private String maxQuality;
        private Integer maxStreams;
        private List<String> features;
        private Boolean active;
        private LocalDate effectiveDate;
        private LocalDateTime createdAt;
        private LocalDateTime modifiedAt;
        // Metrics
        private long subscriberCount;
        private long activeSubscribers;
        private BigDecimal estimatedMonthlyRevenue;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanListResponse {
        private List<PlanWithMetricsResponse> plans;
        private long totalCount;
        private PlanSummaryMetrics summary;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanSummaryMetrics {
        private long totalPlans;
        private long activePlans;
        private long totalSubscribers;
        private BigDecimal totalMonthlyRevenue;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanMetricsResponse {
        private String planId;
        private String planName;
        private long activeSubscribers;
        private long totalSubscribers;
        private BigDecimal monthlyRevenue;
        private double churnRate;
        private long newSubscribersLast30Days;
    }
}
