package com.netflix.subscription.repository;

import com.netflix.subscription.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {
    Optional<Subscription> findByUserId(String userId);
    List<Subscription> findByStatusAndEndDateBefore(Subscription.SubscriptionStatus status, LocalDate date);
    
    // Admin queries for plan metrics
    long countByPlanIdAndStatus(String planId, Subscription.SubscriptionStatus status);
    
    long countByPlanId(String planId);
    
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.planId = :planId AND s.status = 'ACTIVE'")
    long countActiveByPlanId(@Param("planId") String planId);
    
    List<Subscription> findByPlanId(String planId);
    
    // Metrics queries for churn rate and new subscribers
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.planId = :planId AND s.cancelledAt > :since")
    long countByPlanIdAndCancelledAtAfter(@Param("planId") String planId, @Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.planId = :planId AND s.createdAt > :since")
    long countByPlanIdAndCreatedAtAfter(@Param("planId") String planId, @Param("since") LocalDateTime since);
}
