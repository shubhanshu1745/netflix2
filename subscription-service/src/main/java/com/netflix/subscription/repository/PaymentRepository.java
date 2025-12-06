package com.netflix.subscription.repository;

import com.netflix.subscription.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Payment entity operations.
 * 
 * Requirements: 3.3
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
    
    /**
     * Find all payments for a specific subscription.
     */
    List<Payment> findBySubscriptionIdOrderByCreatedAtDesc(String subscriptionId);
    
    /**
     * Find all payments for a specific user.
     */
    List<Payment> findByUserIdOrderByCreatedAtDesc(String userId);
    
    /**
     * Find a payment by its reference ID.
     */
    Optional<Payment> findByPaymentReferenceId(String paymentReferenceId);
    
    /**
     * Find the most recent payment for a subscription.
     */
    Optional<Payment> findFirstBySubscriptionIdOrderByCreatedAtDesc(String subscriptionId);
}
