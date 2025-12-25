package com.enterprise.broker.repository;

import com.enterprise.broker.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipient(String recipient);
    List<Notification> findByRelatedTradeId(String tradeId);
    List<Notification> findByIsReadFalse();
    List<Notification> findByIsSentFalse();
}
