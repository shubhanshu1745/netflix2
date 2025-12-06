package com.netflix.user.repository;

import com.netflix.user.entity.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WatchlistRepository extends JpaRepository<Watchlist, String> {
    List<Watchlist> findByUserIdOrderByAddedAtDesc(String userId);
    Optional<Watchlist> findByUserIdAndVideoId(String userId, String videoId);
    void deleteByUserIdAndVideoId(String userId, String videoId);
    long countByUserId(String userId);
}
