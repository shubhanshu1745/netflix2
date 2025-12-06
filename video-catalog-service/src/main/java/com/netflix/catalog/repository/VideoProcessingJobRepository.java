package com.netflix.catalog.repository;

import com.netflix.catalog.entity.VideoProcessingJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VideoProcessingJobRepository extends JpaRepository<VideoProcessingJob, String> {
    
    Optional<VideoProcessingJob> findByVideoId(String videoId);
    
    List<VideoProcessingJob> findByStatus(String status);
    
    List<VideoProcessingJob> findByStatusIn(List<String> statuses);
    
    Optional<VideoProcessingJob> findByProcessingId(String processingId);
}
