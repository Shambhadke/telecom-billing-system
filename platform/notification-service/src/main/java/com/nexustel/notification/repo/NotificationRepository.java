package com.nexustel.notification.repo;

import com.nexustel.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findTop30ByCustomerIdOrderByCreatedAtDesc(String customerId);
}
