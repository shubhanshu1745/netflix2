package com.netflix.catalog.repository;

import com.netflix.catalog.entity.ProducerVideoSubmission;
import com.netflix.catalog.entity.ProducerVideoSubmission.SubmissionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProducerVideoSubmissionRepository extends JpaRepository<ProducerVideoSubmission, String> {
    Page<ProducerVideoSubmission> findByProducerId(String producerId, Pageable pageable);
    Page<ProducerVideoSubmission> findByStatus(SubmissionStatus status, Pageable pageable);
    Page<ProducerVideoSubmission> findByProducerIdAndStatus(String producerId, SubmissionStatus status, Pageable pageable);
    List<ProducerVideoSubmission> findByStatusOrderBySubmittedAtAsc(SubmissionStatus status);
    long countByProducerId(String producerId);
    long countByProducerIdAndStatus(String producerId, SubmissionStatus status);
}
