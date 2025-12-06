package com.netflix.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "viewing_history", schema = "user_schema")
public class ViewingHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String videoId;

    @Column(nullable = false)
    private LocalDateTime watchedAt;

    @Column(nullable = false)
    private Long duration; // seconds watched

    @Column(nullable = false)
    private Double completionPct; // 0.0 to 100.0

    @PrePersist
    protected void onCreate() {
        if (watchedAt == null) {
            watchedAt = LocalDateTime.now();
        }
    }
}
