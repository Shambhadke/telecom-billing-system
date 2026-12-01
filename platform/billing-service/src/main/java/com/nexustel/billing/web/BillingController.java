package com.nexustel.billing.web;

import com.nexustel.common.ApiException;
import com.nexustel.common.RequestAuth;
import com.nexustel.common.client.CustomerClient;
import com.nexustel.common.dto.InvoiceView;
import com.nexustel.billing.service.BillingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class BillingController {
    private final BillingService billingService;
    private final CustomerClient customerClient;

    public BillingController(BillingService billingService, CustomerClient customerClient) {
        this.billingService = billingService;
        this.customerClient = customerClient;
    }

    @PostMapping("/api/billing/preview")
    public Map<String, Object> preview(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        String customerId = text(body.get("customerId"));
        if ("CUSTOMER".equals(RequestAuth.role(request))) {
            customerId = customerClient.byUser(RequestAuth.userId(request)).getId();
        }
        String period = text(body.get("billingPeriod"));
        if (customerId == null || period == null) {
            throw new ApiException(400, "Please provide customerId and billingPeriod.");
        }
        return billingService.preview(customerId, period);
    }

    @PostMapping("/api/billing/generate")
    public ResponseEntity<Map<String, Object>> generate(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        RequestAuth.requireRole(request, "ADMIN");
        String customerId = text(body.get("customerId"));
        String period = text(body.get("billingPeriod"));
        if (customerId == null || period == null) {
            throw new ApiException(400, "Please provide customerId and billingPeriod (e.g., 2026-10).");
        }
        double discount = body.get("discount") == null ? 50 : Double.parseDouble(String.valueOf(body.get("discount")));
        var invoice = billingService.generate(customerId, period, discount);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Invoice " + invoice.getInvoiceNumber() + " generated successfully.");
        response.put("data", billingService.byId(invoice.getId()));
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/api/billing/cycle")
    public Map<String, Object> cycle(HttpServletRequest request, @RequestBody(required = false) Map<String, Object> body) {
        RequestAuth.requireRole(request, "ADMIN");
        String period = body == null ? null : text(body.get("billingPeriod"));
        if (period == null) {
            period = YearMonth.now().toString();
        }
        return billingService.cycle(period);
    }

    @GetMapping("/api/invoices")
    public Map<String, Object> invoices(HttpServletRequest request,
                                        @RequestParam(required = false) String customerId,
                                        @RequestParam(required = false) String status,
                                        @RequestParam(required = false) String billingPeriod,
                                        @RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int limit) {
        return billingService.list(RequestAuth.role(request), RequestAuth.userId(request), customerId, status, billingPeriod, page, limit);
    }

    @GetMapping("/api/invoices/{id}")
    public Map<String, Object> invoice(HttpServletRequest request, @PathVariable String id) {
        return billingService.getOne(id, RequestAuth.role(request), RequestAuth.userId(request));
    }

    @GetMapping("/internal/invoices/{id}")
    public InvoiceView internalInvoice(@PathVariable String id) {
        return billingService.byId(id);
    }

    @GetMapping("/internal/invoices")
    public List<InvoiceView> forCustomer(@RequestParam String customerId, @RequestParam(defaultValue = "5") int limit) {
        return billingService.forCustomer(customerId, limit);
    }

    @PostMapping("/internal/invoices/{id}/mark-paid")
    public InvoiceView markPaid(@PathVariable String id) {
        return billingService.markPaid(id);
    }

    @GetMapping("/internal/invoices/aggregate")
    public Map<String, Object> aggregate() {
        return billingService.aggregate();
    }

    @GetMapping("/internal/invoices/recent")
    public List<InvoiceView> recent(@RequestParam(defaultValue = "6") int limit) {
        return billingService.recent(limit);
    }

    private static String text(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
