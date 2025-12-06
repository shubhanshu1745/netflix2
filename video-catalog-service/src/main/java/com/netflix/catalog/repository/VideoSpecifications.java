package com.netflix.catalog.repository;

import com.netflix.catalog.entity.Video;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

/**
 * JPA Specifications for dynamic video queries.
 * Used by admin video search and filter functionality.
 */
public class VideoSpecifications {

    public static Specification<Video> hasStatus(String status) {
        return (root, query, cb) -> {
            if (status == null || status.isEmpty()) {
                return cb.conjunction();
            }
            return switch (status.toUpperCase()) {
                case "ACTIVE" -> cb.equal(root.get("active"), true);
                case "INACTIVE" -> cb.equal(root.get("active"), false);
                case "PROCESSING" -> cb.equal(root.get("processingStatus"), "PROCESSING");
                case "PENDING" -> cb.equal(root.get("processingStatus"), "PENDING");
                case "COMPLETED" -> cb.equal(root.get("processingStatus"), "COMPLETED");
                case "FAILED" -> cb.equal(root.get("processingStatus"), "FAILED");
                default -> cb.conjunction();
            };
        };
    }

    public static Specification<Video> hasType(String type) {
        return (root, query, cb) -> {
            if (type == null || type.isEmpty()) {
                return cb.conjunction();
            }
            return cb.equal(root.get("type"), type.toUpperCase());
        };
    }

    public static Specification<Video> createdBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, cb) -> {
            if (startDate == null && endDate == null) {
                return cb.conjunction();
            }
            if (startDate != null && endDate != null) {
                return cb.between(root.get("createdAt"), startDate, endDate);
            }
            if (startDate != null) {
                return cb.greaterThanOrEqualTo(root.get("createdAt"), startDate);
            }
            return cb.lessThanOrEqualTo(root.get("createdAt"), endDate);
        };
    }

    public static Specification<Video> searchByTitleOrDescription(String searchQuery) {
        return (root, query, cb) -> {
            if (searchQuery == null || searchQuery.isEmpty()) {
                return cb.conjunction();
            }
            String pattern = "%" + searchQuery.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            );
        };
    }

    public static Specification<Video> hasMaturityRating(String maturityRating) {
        return (root, query, cb) -> {
            if (maturityRating == null || maturityRating.isEmpty()) {
                return cb.conjunction();
            }
            return cb.equal(root.get("maturityRating"), maturityRating);
        };
    }

    public static Specification<Video> hasReleaseYear(Integer releaseYear) {
        return (root, query, cb) -> {
            if (releaseYear == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("releaseYear"), releaseYear);
        };
    }
}
