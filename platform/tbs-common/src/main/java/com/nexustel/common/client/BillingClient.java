package com.nexustel.common.client;

import com.nexustel.common.dto.InvoiceView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "billing-service")
public interface BillingClient {
    @GetMapping("/internal/invoices/{id}")
    InvoiceView byId(@PathVariable("id") String id);

    @GetMapping("/internal/invoices")
    List<InvoiceView> forCustomer(@RequestParam("customerId") String customerId,
                                  @RequestParam(value = "limit", defaultValue = "5") int limit);

    @PostMapping("/internal/invoices/{id}/mark-paid")
    InvoiceView markPaid(@PathVariable("id") String id);

    @GetMapping("/internal/invoices/aggregate")
    Map<String, Object> aggregate();

    @GetMapping("/internal/invoices/recent")
    List<InvoiceView> recent(@RequestParam(value = "limit", defaultValue = "6") int limit);
}
