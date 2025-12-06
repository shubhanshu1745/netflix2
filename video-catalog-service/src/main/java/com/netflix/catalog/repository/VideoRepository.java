package com.netflix.catalog.repository;

import com.netflix.catalog.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface VideoRepository extends JpaRepository<Video, String>, JpaSpecificationExecutor<Video> {
    Page<Video> findByActiveTrue(Pageable pageable);

    @Query(value = "SELECT * FROM video_schema.videos WHERE active = true AND genres @> CAST(:genre AS jsonb) ORDER BY release_year DESC", nativeQuery = true)
    Page<Video> findByGenreOrderByReleaseYearDesc(@Param("genre") String genre, Pageable pageable);

    Optional<Video> findByIdAndActiveTrue(String id);
    
    Page<Video> findByActiveTrueOrderByViewCountDesc(Pageable pageable);
    
    Page<Video> findByActiveTrueOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Video> findByActiveTrueOrderByRatingDesc(Pageable pageable);
    
    // Admin queries - include all videos (active and inactive)
    Page<Video> findByActive(Boolean active, Pageable pageable);
    
    Page<Video> findByProcessingStatus(String processingStatus, Pageable pageable);
    
    Page<Video> findByType(String type, Pageable pageable);
    
    @Query("SELECT v FROM Video v WHERE v.createdAt BETWEEN :startDate AND :endDate")
    Page<Video> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                        @Param("endDate") LocalDateTime endDate, 
                                        Pageable pageable);
    
    @Query("SELECT v FROM Video v WHERE LOWER(v.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(v.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Video> searchByTitleOrDescription(@Param("query") String query, Pageable pageable);
    
    long countByActive(Boolean active);
    
    long countByProcessingStatus(String processingStatus);
    
    // Count videos by genre/category (for admin category management)
    @Query(value = "SELECT COUNT(*) FROM video_schema.videos WHERE active = true AND genres @> CAST(:genre AS jsonb)", nativeQuery = true)
    long countByGenre(@Param("genre") String genre);
}
