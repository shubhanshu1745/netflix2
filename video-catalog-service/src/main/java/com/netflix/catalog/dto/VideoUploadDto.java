package com.netflix.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class VideoUploadDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UploadRequest {
        private String title;
        private String description;
        private String type; // MOVIE, TV_SHOW, DOCUMENTARY
        private Integer releaseYear;
        private Integer duration;
        private String maturityRating;
        private List<String> genres;
        private List<String> cast;
        private String director;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UploadResponse {
        private String videoId;
        private String uploadId;
        private String status;
        private String message;
        private String thumbnailUrl;
        private String videoFileUrl;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProcessingStatus {
        private String videoId;
        private String status; // PENDING, UPLOADING, PROCESSING, COMPLETED, FAILED
        private Integer progress; // 0-100
        private String hlsManifestUrl;
        private String error;
    }
}
