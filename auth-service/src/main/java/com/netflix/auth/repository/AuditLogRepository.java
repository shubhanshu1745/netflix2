package com.netflix.auth.repository;

import com.netflix.auth.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, String>, JpaSpecificationExecutor<AuditLog> {
    
    Page<AuditLog> findByAdminId(String adminId, Pageable pageable);
    
    Page<AuditLog> findByEntityType(AuditLog.EntityType entityType, Pageable pageable);
    
    Page<AuditLog> findByAction(String action, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate")
    Page<AuditLog> findByTimestampBetween(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate,
                                          Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.adminId = :adminId AND a.timestamp BETWEEN :startDate AND :endDate")
    Page<AuditLog> findByAdminIdAndTimestampBetween(@Param("adminId") String adminId,
                                                     @Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate,
                                                     Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType AND a.entityId = :entityId ORDER BY a.timestamp DESC")
    List<AuditLog> findByEntityTypeAndEntityId(@Param("entityType") AuditLog.EntityType entityType,
                                                @Param("entityId") String entityId);
    
    @Query("SELECT DISTINCT a.action FROM AuditLog a")
    List<String> findDistinctActions();
}
