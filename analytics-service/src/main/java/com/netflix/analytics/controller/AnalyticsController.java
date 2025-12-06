package com.netflix.analytics.controller;

import com.netflix.analytics.dto.AnalyticsDto;
import com.netflix.analytics.service.AnalyticsService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/video/{videoId}")
    public ApiResponse<AnalyticsDto.VideoAnalytics> getVideoAnalytics(@PathVariable String videoId) {
        return ApiResponse.success(analyticsService.getVideoAnalytics(videoId), "Video analytics");
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<AnalyticsDto.UserAnalytics> getUserAnalytics(@PathVariable String userId) {
        return ApiResponse.success(analyticsService.getUserAnalytics(userId), "User analytics");
    }
}
