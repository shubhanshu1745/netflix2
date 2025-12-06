package com.netflix.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTOs for Admin Category Management.
 * Requirements: 5.1, 5.2, 5.3, 5.4
 */
public class AdminCategoryDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreateRequest {
        private String name;
        private String description;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpdateRequest {
        private String name;
        private String description;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CategoryResponse {
        private String id;
        private String name;
        private String description;
        private long videoCount;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CategoryListResponse {
        private List<CategoryResponse> categories;
        private long totalCount;
        private int page;
        private int pageSize;
        private int totalPages;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeleteResponse {
        private String id;
        private String name;
        private long affectedVideos;
        private boolean deleted;
        private String message;
    }
}
