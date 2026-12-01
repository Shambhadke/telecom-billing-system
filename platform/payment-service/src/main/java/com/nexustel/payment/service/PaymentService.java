package com.nexustel.payment.service;

import com.nexustel.common.ApiException;
import com.nexustel.common.client.BillingClient;
import com.nexustel.common.client.CustomerClient;
import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.InvoiceView;
import com.nexustel.common.dto.PageMeta;
import com.nexustel.common.dto.PaymentCompletedEvent;
import com.nexustel.common.dto.PaymentView;
import com.nexustel.payment.entity.Payment;
import com.nexustel.payment.repo.PaymentRepository;
import com.nexustel.payment.rules.PaymentRules;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaymentService {
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository payments;
    private final BillingClient billingClient;
    private final CustomerClient customerClient;
    private final KafkaTemplate<String, PaymentCompletedEvent> kafkaTemplate;

    public PaymentService(PaymentRepository payments, BillingClient billingClient, CustomerClient customerClient,
                          KafkaTemplate<String, PaymentCompletedEvent> kafkaTemplate) {
        this.payments = payments;
        this.billingClient = billingClient;
        this.customerClient = customerClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public Map<String, Object> pay(String role, String userId, String invoiceId, Double amount, String paymentMethod, String idempotencyKey) {
        if (invoiceId == null || amount == null) {
            throw new ApiException(400, "Please provide invoiceId and payment amount.");
        }
        if ("CUSTOMER".equals(role)) {
            customerClient.byUser(userId);
        }
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = payments.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                Payment payment = existing.get();
                InvoiceView invoice = billingClient.byId(payment.getInvoiceId());
                Map<String, Object> duplicate = new LinkedHashMap<>();
                duplicate.put("success", true);
                duplicate.put("payment", toView(payment, false));
                duplicate.put("invoice", invoice);
                duplicate.put("isDuplicate", true);
                duplicate.put("message", "Transaction previously processed (Idempotent response).");
                return duplicate;
            }
        }
        InvoiceView invoice = billingClient.byId(invoiceId);
        PaymentRules.assertPayable(invoice.getStatus(), amount, invoice.getTotalAmount());
        String transactionId = "TXN-" + System.currentTimeMillis() + "-" + ThreadLocalRandom.current().nextInt(1000, 10000);
        Payment payment = new Payment();
        payment.setInvoiceId(String.valueOf(invoice.getId()));
        payment.setCustomerId(String.valueOf(invoice.getCustomerId()));
        payment.setAmount(amount);
        payment.setTransactionId(transactionId);
        payment.setIdempotencyKey(idempotencyKey == null || idempotencyKey.isBlank() ? null : idempotencyKey);
        payment.setPaymentMethod(paymentMethod == null || paymentMethod.isBlank() ? "UPI" : paymentMethod);
        payment.setStatus("SUCCESS");
        payment.setGatewayResponse(Map.of(
                "authCode", "AUTH_" + Long.toString(ThreadLocalRandom.current().nextLong() & Long.MAX_VALUE, 36).toUpperCase(),
                "gatewayStatus", "CAPTURED",
                "timestamp", Instant.now().toString()));
        payment.setPaidAt(Instant.now());
        payments.save(payment);
        InvoiceView paid = billingClient.markPaid(invoice.getId());
        publish(payment, paid);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("payment", toView(payment, false));
        response.put("invoice", paid);
        response.put("isDuplicate", false);
        response.put("message", "Payment completed successfully.");
        return response;
    }

    public Map<String, Object> list(String role, String userId, String customerId, String status, int page, int limit) {
        String scoped = customerId;
        if ("CUSTOMER".equals(role)) {
            scoped = customerClient.byUser(userId).getId();
        }
        String filterCustomer = scoped;
        Page<Payment> result = payments.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filterCustomer != null && !filterCustomer.isBlank()) {
                predicates.add(cb.equal(root.get("customerId"), filterCustomer));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        }, PageRequest.of(Math.max(page - 1, 0), limit, Sort.by(Sort.Direction.DESC, "createdAt")));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("data", result.getContent().stream().map(payment -> toView(payment, true)).toList());
        body.put("pagination", PageMeta.of(result.getTotalElements(), page, limit));
        return body;
    }

    public List<PaymentView> forInvoice(String invoiceId) {
        return payments.findByInvoiceIdOrderByCreatedAtDesc(invoiceId).stream().map(payment -> toView(payment, false)).toList();
    }

    public List<PaymentView> recent(int limit) {
        return payments.findTop6ByStatusOrderByCreatedAtDesc("SUCCESS").stream().limit(limit)
                .map(payment -> toView(payment, true)).toList();
    }

    public Map<String, Object> revenue() {
        Object raw = payments.revenue();
        double total = 0;
        long count = 0;
        if (raw instanceof Object[] row && row.length >= 2) {
            total = ((Number) row[0]).doubleValue();
            count = ((Number) row[1]).longValue();
        }
        return Map.of("totalRevenue", total, "totalTransactions", count);
    }

    private void publish(Payment payment, InvoiceView invoice) {
        String userId = null;
        try {
            CustomerView customer = customerClient.byId(payment.getCustomerId());
            if (customer.getUserId() instanceof String id) {
                userId = id;
            } else if (customer.getUserId() instanceof com.nexustel.common.dto.UserSummary summary) {
                userId = summary.getId();
            }
        } catch (Exception ex) {
            log.warn("Could not resolve customer for payment notification: {}", ex.getMessage());
        }
        try {
            kafkaTemplate.send("payment.completed", payment.getId(), new PaymentCompletedEvent(
                    payment.getCustomerId(), userId, invoice.getId(), invoice.getInvoiceNumber(), payment.getAmount(), payment.getTransactionId()
            )).get();
        } catch (Exception ex) {
            log.error("Failed to publish payment.completed for {}", payment.getTransactionId(), ex);
        }
    }

    private PaymentView toView(Payment payment, boolean populate) {
        PaymentView view = new PaymentView();
        view.setId(payment.getId());
        if (populate) {
            try {
                InvoiceView invoice = billingClient.byId(payment.getInvoiceId());
                view.setInvoiceId(Map.of(
                        "_id", invoice.getId(),
                        "invoiceNumber", invoice.getInvoiceNumber(),
                        "billingPeriod", invoice.getBillingPeriod(),
                        "totalAmount", invoice.getTotalAmount(),
                        "dueDate", invoice.getDueDate()));
            } catch (Exception ex) {
                view.setInvoiceId(payment.getInvoiceId());
            }
            try {
                view.setCustomerId(customerClient.byId(payment.getCustomerId()));
            } catch (Exception ex) {
                view.setCustomerId(payment.getCustomerId());
            }
        } else {
            view.setInvoiceId(payment.getInvoiceId());
            view.setCustomerId(payment.getCustomerId());
        }
        view.setAmount(payment.getAmount());
        view.setTransactionId(payment.getTransactionId());
        view.setIdempotencyKey(payment.getIdempotencyKey());
        view.setPaymentMethod(payment.getPaymentMethod());
        view.setStatus(payment.getStatus());
        view.setGatewayResponse(payment.getGatewayResponse());
        view.setPaidAt(payment.getPaidAt());
        view.setCreatedAt(payment.getCreatedAt());
        view.setUpdatedAt(payment.getUpdatedAt());
        return view;
    }
}
