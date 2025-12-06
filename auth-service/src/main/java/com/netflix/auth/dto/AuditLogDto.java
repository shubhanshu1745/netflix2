package com.netflix.auth.dto;

import com.netflix.auth.entity.AuditLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AuditLogDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AuditLogResponse {
        private String id;
        private String adminId;
        private String adminEmail;
        private String action;
        private String entityType;
        private String entityId;
        private Map<String, Object> details;
        private String ipAddress;
        private LocalDateTime timestamp;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AuditLogListResponse {
        private List<AuditLogResponse> logs;
        private long totalCount;
        private int page;
        private int pageSize;
        private int totalPages;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AuditLogFilter {
        private String adminId;
        private String action;
        private String entityType;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
    }

    public static AuditLogResponse fromEntity(AuditLog auditLog) {
        return AuditLogResponse.builder()
                .id(auditLog.getId())
                .adminId(auditLog.getAdminId())
                .adminEmail(auditLog.getAdminEmail())
                .action(auditLog.getAction())
                .entityType(auditLog.getEntityType().name())
                .entityId(auditLog.getEntityId())
                .details(auditLog.getDetails())
                .ipAddress(auditLog.getIpAddress())
                .timestamp(auditLog.getTimestamp())
                .build();
    }
}
