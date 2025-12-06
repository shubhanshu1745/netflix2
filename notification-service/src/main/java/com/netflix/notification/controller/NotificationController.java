package com.netflix.notification.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.notification.entity.Notification;
import com.netflix.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/{userId}")
    public ApiResponse<Page<Notification>> getNotifications(@PathVariable String userId, Pageable pageable) {
        return ApiResponse.success(notificationService.getNotifications(userId, pageable), "Notifications retrieved");
    }

    @PutMapping("/{notificationId}/read")
    public ApiResponse<Notification> markAsRead(@PathVariable String notificationId) {
        return ApiResponse.success(notificationService.markAsRead(notificationId), "Marked as read");
    }
}
