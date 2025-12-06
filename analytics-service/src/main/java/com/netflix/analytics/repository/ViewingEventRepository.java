package com.netflix.analytics.repository;

import com.netflix.analytics.entity.ViewingEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ViewingEventRepository extends JpaRepository<ViewingEventEntity, String> {
    Optional<ViewingEventEntity> findByMessageId(String messageId);
    
    List<ViewingEventEntity> findByVideoId(String videoId);
    
    List<ViewingEventEntity> findByUserId(String userId);
    
    @Query("SELECT COUNT(DISTINCT e.userId) FROM ViewingEventEntity e WHERE e.videoId = :videoId")
    long countUniqueViewersByVideoId(@Param("videoId") String videoId);
    
    @Query("SELECT AVG(e.duration) FROM ViewingEventEntity e WHERE e.videoId = :videoId AND e.eventType = 'COMPLETE'")
    Double getAverageWatchTimeByVideoId(@Param("videoId") String videoId);
    
    @Query("SELECT SUM(e.duration) FROM ViewingEventEntity e WHERE e.userId = :userId")
    Long getTotalWatchTimeByUserId(@Param("userId") String userId);
    
    // Dashboard aggregation queries (Requirements: 9.1, 9.2, 9.3, 9.5)
    List<ViewingEventEntity> findByTimestampBetween(Instant start, Instant end);
    
    List<ViewingEventEntity> findByVideoIdAndTimestampBetween(
        @Param("videoId") String videoId, 
        @Param("start") Instant start, 
        @Param("end") Instant end
    );
    
    @Query("SELECT COUNT(DISTINCT e.userId) FROM ViewingEventEntity e WHERE e.timestamp BETWEEN :start AND :end")
    long countUniqueViewersBetween(@Param("start") Instant start, @Param("end") Instant end);
    
    @Query("SELECT COUNT(e) FROM ViewingEventEntity e WHERE e.eventType = 'START' AND e.timestamp BETWEEN :start AND :end")
    long countViewsBetween(@Param("start") Instant start, @Param("end") Instant end);
}
