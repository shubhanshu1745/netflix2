package com.netflix.auth.repository;

import com.netflix.auth.entity.ContentProducer;
import com.netflix.auth.entity.ContentProducer.ProducerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ContentProducerRepository extends JpaRepository<ContentProducer, String> {
    Optional<ContentProducer> findByEmail(String email);
    Page<ContentProducer> findByStatus(ProducerStatus status, Pageable pageable);
    boolean existsByEmail(String email);
}
