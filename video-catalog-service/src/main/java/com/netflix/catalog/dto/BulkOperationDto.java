package com.netflix.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class BulkOperationDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VideoBulkRequest {
        private List<String> videoIds;
        private String action; // DELETE, ACTIVATE, DEACTIVATE, ASSIGN_CATEGORY
        private String categoryId; // For ASSIGN_CATEGORY action
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserBulkRequest {
        private List<String> userIds;
        private String action; // SUSPEND, ACTIVATE
        private String reason; // For SUSPEND action
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BulkOperationResponse {
        private String operationId;
        private String status; // PENDING, IN_PROGRESS, COMPLETED, FAILED, CANCELLED
        private int totalItems;
        private int processedItems;
        private int successCount;
        private int failureCount;
        private List<String> failedIds;
        private String error;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BulkOperationProgress {
        private String operationId;
        private String status;
        private int progress; // 0-100
        private int processedItems;
        private int totalItems;
        private boolean cancellable;
    }
}
