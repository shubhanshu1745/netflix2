package com.netflix.auth.service;

import com.netflix.auth.entity.AuditLog;
import com.netflix.auth.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Service for managing audit logs.
 * Provides async logging to avoid blocking main operations.
 * Requirements: 7.1
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Log an admin action asynchronously.
     */
    @Async
    public void logAsync(String adminId, String adminEmail, String action, 
                         AuditLog.EntityType entityType, String entityId,
                         Map<String, Object> details, String ipAddress, String userAgent) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .adminId(adminId)
                    .adminEmail(adminEmail)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .details(details)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .timestamp(LocalDateTime.now())
                    .build();
            
            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} - {} - {}", adminEmail, action, entityType);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage());
        }
    }

    /**
     * Log an admin action synchronously.
     */
    public AuditLog log(String adminId, String adminEmail, String action,
                        AuditLog.EntityType entityType, String entityId,
                        Map<String, Object> details, String ipAddress, String userAgent) {
        AuditLog auditLog = AuditLog.builder()
                .adminId(adminId)
                .adminEmail(adminEmail)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .timestamp(LocalDateTime.now())
                .build();
        
        return auditLogRepository.save(auditLog);
    }


    /**
     * Get audit logs with filtering and pagination.
     */
    public Page<AuditLog> getAuditLogs(String adminId, String action, AuditLog.EntityType entityType,
                                        LocalDateTime startDate, LocalDateTime endDate,
                                        int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        
        Specification<AuditLog> spec = Specification.where(null);
        
        if (adminId != null && !adminId.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("adminId"), adminId));
        }
        if (action != null && !action.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("action"), action));
        }
        if (entityType != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("entityType"), entityType));
        }
        if (startDate != null && endDate != null) {
            spec = spec.and((root, query, cb) -> cb.between(root.get("timestamp"), startDate, endDate));
        } else if (startDate != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("timestamp"), startDate));
        } else if (endDate != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("timestamp"), endDate));
        }
        
        return auditLogRepository.findAll(spec, pageable);
    }

    /**
     * Get audit logs for a specific entity.
     */
    public List<AuditLog> getEntityAuditLogs(AuditLog.EntityType entityType, String entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    /**
     * Get distinct action types for filtering.
     */
    public List<String> getDistinctActions() {
        return auditLogRepository.findDistinctActions();
    }

    /**
     * Export audit logs for a date range.
     */
    public List<AuditLog> exportAuditLogs(LocalDateTime startDate, LocalDateTime endDate) {
        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "timestamp"));
        return auditLogRepository.findByTimestampBetween(startDate, endDate, pageable).getContent();
    }
}
