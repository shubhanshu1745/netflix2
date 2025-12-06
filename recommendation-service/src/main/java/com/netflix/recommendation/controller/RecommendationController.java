package com.netflix.recommendation.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.recommendation.dto.RecommendationDto;
import com.netflix.recommendation.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/personalized/{userId}")
    public ApiResponse<RecommendationDto.RecommendationResponse> getPersonalized(@PathVariable String userId) {
        return ApiResponse.success(recommendationService.getPersonalized(userId), "Personalized recommendations");
    }

    @GetMapping("/trending")
    public ApiResponse<RecommendationDto.RecommendationResponse> getTrending() {
        return ApiResponse.success(recommendationService.getTrending(), "Trending videos");
    }

    @GetMapping("/similar/{videoId}")
    public ApiResponse<RecommendationDto.RecommendationResponse> getSimilar(@PathVariable String videoId) {
        return ApiResponse.success(recommendationService.getSimilar(videoId), "Similar videos");
    }
}
