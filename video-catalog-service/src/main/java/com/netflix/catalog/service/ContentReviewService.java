package com.netflix.catalog.service;

import com.netflix.catalog.dto.ContentReviewDto.*;
import com.netflix.catalog.entity.ProducerVideoSubmission;
import com.netflix.catalog.entity.ProducerVideoSubmission.SubmissionStatus;
import com.netflix.catalog.entity.Video;
import com.netflix.catalog.repository.ProducerVideoSubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ContentReviewService {

    private final ProducerVideoSubmissionRepository submissionRepository;

    public Page<SubmissionResponse> getReviewQueue(Pageable pageable) {
        return submissionRepository.findByStatus(SubmissionStatus.PENDING_REVIEW, pageable)
                .map(this::mapToResponse);
    }

    public SubmissionDetailResponse getSubmission(String id) {
        ProducerVideoSubmission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
        return mapToDetailResponse(submission);
    }

    @Transactional
    public SubmissionResponse approveContent(String id, String adminId) {
        ProducerVideoSubmission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        if (submission.getStatus() != SubmissionStatus.PENDING_REVIEW) {
            throw new RuntimeException("Submission is not pending review");
        }

        submission.setStatus(SubmissionStatus.APPROVED);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setReviewedBy(adminId);

        // Publish the video
        Video video = submission.getVideo();
        if (video != null) {
            video.setActive(true);
            video.setProcessingStatus("COMPLETED");
        }

        submission = submissionRepository.save(submission);
        // TODO: Send notification to producer
        return mapToResponse(submission);
    }

    @Transactional
    public SubmissionResponse rejectContent(String id, String adminId, String reason) {
        ProducerVideoSubmission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        if (submission.getStatus() != SubmissionStatus.PENDING_REVIEW) {
            throw new RuntimeException("Submission is not pending review");
        }

        submission.setStatus(SubmissionStatus.REJECTED);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setReviewedBy(adminId);
        submission.setRejectionReason(reason);

        submission = submissionRepository.save(submission);
        // TODO: Send notification to producer with rejection reason
        return mapToResponse(submission);
    }

    private SubmissionResponse mapToResponse(ProducerVideoSubmission submission) {
        Video video = submission.getVideo();
        return SubmissionResponse.builder()
                .id(submission.getId())
                .producerId(submission.getProducerId())
                .producerName("") // TODO: Fetch from auth service
                .videoId(video != null ? video.getId() : null)
                .videoTitle(video != null ? video.getTitle() : null)
                .status(submission.getStatus().name())
                .submittedAt(submission.getSubmittedAt())
                .reviewedAt(submission.getReviewedAt())
                .reviewedBy(submission.getReviewedBy())
                .build();
    }

    private SubmissionDetailResponse mapToDetailResponse(ProducerVideoSubmission submission) {
        Video video = submission.getVideo();
        VideoInfo videoInfo = null;
        if (video != null) {
            videoInfo = VideoInfo.builder()
                    .id(video.getId())
                    .title(video.getTitle())
                    .description(video.getDescription())
                    .type(video.getType())
                    .releaseYear(video.getReleaseYear() != null ? video.getReleaseYear() : 0)
                    .duration(video.getDuration() != null ? video.getDuration() : 0)
                    .maturityRating(video.getMaturityRating())
                    .thumbnailUrl(video.getThumbnailUrl())
                    .previewUrl(video.getHlsUrl())
                    .build();
        }

        return SubmissionDetailResponse.builder()
                .id(submission.getId())
                .producerId(submission.getProducerId())
                .producerName("") // TODO: Fetch from auth service
                .video(videoInfo)
                .status(submission.getStatus().name())
                .submittedAt(submission.getSubmittedAt())
                .reviewedAt(submission.getReviewedAt())
                .reviewedBy(submission.getReviewedBy())
                .rejectionReason(submission.getRejectionReason())
                .build();
    }
}
