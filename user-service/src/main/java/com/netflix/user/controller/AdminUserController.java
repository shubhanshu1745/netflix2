package com.netflix.user.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.user.dto.AdminUserDto;
import com.netflix.user.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Admin User Controller - Provides user management operations for admins.
 * 
 * Endpoints:
 * - GET /api/v1/admin/users - List users with pagination
 * - GET /api/v1/admin/users/{id} - Get user details
 * - PUT /api/v1/admin/users/{id}/suspend - Suspend user
 * - PUT /api/v1/admin/users/{id}/activate - Activate user
 * 
 * Requirements: 3.1, 3.2, 3.3, 3.4, 3.5
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Slf4j
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * List all users with pagination and filtering.
     */
    @GetMapping
    public ApiResponse<AdminUserDto.UserListResponse> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String subscriptionType,
            @RequestParam(required = false) String search) {
        
        AdminUserDto.UserFilter filter = AdminUserDto.UserFilter.builder()
                .status(status)
                .subscriptionType(subscriptionType)
                .searchQuery(search)
                .build();
        
        log.info("Admin listing users - page: {}, size: {}, filter: {}", page, size, filter);
        return ApiResponse.success(
                adminUserService.listUsers(page, size, sortBy, sortDir, filter),
                "Users retrieved successfully"
        );
    }


    /**
     * Get user details by user ID.
     */
    @GetMapping("/{userId}")
    public ApiResponse<AdminUserDto.UserDetailResponse> getUserDetails(@PathVariable String userId) {
        log.info("Admin getting user details: {}", userId);
        return ApiResponse.success(
                adminUserService.getUserDetails(userId),
                "User details retrieved successfully"
        );
    }

    /**
     * Suspend a user account.
     */
    @PutMapping("/{userId}/suspend")
    public ApiResponse<AdminUserDto.UserResponse> suspendUser(
            @PathVariable String userId,
            @RequestBody AdminUserDto.SuspendRequest request) {
        log.info("Admin suspending user: {} - Reason: {}", userId, request.getReason());
        return ApiResponse.success(
                adminUserService.suspendUser(userId, request),
                "User suspended successfully"
        );
    }

    /**
     * Activate a suspended user account.
     */
    @PutMapping("/{userId}/activate")
    public ApiResponse<AdminUserDto.UserResponse> activateUser(@PathVariable String userId) {
        log.info("Admin activating user: {}", userId);
        return ApiResponse.success(
                adminUserService.activateUser(userId),
                "User activated successfully"
        );
    }

    /**
     * Search users by email, name, or user ID.
     */
    @GetMapping("/search")
    public ApiResponse<AdminUserDto.UserListResponse> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Admin searching users: {}", query);
        return ApiResponse.success(
                adminUserService.searchUsers(query, page, size),
                "Search results retrieved successfully"
        );
    }
}
