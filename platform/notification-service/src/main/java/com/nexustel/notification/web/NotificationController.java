package com.nexustel.notification.web;

import com.nexustel.common.RequestAuth;
import com.nexustel.common.dto.NotificationView;
import com.nexustel.notification.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/api/reports/notifications")
    public Map<String, Object> list(HttpServletRequest request, @RequestParam(required = false) String customerId) {
        return Map.of("success", true, "data", notificationService.list(RequestAuth.role(request), RequestAuth.userId(request), customerId));
    }

    @PutMapping("/api/reports/notifications/{id}/read")
    public Map<String, Object> read(@PathVariable String id) {
        return Map.of("success", true, "data", notificationService.markRead(id));
    }
}
