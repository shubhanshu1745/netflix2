package com.netflix.auth.entity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Constants defining admin permissions in the system.
 * Permissions are used for fine-grained access control.
 */
public final class AdminPermission {
    
    private AdminPermission() {
        // Prevent instantiation
    }
    
    // Video Management Permissions
    public static final String VIDEO_READ = "VIDEO_READ";
    public static final String VIDEO_CREATE = "VIDEO_CREATE";
    public static final String VIDEO_UPDATE = "VIDEO_UPDATE";
    public static final String VIDEO_DELETE = "VIDEO_DELETE";
    
    // Category Management Permissions
    public static final String CATEGORY_READ = "CATEGORY_READ";
    public static final String CATEGORY_CREATE = "CATEGORY_CREATE";
    public static final String CATEGORY_UPDATE = "CATEGORY_UPDATE";
    public static final String CATEGORY_DELETE = "CATEGORY_DELETE";
    
    // User Management Permissions
    public static final String USER_READ = "USER_READ";
    public static final String USER_UPDATE = "USER_UPDATE";
    public static final String USER_SUSPEND = "USER_SUSPEND";
    public static final String USER_DELETE = "USER_DELETE";
    
    // Subscription Management Permissions
    public static final String SUBSCRIPTION_READ = "SUBSCRIPTION_READ";
    public static final String SUBSCRIPTION_CREATE = "SUBSCRIPTION_CREATE";
    public static final String SUBSCRIPTION_UPDATE = "SUBSCRIPTION_UPDATE";
    public static final String SUBSCRIPTION_DELETE = "SUBSCRIPTION_DELETE";
    
    // Analytics Permissions
    public static final String ANALYTICS_READ = "ANALYTICS_READ";
    
    // Audit Log Permissions
    public static final String AUDIT_READ = "AUDIT_READ";
    public static final String AUDIT_EXPORT = "AUDIT_EXPORT";
    
    // Admin User Management Permissions
    public static final String ADMIN_READ = "ADMIN_READ";
    public static final String ADMIN_CREATE = "ADMIN_CREATE";
    public static final String ADMIN_UPDATE = "ADMIN_UPDATE";
    public static final String ADMIN_DELETE = "ADMIN_DELETE";
    
    // Producer Management Permissions
    public static final String PRODUCER_READ = "PRODUCER_READ";
    public static final String PRODUCER_CREATE = "PRODUCER_CREATE";
    public static final String PRODUCER_VERIFY = "PRODUCER_VERIFY";
    public static final String PRODUCER_SUSPEND = "PRODUCER_SUSPEND";
    
    // Content Review Permissions
    public static final String CONTENT_REVIEW_READ = "CONTENT_REVIEW_READ";
    public static final String CONTENT_REVIEW_APPROVE = "CONTENT_REVIEW_APPROVE";
    public static final String CONTENT_REVIEW_REJECT = "CONTENT_REVIEW_REJECT";
    
    // Bulk Operations Permission
    public static final String BULK_OPERATIONS = "BULK_OPERATIONS";
    
    /**
     * All available permissions in the system.
     */
    public static final List<String> ALL_PERMISSIONS = Collections.unmodifiableList(Arrays.asList(
            VIDEO_READ, VIDEO_CREATE, VIDEO_UPDATE, VIDEO_DELETE,
            CATEGORY_READ, CATEGORY_CREATE, CATEGORY_UPDATE, CATEGORY_DELETE,
            USER_READ, USER_UPDATE, USER_SUSPEND, USER_DELETE,
            SUBSCRIPTION_READ, SUBSCRIPTION_CREATE, SUBSCRIPTION_UPDATE, SUBSCRIPTION_DELETE,
            ANALYTICS_READ,
            AUDIT_READ, AUDIT_EXPORT,
            ADMIN_READ, ADMIN_CREATE, ADMIN_UPDATE, ADMIN_DELETE,
            PRODUCER_READ, PRODUCER_CREATE, PRODUCER_VERIFY, PRODUCER_SUSPEND,
            CONTENT_REVIEW_READ, CONTENT_REVIEW_APPROVE, CONTENT_REVIEW_REJECT,
            BULK_OPERATIONS
    ));
    
    /**
     * Permissions for SUPER_ADMIN role - full access to all features.
     */
    public static final List<String> SUPER_ADMIN_PERMISSIONS = Collections.unmodifiableList(ALL_PERMISSIONS);
    
    /**
     * Permissions for CONTENT_MODERATOR role - video and category management only.
     */
    public static final List<String> CONTENT_MODERATOR_PERMISSIONS = Collections.unmodifiableList(Arrays.asList(
            VIDEO_READ, VIDEO_CREATE, VIDEO_UPDATE, VIDEO_DELETE,
            CATEGORY_READ, CATEGORY_CREATE, CATEGORY_UPDATE, CATEGORY_DELETE,
            CONTENT_REVIEW_READ, CONTENT_REVIEW_APPROVE, CONTENT_REVIEW_REJECT,
            ANALYTICS_READ
    ));
    
    /**
     * Get permissions for a given admin role.
     * 
     * @param role the admin role
     * @return list of permissions for the role
     */
    public static List<String> getPermissionsForRole(AdminRole role) {
        if (role == null) {
            return Collections.emptyList();
        }
        return switch (role) {
            case SUPER_ADMIN -> SUPER_ADMIN_PERMISSIONS;
            case CONTENT_MODERATOR -> CONTENT_MODERATOR_PERMISSIONS;
        };
    }
    
    /**
     * Check if a role has a specific permission.
     * 
     * @param role the admin role
     * @param permission the permission to check
     * @return true if the role has the permission
     */
    public static boolean hasPermission(AdminRole role, String permission) {
        if (role == null || permission == null) {
            return false;
        }
        return getPermissionsForRole(role).contains(permission);
    }
    
    /**
     * Check if a set of permissions includes a specific permission.
     * 
     * @param permissions the set of permissions
     * @param permission the permission to check
     * @return true if the permission is included
     */
    public static boolean hasPermission(List<String> permissions, String permission) {
        if (permissions == null || permission == null) {
            return false;
        }
        return permissions.contains(permission);
    }
}
