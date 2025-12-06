package com.netflix.user.service;

import com.netflix.common.exception.ResourceNotFoundException;
import com.netflix.user.dto.AdminUserDto;
import com.netflix.user.entity.UserProfile;
import com.netflix.user.repository.UserProfileRepository;
import com.netflix.user.repository.ViewingHistoryRepository;
import com.netflix.user.repository.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Service for admin user management operations.
 * Requirements: 3.1, 3.2, 3.3, 3.4, 3.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminUserService {

    private final UserProfileRepository userProfileRepository;
    private final ViewingHistoryRepository viewingHistoryRepository;
    private final WatchlistRepository watchlistRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String USER_SESSION_PREFIX = "user:session:";

    /**
     * List users with pagination and filtering.
     */
    public AdminUserDto.UserListResponse listUsers(int page, int size, String sortBy, 
                                                    String sortDir, AdminUserDto.UserFilter filter) {
        Sort sort = Sort.by(sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                           sortBy != null ? sortBy : "createdAt");
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<UserProfile> userPage;
        
        if (filter != null && filter.getSearchQuery() != null && !filter.getSearchQuery().isEmpty()) {
            userPage = userProfileRepository.searchByEmailOrNameOrUserId(filter.getSearchQuery(), pageable);
        } else if (filter != null && filter.getStatus() != null) {
            userPage = userProfileRepository.findByStatus(filter.getStatus(), pageable);
        } else {
            userPage = userProfileRepository.findAll(pageable);
        }

        
        return AdminUserDto.UserListResponse.builder()
                .users(userPage.getContent().stream().map(this::toUserResponse).toList())
                .totalCount(userPage.getTotalElements())
                .page(page)
                .pageSize(size)
                .totalPages(userPage.getTotalPages())
                .build();
    }

    /**
     * Get user details by ID.
     */
    public AdminUserDto.UserDetailResponse getUserDetails(String userId) {
        UserProfile user = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        
        int watchHistoryCount = viewingHistoryRepository.countByUserId(userId);
        long watchlistCount = watchlistRepository.countByUserId(userId);
        
        return AdminUserDto.UserDetailResponse.builder()
                .id(user.getId())
                .userId(user.getUserId())
                .email(user.getEmail())
                .name(user.getName())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .subscriptionType(user.getSubscriptionType())
                .suspensionReason(user.getSuspensionReason())
                .suspendedAt(user.getSuspendedAt())
                .createdAt(user.getCreatedAt())
                .lastActive(user.getLastActive())
                .watchHistoryCount(watchHistoryCount)
                .watchlistCount(watchlistCount)
                .recentActivity(new ArrayList<>()) // Could be populated from viewing history
                .build();
    }

    /**
     * Suspend a user account.
     */
    @Transactional
    public AdminUserDto.UserResponse suspendUser(String userId, AdminUserDto.SuspendRequest request) {
        UserProfile user = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        
        user.setStatus("SUSPENDED");
        user.setSuspensionReason(request.getReason());
        user.setSuspendedAt(LocalDateTime.now());
        
        UserProfile saved = userProfileRepository.save(user);
        
        // Invalidate all active sessions for this user
        invalidateUserSessions(userId);
        
        log.info("User {} suspended. Reason: {}", userId, request.getReason());
        
        return toUserResponse(saved);
    }

    /**
     * Activate a suspended user account.
     */
    @Transactional
    public AdminUserDto.UserResponse activateUser(String userId) {
        UserProfile user = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        
        user.setStatus("ACTIVE");
        user.setSuspensionReason(null);
        user.setSuspendedAt(null);
        
        UserProfile saved = userProfileRepository.save(user);
        
        log.info("User {} activated", userId);
        
        return toUserResponse(saved);
    }


    /**
     * Invalidate all active sessions for a user in Redis.
     */
    private void invalidateUserSessions(String userId) {
        try {
            String pattern = USER_SESSION_PREFIX + userId + ":*";
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("Invalidated {} sessions for user {}", keys.size(), userId);
            }
        } catch (Exception e) {
            log.warn("Failed to invalidate sessions for user {}: {}", userId, e.getMessage());
        }
    }

    /**
     * Search users by email, name, or user ID.
     */
    public AdminUserDto.UserListResponse searchUsers(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserProfile> userPage = userProfileRepository.searchByEmailOrNameOrUserId(query, pageable);
        
        return AdminUserDto.UserListResponse.builder()
                .users(userPage.getContent().stream().map(this::toUserResponse).toList())
                .totalCount(userPage.getTotalElements())
                .page(page)
                .pageSize(size)
                .totalPages(userPage.getTotalPages())
                .build();
    }

    private AdminUserDto.UserResponse toUserResponse(UserProfile user) {
        int watchHistoryCount = 0;
        long watchlistCount = 0;
        
        try {
            watchHistoryCount = viewingHistoryRepository.countByUserId(user.getUserId());
            watchlistCount = watchlistRepository.countByUserId(user.getUserId());
        } catch (Exception e) {
            log.warn("Failed to get counts for user {}: {}", user.getUserId(), e.getMessage());
        }
        
        return AdminUserDto.UserResponse.builder()
                .id(user.getId())
                .userId(user.getUserId())
                .email(user.getEmail())
                .name(user.getName())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .subscriptionType(user.getSubscriptionType())
                .createdAt(user.getCreatedAt())
                .lastActive(user.getLastActive())
                .watchHistoryCount(watchHistoryCount)
                .watchlistCount(watchlistCount)
                .build();
    }
}
