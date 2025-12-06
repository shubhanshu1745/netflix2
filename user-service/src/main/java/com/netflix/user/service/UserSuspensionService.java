package com.netflix.user.service;

import com.netflix.common.exception.ResourceNotFoundException;
import com.netflix.user.dto.AdminUserDto.SuspendRequest;
import com.netflix.user.entity.UserProfile;
import com.netflix.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Service for user suspension operations with session invalidation.
 * Requirements: 3.4
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserSuspensionService {

    private final UserProfileRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String SESSION_PREFIX = "session:user:";
    private static final String TOKEN_PREFIX = "token:user:";

    /**
     * Suspend a user account and invalidate all active sessions.
     */
    @Transactional
    public UserProfile suspendUser(String userId, SuspendRequest request) {
        UserProfile user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setStatus("SUSPENDED");
        user.setSuspendedAt(LocalDateTime.now());
        user.setSuspensionReason(request.getReason());

        user = userRepository.save(user);

        // Invalidate all active sessions in Redis
        invalidateUserSessions(userId);

        log.info("User {} suspended. Reason: {}", userId, request.getReason());
        return user;
    }

    /**
     * Activate a suspended user account.
     */
    @Transactional
    public UserProfile activateUser(String userId) {
        UserProfile user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setStatus("ACTIVE");
        user.setSuspendedAt(null);
        user.setSuspensionReason(null);

        user = userRepository.save(user);
        log.info("User {} activated", userId);
        return user;
    }

    /**
     * Invalidate all active sessions for a user in Redis.
     * This ensures suspended users are immediately logged out.
     */
    private void invalidateUserSessions(String userId) {
        try {
            // Invalidate session keys
            String sessionPattern = SESSION_PREFIX + userId + ":*";
            Set<String> sessionKeys = redisTemplate.keys(sessionPattern);
            if (sessionKeys != null && !sessionKeys.isEmpty()) {
                redisTemplate.delete(sessionKeys);
                log.info("Invalidated {} session keys for user {}", sessionKeys.size(), userId);
            }

            // Invalidate token keys
            String tokenPattern = TOKEN_PREFIX + userId + ":*";
            Set<String> tokenKeys = redisTemplate.keys(tokenPattern);
            if (tokenKeys != null && !tokenKeys.isEmpty()) {
                redisTemplate.delete(tokenKeys);
                log.info("Invalidated {} token keys for user {}", tokenKeys.size(), userId);
            }

            // Also invalidate any refresh tokens
            String refreshPattern = "refresh:" + userId + ":*";
            Set<String> refreshKeys = redisTemplate.keys(refreshPattern);
            if (refreshKeys != null && !refreshKeys.isEmpty()) {
                redisTemplate.delete(refreshKeys);
                log.info("Invalidated {} refresh tokens for user {}", refreshKeys.size(), userId);
            }
        } catch (Exception e) {
            log.error("Failed to invalidate sessions for user {}: {}", userId, e.getMessage());
        }
    }
}
