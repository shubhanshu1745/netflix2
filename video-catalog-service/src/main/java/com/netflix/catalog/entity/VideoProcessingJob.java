package com.netflix.catalog.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity to track video processing jobs.
 * Stores processing status, progress, and results.
 */
@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "video_processing_jobs", schema = "video_schema")
public class VideoProcessingJob {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(name = "video_id", nullable = false)
    private String videoId;
    
    @Column(name = "processing_id")
    private String processingId; // ID from processing service
    
    @Column(nullable = false)
    @Builder.Default
    private String status = "PENDING"; // PENDING, UPLOADING, PROCESSING, COMPLETED, FAILED
    
    @Builder.Default
    private Integer progress = 0; // 0-100
    
    @Column(name = "hls_url")
    private String hlsUrl;
    
    @Column(name = "error_message", length = 2000)
    private String errorMessage;
    
    @Column(name = "source_file_path")
    private String sourceFilePath;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
