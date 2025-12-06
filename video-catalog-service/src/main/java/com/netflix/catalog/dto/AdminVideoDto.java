package com.netflix.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class AdminVideoDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreateRequest {
        private String title;
        private String description;
        private String type; // MOVIE, TV_SHOW, DOCUMENTARY
        private Integer releaseYear;
        private Integer duration;
        private String maturityRating;
        private List<String> genres;
        private List<String> cast;
        private String director;
        private String thumbnailUrl;
        private String hlsUrl;
        private Double rating;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpdateRequest {
        private String title;
        private String description;
        private String type;
        private Integer releaseYear;
        private Integer duration;
        private String maturityRating;
        private List<String> genres;
        private List<String> cast;
        private String director;
        private String thumbnailUrl;
        private String hlsUrl;
        private Double rating;
        private Boolean active;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoResponse {
        private String id;
        private String title;
        private String description;
        private String type;
        private Integer releaseYear;
        private Integer duration;
        private String maturityRating;
        private List<String> genres;
        private List<String> cast;
        private String director;
        private String thumbnailUrl;
        private String hlsUrl;
        private Double rating;
        private Long viewCount;
        private Boolean active;
        private String processingStatus;
        private LocalDateTime createdAt;
        private LocalDateTime modifiedAt;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoListResponse {
        private List<VideoResponse> videos;
        private long totalCount;
        private int page;
        private int pageSize;
        private int totalPages;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoFilter {
        private String status; // ACTIVE, INACTIVE, PROCESSING
        private String category;
        private String type;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private String searchQuery;
    }
}
