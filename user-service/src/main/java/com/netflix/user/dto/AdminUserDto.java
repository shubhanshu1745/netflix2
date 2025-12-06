package com.netflix.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class AdminUserDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserResponse {
        private String id;
        private String userId;
        private String email;
        private String name;
        private String avatarUrl;
        private String status; // ACTIVE, SUSPENDED, DELETED
        private String subscriptionType;
        private LocalDateTime createdAt;
        private LocalDateTime lastActive;
        private int watchHistoryCount;
        private long watchlistCount;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserDetailResponse {
        private String id;
        private String userId;
        private String email;
        private String name;
        private String avatarUrl;
        private String status;
        private String subscriptionType;
        private String suspensionReason;
        private LocalDateTime suspendedAt;
        private LocalDateTime createdAt;
        private LocalDateTime lastActive;
        private int watchHistoryCount;
        private long watchlistCount;
        private List<ActivitySummary> recentActivity;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ActivitySummary {
        private String type; // WATCH, ADD_WATCHLIST, REMOVE_WATCHLIST
        private String videoId;
        private String videoTitle;
        private LocalDateTime timestamp;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserListResponse {
        private List<UserResponse> users;
        private long totalCount;
        private int page;
        private int pageSize;
        private int totalPages;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SuspendRequest {
        private String reason;
        private Integer durationDays; // null for permanent
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserFilter {
        private String status; // ACTIVE, SUSPENDED
        private String subscriptionType;
        private String searchQuery;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BulkActionRequest {
        private List<String> userIds;
        private String action; // SUSPEND, ACTIVATE, DELETE
        private String reason;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BulkActionResponse {
        private int successCount;
        private int failureCount;
        private List<String> failedUserIds;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserSearchRequest {
        private String search;
        private String status;
        private String subscriptionType;
    }
}
