package com.nexustel.common.client;

import com.nexustel.common.dto.PaymentView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "payment-service")
public interface PaymentClient {
    @GetMapping("/internal/payments")
    List<PaymentView> forInvoice(@RequestParam("invoiceId") String invoiceId);

    @GetMapping("/internal/payments/recent")
    List<PaymentView> recent(@RequestParam(value = "limit", defaultValue = "6") int limit);

    @GetMapping("/internal/payments/revenue")
    Map<String, Object> revenue();
}
