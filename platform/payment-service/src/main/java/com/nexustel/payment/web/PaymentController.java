package com.nexustel.payment.web;

import com.nexustel.common.RequestAuth;
import com.nexustel.common.dto.PaymentView;
import com.nexustel.payment.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/api/payments")
    public Map<String, Object> pay(HttpServletRequest request,
                                   @RequestBody Map<String, Object> body,
                                   @RequestHeader(value = "idempotency-key", required = false) String headerKey) {
        String key = body.get("idempotencyKey") == null ? headerKey : String.valueOf(body.get("idempotencyKey"));
        Double amount = body.get("amount") == null ? null : Double.parseDouble(String.valueOf(body.get("amount")));
        return paymentService.pay(
                RequestAuth.role(request),
                RequestAuth.userId(request),
                body.get("invoiceId") == null ? null : String.valueOf(body.get("invoiceId")),
                amount,
                body.get("paymentMethod") == null ? null : String.valueOf(body.get("paymentMethod")),
                key);
    }

    @GetMapping("/api/payments")
    public Map<String, Object> list(HttpServletRequest request,
                                    @RequestParam(required = false) String customerId,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int limit) {
        return paymentService.list(RequestAuth.role(request), RequestAuth.userId(request), customerId, status, page, limit);
    }

    @GetMapping("/internal/payments")
    public List<PaymentView> forInvoice(@RequestParam String invoiceId) {
        return paymentService.forInvoice(invoiceId);
    }

    @GetMapping("/internal/payments/recent")
    public List<PaymentView> recent(@RequestParam(defaultValue = "6") int limit) {
        return paymentService.recent(limit);
    }

    @GetMapping("/internal/payments/revenue")
    public Map<String, Object> revenue() {
        return paymentService.revenue();
    }
}
