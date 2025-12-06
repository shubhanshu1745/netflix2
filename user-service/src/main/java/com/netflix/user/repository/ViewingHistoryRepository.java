package com.netflix.user.repository;

import com.netflix.user.entity.ViewingHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ViewingHistoryRepository extends JpaRepository<ViewingHistory, String> {
    Page<ViewingHistory> findByUserIdOrderByWatchedAtDesc(String userId, Pageable pageable);
    List<ViewingHistory> findTop10ByUserIdOrderByWatchedAtDesc(String userId);
    int countByUserId(String userId);
}
