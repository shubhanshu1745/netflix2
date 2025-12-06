package com.netflix.user.repository;

import com.netflix.user.entity.UserProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, String>, JpaSpecificationExecutor<UserProfile> {
    Optional<UserProfile> findByUserId(String userId);
    
    Optional<UserProfile> findByEmail(String email);
    
    Page<UserProfile> findByStatus(String status, Pageable pageable);
    
    Page<UserProfile> findBySubscriptionType(String subscriptionType, Pageable pageable);
    
    @Query("SELECT u FROM UserProfile u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR u.userId LIKE CONCAT('%', :query, '%')")
    Page<UserProfile> searchByEmailOrNameOrUserId(@Param("query") String query, Pageable pageable);
    
    long countByStatus(String status);
}
