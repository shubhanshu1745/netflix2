package com.netflix.catalog.controller;

import com.netflix.catalog.dto.ContentReviewDto.*;
import com.netflix.catalog.service.ContentReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/review")
@RequiredArgsConstructor
public class ContentReviewController {

    private final ContentReviewService contentReviewService;

    @GetMapping("/queue")
    public ResponseEntity<Page<SubmissionResponse>> getReviewQueue(Pageable pageable) {
        return ResponseEntity.ok(contentReviewService.getReviewQueue(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubmissionDetailResponse> getSubmission(@PathVariable String id) {
        return ResponseEntity.ok(contentReviewService.getSubmission(id));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<SubmissionResponse> approveContent(
            @PathVariable String id,
            @RequestHeader("X-Admin-Id") String adminId) {
        return ResponseEntity.ok(contentReviewService.approveContent(id, adminId));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<SubmissionResponse> rejectContent(
            @PathVariable String id,
            @RequestHeader("X-Admin-Id") String adminId,
            @Valid @RequestBody RejectContentRequest request) {
        return ResponseEntity.ok(contentReviewService.rejectContent(id, adminId, request.getReason()));
    }
}
