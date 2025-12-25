package com.enterprise.broker.controller;

import com.enterprise.broker.dto.response.ApiResponse;
import com.enterprise.broker.entity.Notification;
import com.enterprise.broker.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Notification", description = "Trade alerts and confirmations")
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @PostMapping
    @Operation(summary = "Create a notification")
    public ResponseEntity<ApiResponse<Notification>> createNotification(
            @RequestParam String recipient,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam String notificationType,
            @RequestParam(required = false) String relatedTradeId) {
        Notification notification = notificationService.createNotification(
                recipient, subject, message, notificationType, relatedTradeId);
        return ResponseEntity.ok(ApiResponse.success("Notification created successfully", notification));
    }
    
    @GetMapping("/recipient/{recipient}")
    @Operation(summary = "Get notifications by recipient")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationsByRecipient(
            @PathVariable String recipient) {
        List<Notification> notifications = notificationService.getNotificationsByRecipient(recipient);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }
    
    @GetMapping("/unread")
    @Operation(summary = "Get unread notifications")
    public ResponseEntity<ApiResponse<List<Notification>>> getUnreadNotifications() {
        List<Notification> notifications = notificationService.getUnreadNotifications();
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }
    
    @PutMapping("/{notificationId}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<ApiResponse<Notification>> markAsRead(@PathVariable Long notificationId) {
        Notification notification = notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read", notification));
    }
}
