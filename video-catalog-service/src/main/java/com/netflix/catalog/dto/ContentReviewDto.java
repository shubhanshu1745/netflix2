package com.netflix.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class ContentReviewDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmissionResponse {
        private String id;
        private String producerId;
        private String producerName;
        private String videoId;
        private String videoTitle;
        private String status;
        private LocalDateTime submittedAt;
        private LocalDateTime reviewedAt;
        private String reviewedBy;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmissionDetailResponse {
        private String id;
        private String producerId;
        private String producerName;
        private VideoInfo video;
        private String status;
        private LocalDateTime submittedAt;
        private LocalDateTime reviewedAt;
        private String reviewedBy;
        private String rejectionReason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VideoInfo {
        private String id;
        private String title;
        private String description;
        private String type;
        private int releaseYear;
        private int duration;
        private String maturityRating;
        private String thumbnailUrl;
        private String previewUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RejectContentRequest {
        @NotBlank(message = "Rejection reason is required")
        private String reason;
    }
}
