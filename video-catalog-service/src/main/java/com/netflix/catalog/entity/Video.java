package com.netflix.catalog.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "videos", schema = "video_schema")
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "video_type")
    @Builder.Default
    private String type = "MOVIE"; // MOVIE, TV_SHOW, DOCUMENTARY

    private Integer releaseYear;

    private Integer duration; // seconds

    private String maturityRating;

    private String thumbnailUrl;

    private String hlsUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> genres;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "video_cast", columnDefinition = "jsonb")
    private List<String> cast;

    private String director;

    private Double rating;
    
    @Builder.Default
    private Long viewCount = 0L;

    @Column(name = "processing_status")
    @Builder.Default
    private String processingStatus = "PENDING"; // PENDING, PROCESSING, COMPLETED, FAILED

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        modifiedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }
}
