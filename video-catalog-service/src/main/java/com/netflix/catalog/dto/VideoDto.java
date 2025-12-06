package com.netflix.catalog.dto;

import com.netflix.catalog.entity.Video;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class VideoDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreateRequest {
        private String title;
        private String description;
        private Integer releaseYear;
        private Integer duration;
        private String thumbnailUrl;
        private String hlsUrl;
        private List<String> genres;
        private List<String> cast;
        private Double rating;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpdateRequest {
        private String title;
        private String description;
        private Integer releaseYear;
        private Integer duration;
        private String thumbnailUrl;
        private String hlsUrl;
        private List<String> genres;
        private List<String> cast;
        private Double rating;
    }
    
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoRow {
        private String id;
        private String title;
        private String type;  // CONTINUE_WATCHING, TRENDING, TOP_10, NEW_RELEASES, GENRE, RECOMMENDED
        private List<Video> videos;
        private String genreId;
    }
    
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProgressRequest {
        private Integer progressSeconds;
        private String episodeId;
    }
    
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProgressResponse {
        private String videoId;
        private Integer progressSeconds;
        private Boolean completed;
        private String episodeId;
    }
}
