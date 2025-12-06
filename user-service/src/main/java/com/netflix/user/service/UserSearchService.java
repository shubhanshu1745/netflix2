package com.netflix.user.service;

import com.netflix.user.dto.AdminUserDto.UserSearchRequest;
import com.netflix.user.dto.AdminUserDto.UserResponse;
import com.netflix.user.entity.UserProfile;
import com.netflix.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for advanced user search functionality.
 * Supports searching by email, name, or user ID with filtering by status and subscription type.
 * Requirements: 3.2
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserSearchService {

    private final UserProfileRepository userRepository;

    /**
     * Search users with advanced filtering options.
     */
    public Page<UserResponse> searchUsers(UserSearchRequest request, Pageable pageable) {
        log.info("Searching users with criteria: {}", request);
        Specification<UserProfile> spec = buildSpecification(request);
        return userRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    private Specification<UserProfile> buildSpecification(UserSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Search by email, name, or userId
            if (request.getSearch() != null && !request.getSearch().isEmpty()) {
                String searchPattern = "%" + request.getSearch().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("email")), searchPattern),
                    cb.like(cb.lower(root.get("name")), searchPattern),
                    cb.like(cb.lower(root.get("userId")), searchPattern)
                ));
            }

            // Filter by status
            if (request.getStatus() != null && !request.getStatus().isEmpty()) {
                predicates.add(cb.equal(root.get("status"), request.getStatus()));
            }

            // Filter by subscription type
            if (request.getSubscriptionType() != null && !request.getSubscriptionType().isEmpty()) {
                predicates.add(cb.equal(root.get("subscriptionType"), request.getSubscriptionType()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private UserResponse mapToResponse(UserProfile user) {
        return UserResponse.builder()
                .id(user.getId())
                .userId(user.getUserId())
                .email(user.getEmail())
                .name(user.getName())
                .status(user.getStatus())
                .subscriptionType(user.getSubscriptionType())
                .createdAt(user.getCreatedAt())
                .lastActive(user.getLastActive())
                .build();
    }
}
