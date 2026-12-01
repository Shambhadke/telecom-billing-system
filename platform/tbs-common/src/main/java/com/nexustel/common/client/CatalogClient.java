package com.nexustel.common.client;

import com.nexustel.common.dto.PlanView;
import com.nexustel.common.dto.SubscriptionView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "catalog-service")
public interface CatalogClient {
    @PostMapping("/internal/subscriptions/default")
    SubscriptionView ensureDefault(@RequestBody Map<String, String> body);

    @GetMapping("/internal/subscriptions/active/{customerId}")
    SubscriptionView active(@PathVariable("customerId") String customerId);

    @GetMapping("/internal/subscriptions/active")
    List<SubscriptionView> allActive();

    @GetMapping("/internal/plans/{id}")
    PlanView plan(@PathVariable("id") String id);

    @GetMapping("/internal/catalog/counts")
    Map<String, Long> counts();
}
