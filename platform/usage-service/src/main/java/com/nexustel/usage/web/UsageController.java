package com.nexustel.usage.web;

import com.nexustel.common.RequestAuth;
import com.nexustel.common.dto.UsageView;
import com.nexustel.usage.service.UsageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class UsageController {
    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @PostMapping("/api/usage")
    public ResponseEntity<Map<String, Object>> log(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        RequestAuth.requireRole(request, "ADMIN");
        return ResponseEntity.status(201).body(usageService.log(body));
    }

    @PostMapping("/api/usage/simulate")
    public ResponseEntity<Map<String, Object>> simulate(HttpServletRequest request, @RequestBody(required = false) Map<String, Object> body) {
        RequestAuth.requireRole(request, "ADMIN");
        Map<String, Object> payload = body == null ? Map.of() : body;
        return ResponseEntity.status(201).body(usageService.simulate(
                RequestAuth.role(request),
                RequestAuth.userId(request),
                payload.get("customerId") == null ? null : String.valueOf(payload.get("customerId")),
                payload.get("customerCode") == null ? null : String.valueOf(payload.get("customerCode"))));
    }

    @GetMapping("/api/usage")
    public Map<String, Object> list(HttpServletRequest request,
                                    @RequestParam(required = false) String customerId,
                                    @RequestParam(required = false) String type,
                                    @RequestParam(required = false) String startDate,
                                    @RequestParam(required = false) String endDate,
                                    @RequestParam(required = false) String billingPeriod,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int limit) {
        return usageService.list(RequestAuth.role(request), RequestAuth.userId(request), customerId, type, startDate, endDate, billingPeriod, page, limit);
    }

    @GetMapping("/api/usage/stats")
    public Map<String, Object> stats(HttpServletRequest request, @RequestParam(required = false) String customerId) {
        return usageService.stats(RequestAuth.role(request), RequestAuth.userId(request), customerId);
    }

    @GetMapping("/internal/usage")
    public List<UsageView> forPeriod(@RequestParam String customerId, @RequestParam String billingPeriod) {
        return usageService.forPeriod(customerId, billingPeriod);
    }

    @GetMapping("/internal/usage/recent")
    public List<UsageView> recent(@RequestParam String customerId, @RequestParam(defaultValue = "10") int limit) {
        return usageService.recent(customerId, limit);
    }

    @GetMapping("/internal/usage/summary")
    public Map<String, Object> summary(@RequestParam(required = false) String customerId) {
        return usageService.summary(customerId);
    }

    @PostMapping("/internal/usage/mark-billed")
    public void markBilled(@RequestParam String customerId, @RequestParam String billingPeriod) {
        usageService.markBilled(customerId, billingPeriod);
    }
}
