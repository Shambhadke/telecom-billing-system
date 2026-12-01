package com.nexustel.notification.seed;

import com.nexustel.common.DemoIds;
import com.nexustel.notification.entity.Notification;
import com.nexustel.notification.repo.NotificationRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "tbs.seed.enabled", havingValue = "true", matchIfMissing = true)
public class NotificationSeeder implements ApplicationRunner {
    private final NotificationRepository notifications;

    public NotificationSeeder(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (notifications.count() > 0) {
            return;
        }
        save(DemoIds.NOTIF_1, DemoIds.CUST_1, DemoIds.USER_1, "BILLING_REMINDER", "New Invoice Generated (INV10001)",
                "Your bill for period 2026-10 of ₹671 is due on 25 Oct 2026. Click to review and pay.", "IN_APP", false,
                Map.of("invoiceId", DemoIds.INV_10001), "2026-10-07T00:00:00Z");
        save(DemoIds.NOTIF_2, DemoIds.CUST_1, DemoIds.USER_1, "PAYMENT_CONFIRMATION", "Payment Received for INV10000",
                "Thank you! Your payment of ₹589 via UPI has been confirmed. Transaction ID: TXN-20260920-8812.", "EMAIL", true,
                Map.of(), "2026-09-20T00:00:00Z");
        save(DemoIds.NOTIF_3, DemoIds.CUST_2, DemoIds.USER_2, "USAGE_ALERT", "High 5G Data Usage Notice",
                "You have consumed 18.2 GB of your 25 GB monthly quota.", "SMS", false, Map.of(), "2026-10-03T00:00:00Z");
    }

    private void save(String id, String customerId, String userId, String type, String title, String message, String channel,
                      boolean read, Map<String, Object> metadata, String created) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setCustomerId(customerId);
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setChannel(channel);
        notification.setRead(read);
        notification.setMetadata(metadata);
        notification.setCreatedAt(Instant.parse(created));
        notification.setUpdatedAt(Instant.parse(created));
        notifications.save(notification);
    }
}
