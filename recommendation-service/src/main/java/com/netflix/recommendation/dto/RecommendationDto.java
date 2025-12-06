package com.netflix.recommendation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class RecommendationDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoRecommendation {
        private String videoId;
        private String title;
        private String thumbnailUrl;
        private List<String> genres;
        private Double rating;
        private Double relevanceScore;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RecommendationResponse {
        private String type;
        private List<VideoRecommendation> videos;
        private boolean fromCache;
    }
}
