package com.netflix.auth.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "content_producers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentProducer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String name;

    private String companyName;
    private String website;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProducerStatus status;

    private LocalDateTime verifiedAt;
    private String verifiedBy;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime lastActive;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = ProducerStatus.PENDING;
        }
    }

    public enum ProducerStatus {
        PENDING, VERIFIED, SUSPENDED, REJECTED
    }
}
