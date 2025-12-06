package com.netflix.streaming.repository;

import com.netflix.streaming.entity.StreamSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StreamSessionRepository extends JpaRepository<StreamSession, String> {
    Optional<StreamSession> findByUserIdAndVideoId(String userId, String videoId);
}
