package com.netflix.auth.controller;

import com.netflix.auth.dto.AuditLogDto;
import com.netflix.auth.entity.AuditLog;
import com.netflix.auth.service.AuditLogService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for viewing and exporting audit logs.
 * 
 * Endpoints:
 * - GET /api/v1/admin/audit-logs - List logs with filters
 * - GET /api/v1/admin/audit-logs/export - Export as CSV
 * - GET /api/v1/admin/audit-logs/actions - Get distinct action types
 * 
 * Requirements: 7.2, 7.3, 7.4
 */
@RestController
@RequestMapping("/api/v1/admin/audit-logs")
@RequiredArgsConstructor
@Slf4j
public class AuditLogController {

    private final AuditLogService auditLogService;

    /**
     * List audit logs with filtering and pagination.
     */
    @GetMapping
    public ApiResponse<AuditLogDto.AuditLogListResponse> listAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        AuditLog.EntityType entityTypeEnum = null;
        if (entityType != null && !entityType.isEmpty()) {
            try {
                entityTypeEnum = AuditLog.EntityType.valueOf(entityType.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid entity type: {}", entityType);
            }
        }
        
        Page<AuditLog> logPage = auditLogService.getAuditLogs(
                adminId, action, entityTypeEnum, startDate, endDate, page, size);
        
        List<AuditLogDto.AuditLogResponse> logs = logPage.getContent().stream()
                .map(AuditLogDto::fromEntity)
                .toList();
        
        AuditLogDto.AuditLogListResponse response = AuditLogDto.AuditLogListResponse.builder()
                .logs(logs)
                .totalCount(logPage.getTotalElements())
                .page(page)
                .pageSize(size)
                .totalPages(logPage.getTotalPages())
                .build();
        
        return ApiResponse.success(response, "Audit logs retrieved successfully");
    }


    /**
     * Export audit logs as CSV.
     */
    @GetMapping("/export")
    public ResponseEntity<String> exportAuditLogs(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.info("Exporting audit logs from {} to {}", startDate, endDate);
        
        List<AuditLog> logs = auditLogService.exportAuditLogs(startDate, endDate);
        
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Admin ID,Admin Email,Action,Entity Type,Entity ID,IP Address,Timestamp\n");
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        for (AuditLog log : logs) {
            csv.append(String.format("%s,%s,%s,%s,%s,%s,%s,%s\n",
                    escapeCSV(log.getId()),
                    escapeCSV(log.getAdminId()),
                    escapeCSV(log.getAdminEmail()),
                    escapeCSV(log.getAction()),
                    escapeCSV(log.getEntityType().name()),
                    escapeCSV(log.getEntityId()),
                    escapeCSV(log.getIpAddress()),
                    log.getTimestamp() != null ? log.getTimestamp().format(formatter) : ""
            ));
        }
        
        String filename = String.format("audit_logs_%s_%s.csv",
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    /**
     * Get distinct action types for filtering.
     */
    @GetMapping("/actions")
    public ApiResponse<List<String>> getDistinctActions() {
        return ApiResponse.success(auditLogService.getDistinctActions(), "Actions retrieved successfully");
    }

    /**
     * Get entity types for filtering.
     */
    @GetMapping("/entity-types")
    public ApiResponse<List<String>> getEntityTypes() {
        List<String> entityTypes = java.util.Arrays.stream(AuditLog.EntityType.values())
                .map(Enum::name)
                .toList();
        return ApiResponse.success(entityTypes, "Entity types retrieved successfully");
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
