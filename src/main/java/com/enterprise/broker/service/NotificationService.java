package com.enterprise.broker.service;

import com.enterprise.broker.entity.Notification;
import com.enterprise.broker.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    @Transactional
    public Notification createNotification(String recipient, String subject, String message, 
                                          String notificationType, String relatedTradeId) {
        Notification notification = Notification.builder()
                .recipient(recipient)
                .subject(subject)
                .message(message)
                .notificationType(notificationType)
                .relatedTradeId(relatedTradeId)
                .isRead(false)
                .isSent(false)
                .build();
        
        return notificationRepository.save(notification);
    }
    
    public List<Notification> getNotificationsByRecipient(String recipient) {
        return notificationRepository.findByRecipient(recipient);
    }
    
    public List<Notification> getUnreadNotifications() {
        return notificationRepository.findByIsReadFalse();
    }
    
    @Transactional
    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        notification.setRead(true);
        return notificationRepository.save(notification);
    }
    
    @Transactional
    public Notification markAsSent(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        notification.setSent(true);
        return notificationRepository.save(notification);
    }
}
