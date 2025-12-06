package com.netflix.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

public class SearchDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SearchRequest {
        private String query;
        private String genre;
        private List<String> genres;
        private String type;
        private Integer yearFrom;
        private Integer yearTo;
        private Double minRating;
        private int page;
        private int size;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SearchResult {
        private String id;
        private String title;
        private String description;
        private List<String> genres;
        private Integer releaseYear;
        private Double rating;
        private String thumbnailUrl;
        private Double relevanceScore;
        private Map<String, List<String>> highlights;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SearchResponse {
        private List<SearchResult> results;
        private long totalHits;
        private int page;
        private int totalPages;
    }
}
