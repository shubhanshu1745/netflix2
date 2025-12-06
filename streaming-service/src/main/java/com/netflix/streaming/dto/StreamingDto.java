package com.netflix.streaming.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class StreamingDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ManifestResponse {
        private String videoId;
        private String masterManifestUrl;
        private List<QualityLevel> availableQualities;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class QualityLevel {
        private String quality;
        private Integer bandwidth;
        private String resolution;
        private boolean available;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreateSessionRequest {
        private String videoId;
        private String quality;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpdateSessionRequest {
        private Long position;
        private String quality;
    }
}
