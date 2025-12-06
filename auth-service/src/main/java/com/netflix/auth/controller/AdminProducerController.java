package com.netflix.auth.controller;

import com.netflix.auth.dto.AdminProducerDto.*;
import com.netflix.auth.service.AdminProducerService;
import com.netflix.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/producers")
@RequiredArgsConstructor
@Slf4j
public class AdminProducerController {

    private final AdminProducerService adminProducerService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProducerResponse>>> getProducers(
            @RequestParam(required = false) String status,
            Pageable pageable) {
        log.info("GET /api/v1/admin/producers - status: {}, page: {}", status, pageable.getPageNumber());
        Page<ProducerResponse> producers = adminProducerService.getProducers(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(producers, "Producers retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProducerDetailResponse>> getProducer(@PathVariable String id) {
        log.info("GET /api/v1/admin/producers/{}", id);
        ProducerDetailResponse producer = adminProducerService.getProducer(id);
        return ResponseEntity.ok(ApiResponse.success(producer, "Producer retrieved successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProducerResponse>> createProducer(
            @RequestHeader("X-Admin-Id") String adminId,
            @RequestHeader(value = "X-Admin-Email", required = false) String adminEmail,
            @Valid @RequestBody CreateProducerRequest request) {
        log.info("POST /api/v1/admin/producers - adminId: {}, creating producer: {}", adminId, request.getEmail());
        ProducerResponse producer = adminProducerService.createProducer(request, adminId, adminEmail);
        return ResponseEntity.ok(ApiResponse.success(producer, "Producer created successfully"));
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<ProducerResponse>> verifyProducer(
            @PathVariable String id,
            @RequestHeader("X-Admin-Id") String adminId,
            @RequestHeader(value = "X-Admin-Email", required = false) String adminEmail) {
        log.info("PUT /api/v1/admin/producers/{}/verify - adminId: {}", id, adminId);
        ProducerResponse producer = adminProducerService.verifyProducer(id, adminId, adminEmail);
        return ResponseEntity.ok(ApiResponse.success(producer, "Producer verified successfully"));
    }

    @PutMapping("/{id}/suspend")
    public ResponseEntity<ApiResponse<ProducerResponse>> suspendProducer(
            @PathVariable String id,
            @RequestHeader("X-Admin-Id") String adminId,
            @RequestHeader(value = "X-Admin-Email", required = false) String adminEmail,
            @Valid @RequestBody SuspendProducerRequest request) {
        log.info("PUT /api/v1/admin/producers/{}/suspend - adminId: {}, reason: {}", id, adminId, request.getReason());
        ProducerResponse producer = adminProducerService.suspendProducer(id, request.getReason(), adminId, adminEmail);
        return ResponseEntity.ok(ApiResponse.success(producer, "Producer suspended successfully"));
    }

    @PutMapping("/{id}/reactivate")
    public ResponseEntity<ApiResponse<ProducerResponse>> reactivateProducer(
            @PathVariable String id,
            @RequestHeader("X-Admin-Id") String adminId,
            @RequestHeader(value = "X-Admin-Email", required = false) String adminEmail) {
        log.info("PUT /api/v1/admin/producers/{}/reactivate - adminId: {}", id, adminId);
        ProducerResponse producer = adminProducerService.reactivateProducer(id, adminId, adminEmail);
        return ResponseEntity.ok(ApiResponse.success(producer, "Producer reactivated successfully"));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<ProducerResponse>> rejectProducer(
            @PathVariable String id,
            @RequestHeader("X-Admin-Id") String adminId,
            @RequestHeader(value = "X-Admin-Email", required = false) String adminEmail,
            @Valid @RequestBody SuspendProducerRequest request) {
        log.info("PUT /api/v1/admin/producers/{}/reject - adminId: {}, reason: {}", id, adminId, request.getReason());
        ProducerResponse producer = adminProducerService.rejectProducer(id, request.getReason(), adminId, adminEmail);
        return ResponseEntity.ok(ApiResponse.success(producer, "Producer rejected successfully"));
    }
}
