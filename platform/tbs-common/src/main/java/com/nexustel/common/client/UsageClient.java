package com.nexustel.common.client;

import com.nexustel.common.dto.UsageView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "usage-service")
public interface UsageClient {
    @GetMapping("/internal/usage")
    List<UsageView> forPeriod(@RequestParam("customerId") String customerId,
                              @RequestParam("billingPeriod") String billingPeriod);

    @GetMapping("/internal/usage/recent")
    List<UsageView> recent(@RequestParam("customerId") String customerId,
                           @RequestParam(value = "limit", defaultValue = "10") int limit);

    @GetMapping("/internal/usage/summary")
    Map<String, Object> summary(@RequestParam(value = "customerId", required = false) String customerId);

    @PostMapping("/internal/usage/mark-billed")
    void markBilled(@RequestParam("customerId") String customerId,
                    @RequestParam("billingPeriod") String billingPeriod);
}
