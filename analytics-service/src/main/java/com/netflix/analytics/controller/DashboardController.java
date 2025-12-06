package com.netflix.analytics.controller;

import com.netflix.analytics.dto.AnalyticsDto;
import com.netflix.analytics.service.DashboardService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Dashboard Controller for analytics endpoints
 * Provides platform overview, top content, user engagement, and time-series metrics
 * 
 * Requirements: 9.1, 9.2, 9.3, 9.5
 */
@RestController
@RequestMapping("/api/v1/analytics/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Get platform overview metrics (Requirements: 9.1)
     * GET /api/v1/analytics/dashboard/overview
     */
    @GetMapping("/overview")
    public ApiResponse<AnalyticsDto.PlatformOverview> getPlatformOverview(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.success(
            dashboardService.getPlatformOverview(startDate, endDate),
            "Platform overview retrieved"
        );
    }

    /**
     * Get top content by views (Requirements: 9.2)
     * GET /api/v1/analytics/dashboard/top-content
     */
    @GetMapping("/top-content")
    public ApiResponse<List<AnalyticsDto.TopContent>> getTopContent(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(
            dashboardService.getTopContent(startDate, endDate, limit),
            "Top content retrieved"
        );
    }

    /**
     * Get user engagement metrics (Requirements: 9.3)
     * GET /api/v1/analytics/dashboard/engagement
     */
    @GetMapping("/engagement")
    public ApiResponse<AnalyticsDto.UserEngagement> getUserEngagement(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.success(
            dashboardService.getUserEngagement(startDate, endDate),
            "User engagement metrics retrieved"
        );
    }

    /**
     * Get time-series metrics (Requirements: 9.5)
     * GET /api/v1/analytics/dashboard/timeseries
     */
    @GetMapping("/timeseries")
    public ApiResponse<List<AnalyticsDto.TimeSeriesPoint>> getTimeSeries(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "daily") String granularity) {
        return ApiResponse.success(
            dashboardService.getTimeSeries(startDate, endDate, granularity),
            "Time series data retrieved"
        );
    }

    /**
     * Get content performance metrics (Requirements: 9.4)
     * GET /api/v1/analytics/dashboard/content/{videoId}
     */
    @GetMapping("/content/{videoId}")
    public ApiResponse<AnalyticsDto.ContentPerformance> getContentPerformance(
            @PathVariable String videoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.success(
            dashboardService.getContentPerformance(videoId, startDate, endDate),
            "Content performance retrieved"
        );
    }
}
