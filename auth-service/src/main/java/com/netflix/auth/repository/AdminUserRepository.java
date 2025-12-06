package com.netflix.auth.repository;

import com.netflix.auth.entity.AdminRole;
import com.netflix.auth.entity.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for AdminUser entity operations.
 */
public interface AdminUserRepository extends JpaRepository<AdminUser, String> {
    
    /**
     * Find an admin user by email address.
     * @param email the email to search for
     * @return Optional containing the admin user if found
     */
    Optional<AdminUser> findByEmail(String email);
    
    /**
     * Find all admin users by role.
     * @param role the admin role to filter by
     * @return List of admin users with the specified role
     */
    List<AdminUser> findByRole(AdminRole role);
    
    /**
     * Find all active admin users.
     * @param active the active status to filter by
     * @return List of admin users with the specified active status
     */
    List<AdminUser> findByActive(boolean active);
    
    /**
     * Check if an admin user exists with the given email.
     * @param email the email to check
     * @return true if an admin user exists with the email
     */
    boolean existsByEmail(String email);
}
