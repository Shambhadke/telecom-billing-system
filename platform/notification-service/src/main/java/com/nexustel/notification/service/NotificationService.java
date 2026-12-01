package com.nexustel.notification.service;

import com.nexustel.common.ApiException;
import com.nexustel.common.client.CustomerClient;
import com.nexustel.common.dto.NotificationView;
import com.nexustel.common.dto.PaymentCompletedEvent;
import com.nexustel.notification.entity.Notification;
import com.nexustel.notification.repo.NotificationRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final CustomerClient customerClient;

    public NotificationService(NotificationRepository notifications, CustomerClient customerClient) {
        this.notifications = notifications;
        this.customerClient = customerClient;
    }

    @KafkaListener(topics = "payment.completed", groupId = "notification-service")
    @Transactional
    public void onPayment(PaymentCompletedEvent event) {
        Notification notification = new Notification();
        notification.setCustomerId(event.customerId());
        notification.setUserId(event.userId());
        notification.setType("PAYMENT_CONFIRMATION");
        notification.setTitle("Payment Successful");
        notification.setMessage("Your payment of ₹" + trim(event.amount()) + " for invoice " + event.invoiceNumber()
                + " was processed successfully (Txn ID: " + event.transactionId() + ").");
        notification.setChannel("IN_APP");
        notification.setRead(false);
        notification.setMetadata(Map.of(
                "invoiceId", event.invoiceId(),
                "transactionId", event.transactionId(),
                "amount", event.amount()));
        notifications.save(notification);
    }

    public List<NotificationView> list(String role, String userId, String customerId) {
        String target = customerId;
        if ("CUSTOMER".equals(role)) {
            target = customerClient.byUser(userId).getId();
        }
        if (target == null || target.isBlank()) {
            return List.of();
        }
        return notifications.findTop30ByCustomerIdOrderByCreatedAtDesc(target).stream().map(this::toView).toList();
    }

    public NotificationView markRead(String id) {
        Notification notification = notifications.findById(id)
                .orElseThrow(() -> new ApiException(404, "Notification not found."));
        notification.setRead(true);
        notifications.save(notification);
        return toView(notification);
    }

    private NotificationView toView(Notification notification) {
        NotificationView view = new NotificationView();
        view.setId(notification.getId());
        view.setCustomerId(notification.getCustomerId());
        view.setUserId(notification.getUserId());
        view.setType(notification.getType());
        view.setTitle(notification.getTitle());
        view.setMessage(notification.getMessage());
        view.setChannel(notification.getChannel());
        view.setRead(notification.isRead());
        view.setMetadata(notification.getMetadata());
        view.setCreatedAt(notification.getCreatedAt());
        view.setUpdatedAt(notification.getUpdatedAt());
        return view;
    }

    private static String trim(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
