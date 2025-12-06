package com.netflix.processing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

public class ProcessingDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProcessingStatus {
        private String id;
        private String videoId;
        private String status; // PENDING, PROCESSING, COMPLETED, FAILED
        private Integer progress;
        private String hlsUrl;
        private List<String> thumbnailUrls;
        private String errorMessage;
        private Instant createdAt;
        private Instant completedAt;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoUploadedEvent {
        private String videoId;
        private String rawFileUrl;
        private String fileName;
        private Instant timestamp;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoProcessedEvent {
        private String videoId;
        private String hlsUrl;
        private List<String> thumbnailUrls;
        private List<String> qualities;
        private Instant timestamp;
    }
}
