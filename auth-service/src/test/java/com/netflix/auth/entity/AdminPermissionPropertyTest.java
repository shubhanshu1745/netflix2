package com.netflix.auth.entity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.NotEmpty;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for Role-Based Access Control.
 * 
 * **Feature: admin-panel, Property 2: Role-Based Access Enforcement**
 * **Validates: Requirements 1.4**
 * 
 * Property: For any admin user and any protected resource, access should be granted 
 * if and only if the user's role includes the required permission for that resource.
 */
public class AdminPermissionPropertyTest {

    /**
     * Property 2: Role-Based Access Enforcement
     * 
     * For any admin role and any permission, access should be granted if and only if
     * the role's permission list contains that permission.
     */
    @Property(tries = 100)
    void accessShouldBeGrantedIfAndOnlyIfRoleHasPermission(
            @ForAll("adminRoles") AdminRole role,
            @ForAll("allPermissions") String permission) {
        
        // Get the permissions for this role
        List<String> rolePermissions = AdminPermission.getPermissionsForRole(role);
        
        // Check if the role has the permission
        boolean hasPermission = AdminPermission.hasPermission(role, permission);
        
        // The hasPermission result should match whether the permission is in the role's list
        assertThat(hasPermission)
                .as("Role %s should have permission %s iff it's in the role's permission list", role, permission)
                .isEqualTo(rolePermissions.contains(permission));
    }

    /**
     * Property: SUPER_ADMIN should have access to all permissions.
     */
    @Property(tries = 100)
    void superAdminShouldHaveAllPermissions(
            @ForAll("allPermissions") String permission) {
        
        // SUPER_ADMIN should have every permission
        assertThat(AdminPermission.hasPermission(AdminRole.SUPER_ADMIN, permission))
                .as("SUPER_ADMIN should have permission: %s", permission)
                .isTrue();
    }

    /**
     * Property: CONTENT_MODERATOR should only have video, category, content review, and analytics permissions.
     */
    @Property(tries = 100)
    void contentModeratorShouldOnlyHaveContentPermissions(
            @ForAll("allPermissions") String permission) {
        
        boolean hasPermission = AdminPermission.hasPermission(AdminRole.CONTENT_MODERATOR, permission);
        boolean isContentPermission = isContentModeratorPermission(permission);
        
        assertThat(hasPermission)
                .as("CONTENT_MODERATOR should have permission %s iff it's a content permission", permission)
                .isEqualTo(isContentPermission);
    }

    /**
     * Property: Permission check with null role should always return false.
     */
    @Property(tries = 50)
    void nullRoleShouldNeverHavePermission(
            @ForAll("allPermissions") String permission) {
        
        assertThat(AdminPermission.hasPermission((AdminRole) null, permission))
                .as("Null role should never have any permission")
                .isFalse();
    }

    /**
     * Property: Permission check with null permission should always return false.
     */
    @Property(tries = 50)
    void nullPermissionShouldNeverBeGranted(
            @ForAll("adminRoles") AdminRole role) {
        
        assertThat(AdminPermission.hasPermission(role, null))
                .as("Null permission should never be granted")
                .isFalse();
    }

    /**
     * Property: Permission list check should be consistent with role-based check.
     */
    @Property(tries = 100)
    void permissionListCheckShouldBeConsistentWithRoleCheck(
            @ForAll("adminRoles") AdminRole role,
            @ForAll("allPermissions") String permission) {
        
        List<String> rolePermissions = AdminPermission.getPermissionsForRole(role);
        
        // Both methods should return the same result
        boolean roleHasPermission = AdminPermission.hasPermission(role, permission);
        boolean listHasPermission = AdminPermission.hasPermission(rolePermissions, permission);
        
        assertThat(roleHasPermission)
                .as("Role-based and list-based permission checks should be consistent")
                .isEqualTo(listHasPermission);
    }

    /**
     * Property: getPermissionsForRole should return immutable list.
     */
    @Property(tries = 20)
    void permissionsForRoleShouldBeImmutable(
            @ForAll("adminRoles") AdminRole role) {
        
        List<String> permissions = AdminPermission.getPermissionsForRole(role);
        
        // Attempting to modify should throw exception
        org.junit.jupiter.api.Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> permissions.add("NEW_PERMISSION")
        );
    }

    /**
     * Property: SUPER_ADMIN permissions should be a superset of CONTENT_MODERATOR permissions.
     */
    @Property(tries = 50)
    void superAdminPermissionsShouldBeSupersetOfContentModerator(
            @ForAll("contentModeratorPermissions") String permission) {
        
        // Any permission that CONTENT_MODERATOR has, SUPER_ADMIN should also have
        assertThat(AdminPermission.hasPermission(AdminRole.SUPER_ADMIN, permission))
                .as("SUPER_ADMIN should have all permissions that CONTENT_MODERATOR has")
                .isTrue();
    }

    /**
     * Property: Unknown permissions should not be granted to any role.
     */
    @Property(tries = 50)
    void unknownPermissionsShouldNotBeGranted(
            @ForAll("adminRoles") AdminRole role,
            @ForAll("unknownPermissions") String unknownPermission) {
        
        assertThat(AdminPermission.hasPermission(role, unknownPermission))
                .as("Unknown permission %s should not be granted to role %s", unknownPermission, role)
                .isFalse();
    }

    // Helper method to check if a permission is a content moderator permission
    private boolean isContentModeratorPermission(String permission) {
        return AdminPermission.CONTENT_MODERATOR_PERMISSIONS.contains(permission);
    }

    @Provide
    Arbitrary<AdminRole> adminRoles() {
        return Arbitraries.of(AdminRole.values());
    }

    @Provide
    Arbitrary<String> allPermissions() {
        return Arbitraries.of(AdminPermission.ALL_PERMISSIONS);
    }

    @Provide
    Arbitrary<String> contentModeratorPermissions() {
        return Arbitraries.of(AdminPermission.CONTENT_MODERATOR_PERMISSIONS);
    }

    @Provide
    Arbitrary<String> unknownPermissions() {
        return Arbitraries.of(
                "UNKNOWN_PERMISSION",
                "FAKE_READ",
                "FAKE_WRITE",
                "INVALID_PERMISSION",
                "NOT_A_REAL_PERMISSION",
                "RANDOM_ACCESS"
        );
    }
}
