package com.netflix.auth.service;

import com.netflix.auth.dto.AdminProducerDto.*;
import com.netflix.auth.entity.AuditLog;
import com.netflix.auth.entity.ContentProducer;
import com.netflix.auth.entity.ContentProducer.ProducerStatus;
import com.netflix.auth.repository.ContentProducerRepository;
import com.netflix.common.event.NotificationEvent;
import com.netflix.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminProducerService {

    private static final String NOTIFICATION_TOPIC = "notification.events";
    
    private final ContentProducerRepository producerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public Page<ProducerResponse> getProducers(String status, Pageable pageable) {
        log.info("Fetching producers with status filter: {}, page: {}, size: {}", 
                status, pageable.getPageNumber(), pageable.getPageSize());
        
        Page<ContentProducer> producers;
        if (status != null && !status.isEmpty()) {
            producers = producerRepository.findByStatus(ProducerStatus.valueOf(status), pageable);
        } else {
            producers = producerRepository.findAll(pageable);
        }
        
        log.debug("Found {} producers matching criteria", producers.getTotalElements());
        return producers.map(this::mapToResponse);
    }

    public ProducerDetailResponse getProducer(String id) {
        log.info("Fetching producer details for id: {}", id);
        
        ContentProducer producer = producerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Producer not found with id: {}", id);
                    return new ResourceNotFoundException("Producer not found with id: " + id);
                });
        
        log.debug("Successfully retrieved producer: {} ({})", producer.getName(), producer.getEmail());
        return mapToDetailResponse(producer);
    }

    @Transactional
    public ProducerResponse createProducer(CreateProducerRequest request, String adminId, String adminEmail) {
        log.info("Creating new producer with email: {}, requested by admin: {}", 
                request.getEmail(), adminEmail);
        
        if (producerRepository.existsByEmail(request.getEmail())) {
            log.warn("Attempted to create producer with existing email: {}", request.getEmail());
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        String tempPassword = generateTemporaryPassword();
        
        ContentProducer producer = ContentProducer.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(tempPassword))
                .name(request.getName())
                .companyName(request.getCompanyName())
                .website(request.getWebsite())
                .description(request.getDescription())
                .status(ProducerStatus.PENDING)
                .build();

        producer = producerRepository.save(producer);
        log.info("Producer created successfully with id: {}", producer.getId());

        sendProducerInvitationEmail(producer, tempPassword);
        
        logProducerAction(adminId, adminEmail, "PRODUCER_CREATED", producer.getId(),
                Map.of("producerEmail", producer.getEmail(), "producerName", producer.getName()));
        
        return mapToResponse(producer);
    }

    @Transactional
    public ProducerResponse verifyProducer(String id, String adminId, String adminEmail) {
        log.info("Verifying producer id: {} by admin: {}", id, adminEmail);
        
        ContentProducer producer = producerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cannot verify - producer not found with id: {}", id);
                    return new ResourceNotFoundException("Producer not found with id: " + id);
                });
        
        ProducerStatus previousStatus = producer.getStatus();
        producer.setStatus(ProducerStatus.VERIFIED);
        producer.setVerifiedAt(LocalDateTime.now());
        producer.setVerifiedBy(adminId);
        
        producer = producerRepository.save(producer);
        log.info("Producer {} verified successfully. Status changed from {} to VERIFIED", 
                producer.getEmail(), previousStatus);
        
        sendProducerVerificationEmail(producer);
        
        logProducerAction(adminId, adminEmail, "PRODUCER_VERIFIED", producer.getId(),
                Map.of("producerEmail", producer.getEmail(), 
                       "previousStatus", previousStatus.name()));
        
        return mapToResponse(producer);
    }

    @Transactional
    public ProducerResponse suspendProducer(String id, String reason, String adminId, String adminEmail) {
        log.info("Suspending producer id: {} by admin: {}, reason: {}", id, adminEmail, reason);
        
        ContentProducer producer = producerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cannot suspend - producer not found with id: {}", id);
                    return new ResourceNotFoundException("Producer not found with id: " + id);
                });
        
        ProducerStatus previousStatus = producer.getStatus();
        producer.setStatus(ProducerStatus.SUSPENDED);
        producer = producerRepository.save(producer);
        
        log.info("Producer {} suspended. Status changed from {} to SUSPENDED. Reason: {}", 
                producer.getEmail(), previousStatus, reason);
        
        sendProducerSuspensionEmail(producer, reason);
        
        logProducerAction(adminId, adminEmail, "PRODUCER_SUSPENDED", producer.getId(),
                Map.of("producerEmail", producer.getEmail(),
                       "previousStatus", previousStatus.name(),
                       "suspensionReason", reason));
        
        return mapToResponse(producer);
    }

    @Transactional
    public ProducerResponse reactivateProducer(String id, String adminId, String adminEmail) {
        log.info("Reactivating producer id: {} by admin: {}", id, adminEmail);
        
        ContentProducer producer = producerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cannot reactivate - producer not found with id: {}", id);
                    return new ResourceNotFoundException("Producer not found with id: " + id);
                });
        
        ProducerStatus previousStatus = producer.getStatus();
        producer.setStatus(ProducerStatus.VERIFIED);
        producer = producerRepository.save(producer);
        
        log.info("Producer {} reactivated. Status changed from {} to VERIFIED", 
                producer.getEmail(), previousStatus);
        
        sendProducerReactivationEmail(producer);
        
        logProducerAction(adminId, adminEmail, "PRODUCER_REACTIVATED", producer.getId(),
                Map.of("producerEmail", producer.getEmail(),
                       "previousStatus", previousStatus.name()));
        
        return mapToResponse(producer);
    }

    @Transactional
    public ProducerResponse rejectProducer(String id, String reason, String adminId, String adminEmail) {
        log.info("Rejecting producer id: {} by admin: {}, reason: {}", id, adminEmail, reason);
        
        ContentProducer producer = producerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cannot reject - producer not found with id: {}", id);
                    return new ResourceNotFoundException("Producer not found with id: " + id);
                });
        
        ProducerStatus previousStatus = producer.getStatus();
        producer.setStatus(ProducerStatus.REJECTED);
        producer = producerRepository.save(producer);
        
        log.info("Producer {} rejected. Status changed from {} to REJECTED. Reason: {}", 
                producer.getEmail(), previousStatus, reason);
        
        sendProducerRejectionEmail(producer, reason);
        
        logProducerAction(adminId, adminEmail, "PRODUCER_REJECTED", producer.getId(),
                Map.of("producerEmail", producer.getEmail(),
                       "previousStatus", previousStatus.name(),
                       "rejectionReason", reason));
        
        return mapToResponse(producer);
    }

    private String generateTemporaryPassword() {
        return UUID.randomUUID().toString().substring(0, 12);
    }

    private void sendProducerInvitationEmail(ContentProducer producer, String tempPassword) {
        log.debug("Sending invitation email to producer: {}", producer.getEmail());
        
        try {
            NotificationEvent event = NotificationEvent.builder()
                    .notificationId(UUID.randomUUID().toString())
                    .userId(producer.getId())
                    .type("PRODUCER_INVITATION")
                    .title("Welcome to Netflix Producer Portal")
                    .message(String.format(
                            "Hello %s,\n\nYou have been invited to join Netflix as a content producer. " +
                            "Your temporary password is: %s\n\n" +
                            "Please login and change your password immediately.\n\n" +
                            "Best regards,\nNetflix Team",
                            producer.getName(), tempPassword))
                    .channels(new String[]{"EMAIL"})
                    .metadata(Map.of(
                            "producerEmail", producer.getEmail(),
                            "companyName", producer.getCompanyName() != null ? producer.getCompanyName() : ""
                    ))
                    .timestamp(Instant.now())
                    .build();
            
            kafkaTemplate.send(NOTIFICATION_TOPIC, producer.getId(), event);
            log.info("Invitation email sent successfully to producer: {}", producer.getEmail());
        } catch (Exception e) {
            log.error("Failed to send invitation email to producer: {}. Error: {}", 
                    producer.getEmail(), e.getMessage());
        }
    }

    private void sendProducerVerificationEmail(ContentProducer producer) {
        log.debug("Sending verification confirmation email to producer: {}", producer.getEmail());
        
        try {
            NotificationEvent event = NotificationEvent.builder()
                    .notificationId(UUID.randomUUID().toString())
                    .userId(producer.getId())
                    .type("PRODUCER_VERIFIED")
                    .title("Your Producer Account is Verified")
                    .message(String.format(
                            "Hello %s,\n\nCongratulations! Your Netflix Producer account has been verified. " +
                            "You can now start uploading content to our platform.\n\n" +
                            "Best regards,\nNetflix Team",
                            producer.getName()))
                    .channels(new String[]{"EMAIL", "IN_APP"})
                    .metadata(Map.of("producerEmail", producer.getEmail()))
                    .timestamp(Instant.now())
                    .build();
            
            kafkaTemplate.send(NOTIFICATION_TOPIC, producer.getId(), event);
            log.info("Verification email sent successfully to producer: {}", producer.getEmail());
        } catch (Exception e) {
            log.error("Failed to send verification email to producer: {}. Error: {}", 
                    producer.getEmail(), e.getMessage());
        }
    }

    private void sendProducerSuspensionEmail(ContentProducer producer, String reason) {
        log.debug("Sending suspension notification to producer: {}", producer.getEmail());
        
        try {
            NotificationEvent event = NotificationEvent.builder()
                    .notificationId(UUID.randomUUID().toString())
                    .userId(producer.getId())
                    .type("PRODUCER_SUSPENDED")
                    .title("Your Producer Account Has Been Suspended")
                    .message(String.format(
                            "Hello %s,\n\nYour Netflix Producer account has been suspended.\n\n" +
                            "Reason: %s\n\n" +
                            "If you believe this is an error, please contact our support team.\n\n" +
                            "Best regards,\nNetflix Team",
                            producer.getName(), reason))
                    .channels(new String[]{"EMAIL", "IN_APP"})
                    .metadata(Map.of(
                            "producerEmail", producer.getEmail(),
                            "suspensionReason", reason
                    ))
                    .timestamp(Instant.now())
                    .build();
            
            kafkaTemplate.send(NOTIFICATION_TOPIC, producer.getId(), event);
            log.info("Suspension notification sent to producer: {}", producer.getEmail());
        } catch (Exception e) {
            log.error("Failed to send suspension email to producer: {}. Error: {}", 
                    producer.getEmail(), e.getMessage());
        }
    }

    private void sendProducerReactivationEmail(ContentProducer producer) {
        log.debug("Sending reactivation notification to producer: {}", producer.getEmail());
        
        try {
            NotificationEvent event = NotificationEvent.builder()
                    .notificationId(UUID.randomUUID().toString())
                    .userId(producer.getId())
                    .type("PRODUCER_REACTIVATED")
                    .title("Your Producer Account Has Been Reactivated")
                    .message(String.format(
                            "Hello %s,\n\nGood news! Your Netflix Producer account has been reactivated. " +
                            "You can now continue uploading content to our platform.\n\n" +
                            "Best regards,\nNetflix Team",
                            producer.getName()))
                    .channels(new String[]{"EMAIL", "IN_APP"})
                    .metadata(Map.of("producerEmail", producer.getEmail()))
                    .timestamp(Instant.now())
                    .build();
            
            kafkaTemplate.send(NOTIFICATION_TOPIC, producer.getId(), event);
            log.info("Reactivation notification sent to producer: {}", producer.getEmail());
        } catch (Exception e) {
            log.error("Failed to send reactivation email to producer: {}. Error: {}", 
                    producer.getEmail(), e.getMessage());
        }
    }

    private void sendProducerRejectionEmail(ContentProducer producer, String reason) {
        log.debug("Sending rejection notification to producer: {}", producer.getEmail());
        
        try {
            NotificationEvent event = NotificationEvent.builder()
                    .notificationId(UUID.randomUUID().toString())
                    .userId(producer.getId())
                    .type("PRODUCER_REJECTED")
                    .title("Your Producer Application Has Been Rejected")
                    .message(String.format(
                            "Hello %s,\n\nWe regret to inform you that your Netflix Producer application has been rejected.\n\n" +
                            "Reason: %s\n\n" +
                            "If you believe this is an error or have questions, please contact our support team.\n\n" +
                            "Best regards,\nNetflix Team",
                            producer.getName(), reason))
                    .channels(new String[]{"EMAIL"})
                    .metadata(Map.of(
                            "producerEmail", producer.getEmail(),
                            "rejectionReason", reason
                    ))
                    .timestamp(Instant.now())
                    .build();
            
            kafkaTemplate.send(NOTIFICATION_TOPIC, producer.getId(), event);
            log.info("Rejection notification sent to producer: {}", producer.getEmail());
        } catch (Exception e) {
            log.error("Failed to send rejection email to producer: {}. Error: {}", 
                    producer.getEmail(), e.getMessage());
        }
    }

    private void logProducerAction(String adminId, String adminEmail, String action, 
                                    String producerId, Map<String, Object> details) {
        try {
            Map<String, Object> auditDetails = new HashMap<>(details);
            auditDetails.put("timestamp", LocalDateTime.now().toString());
            
            auditLogService.logAsync(
                    adminId,
                    adminEmail,
                    action,
                    AuditLog.EntityType.PRODUCER,
                    producerId,
                    auditDetails,
                    null,
                    null
            );
            log.debug("Audit log created for action: {} on producer: {}", action, producerId);
        } catch (Exception e) {
            log.error("Failed to create audit log for action: {} on producer: {}. Error: {}", 
                    action, producerId, e.getMessage());
        }
    }

    private ProducerResponse mapToResponse(ContentProducer producer) {
        long contentCount = getProducerContentCount(producer.getId());
        
        return ProducerResponse.builder()
                .id(producer.getId())
                .email(producer.getEmail())
                .name(producer.getName())
                .companyName(producer.getCompanyName())
                .status(producer.getStatus().name())
                .verifiedAt(producer.getVerifiedAt())
                .createdAt(producer.getCreatedAt())
                .contentCount(contentCount)
                .build();
    }

    private ProducerDetailResponse mapToDetailResponse(ContentProducer producer) {
        long contentCount = getProducerContentCount(producer.getId());
        long totalViews = getProducerTotalViews(producer.getId());
        
        return ProducerDetailResponse.builder()
                .id(producer.getId())
                .email(producer.getEmail())
                .name(producer.getName())
                .companyName(producer.getCompanyName())
                .website(producer.getWebsite())
                .description(producer.getDescription())
                .status(producer.getStatus().name())
                .verifiedAt(producer.getVerifiedAt())
                .verifiedBy(producer.getVerifiedBy())
                .createdAt(producer.getCreatedAt())
                .lastActive(producer.getLastActive())
                .contentCount(contentCount)
                .totalViews(totalViews)
                .build();
    }

    private long getProducerContentCount(String producerId) {
        log.trace("Fetching content count for producer: {}", producerId);
        return 0;
    }

    private long getProducerTotalViews(String producerId) {
        log.trace("Fetching total views for producer: {}", producerId);
        return 0;
    }
}
