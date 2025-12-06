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
@Table(name = "devices", schema = "user_schema")
public class Device {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String deviceType; // MOBILE, TABLET, TV, WEB

    @Column(nullable = false)
    private String deviceName;

    @Column(nullable = false)
    private LocalDateTime lastActiveAt;

    @PrePersist
    protected void onCreate() {
        if (lastActiveAt == null) {
            lastActiveAt = LocalDateTime.now();
        }
    }
}
