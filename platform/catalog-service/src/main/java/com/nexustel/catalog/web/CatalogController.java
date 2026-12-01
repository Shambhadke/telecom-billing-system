package com.nexustel.catalog.web;

import com.nexustel.common.RequestAuth;
import com.nexustel.common.dto.PlanView;
import com.nexustel.common.dto.SubscriptionView;
import com.nexustel.catalog.service.CatalogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class CatalogController {
    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/api/plans")
    public Map<String, Object> plans() {
        return catalogService.listPlans();
    }

    @PostMapping("/api/plans")
    public ResponseEntity<Map<String, Object>> create(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        RequestAuth.requireRole(request, "ADMIN");
        return ResponseEntity.status(201).body(catalogService.create(body));
    }

    @PutMapping("/api/plans/{id}")
    public Map<String, Object> update(HttpServletRequest request, @PathVariable String id, @RequestBody Map<String, Object> body) {
        RequestAuth.requireRole(request, "ADMIN");
        return catalogService.update(id, body);
    }

    @PostMapping("/api/plans/subscribe")
    public ResponseEntity<Map<String, Object>> subscribe(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        String customerId = body.get("customerId") == null ? null : String.valueOf(body.get("customerId"));
        String planId = body.get("planId") == null ? null : String.valueOf(body.get("planId"));
        return ResponseEntity.status(201).body(catalogService.subscribe(
                RequestAuth.role(request), RequestAuth.userId(request), customerId, planId));
    }

    @PostMapping("/internal/subscriptions/default")
    public SubscriptionView ensureDefault(@RequestBody Map<String, String> body) {
        return catalogService.ensureDefault(body.get("customerId"));
    }

    @GetMapping("/internal/subscriptions/active/{customerId}")
    public SubscriptionView active(@PathVariable String customerId) {
        return catalogService.active(customerId);
    }

    @GetMapping("/internal/subscriptions/active")
    public List<SubscriptionView> allActive() {
        return catalogService.allActive();
    }

    @GetMapping("/internal/plans/{id}")
    public PlanView plan(@PathVariable String id) {
        return catalogService.plan(id);
    }

    @GetMapping("/internal/catalog/counts")
    public Map<String, Long> counts() {
        return catalogService.counts();
    }
}
