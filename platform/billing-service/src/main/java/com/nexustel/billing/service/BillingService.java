package com.nexustel.billing.service;

import com.nexustel.common.ApiException;
import com.nexustel.common.HexIds;
import com.nexustel.common.client.CatalogClient;
import com.nexustel.common.client.CustomerClient;
import com.nexustel.common.client.PaymentClient;
import com.nexustel.common.client.UsageClient;
import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.InvoiceDetails;
import com.nexustel.common.dto.InvoiceView;
import com.nexustel.common.dto.PageMeta;
import com.nexustel.common.dto.PlanView;
import com.nexustel.common.dto.SubscriptionView;
import com.nexustel.common.dto.UsageView;
import com.nexustel.billing.calc.BillingCalculator;
import com.nexustel.billing.entity.Invoice;
import com.nexustel.billing.repo.InvoiceRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BillingService {
    private final InvoiceRepository invoices;
    private final CustomerClient customerClient;
    private final CatalogClient catalogClient;
    private final UsageClient usageClient;
    private final PaymentClient paymentClient;

    public BillingService(InvoiceRepository invoices, CustomerClient customerClient, CatalogClient catalogClient,
                          UsageClient usageClient, PaymentClient paymentClient) {
        this.invoices = invoices;
        this.customerClient = customerClient;
        this.catalogClient = catalogClient;
        this.usageClient = usageClient;
        this.paymentClient = paymentClient;
    }

    public Map<String, Object> preview(String customerId, String billingPeriod) {
        CustomerView customer = requireCustomer(customerId);
        SubscriptionView subscription = requireSubscription(customer.getId(), customer.getCustomerCode());
        PlanView plan = (PlanView) subscription.getPlanId();
        List<UsageView> usage = usageClient.forPeriod(customer.getId(), billingPeriod);
        BillingCalculator.Result result = BillingCalculator.calculate(rates(plan), slices(usage), 50);
        Map<String, Object> usageBlock = new LinkedHashMap<>();
        usageBlock.put("actualDataGB", result.actualDataGB());
        usageBlock.put("extraDataGB", result.extraDataGB());
        usageBlock.put("actualSms", result.actualSms());
        usageBlock.put("extraSms", result.extraSms());
        usageBlock.put("actualVoiceMins", result.actualVoiceMins());
        Map<String, Object> pricing = new LinkedHashMap<>();
        pricing.put("baseAmount", result.baseAmount());
        pricing.put("dataCharge", result.dataCharge());
        pricing.put("smsCharge", result.smsCharge());
        pricing.put("usageAmount", result.usageAmount());
        pricing.put("discount", result.discount());
        pricing.put("tax", result.tax());
        pricing.put("totalAmount", result.totalAmount());
        return Map.of("success", true, "data", Map.of("plan", plan, "usage", usageBlock, "pricing", pricing));
    }

    @Transactional
    public Invoice generate(String customerId, String billingPeriod, double discount) {
        CustomerView customer = requireCustomer(customerId);
        SubscriptionView subscription = requireSubscription(customer.getId(), customer.getCustomerCode());
        Invoice existing = invoices.findByCustomerIdAndBillingPeriod(customer.getId(), billingPeriod).stream()
                .filter(invoice -> !"CANCELLED".equals(invoice.getStatus()))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            return existing;
        }
        PlanView plan = (PlanView) subscription.getPlanId();
        List<UsageView> usage = usageClient.forPeriod(customer.getId(), billingPeriod);
        BillingCalculator.Result result = BillingCalculator.calculate(rates(plan), slices(usage), discount);
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV" + (10001 + invoices.count()));
        invoice.setCustomerId(customer.getId());
        invoice.setBillingPeriod(billingPeriod);
        invoice.setBaseAmount(result.baseAmount());
        invoice.setUsageAmount(result.usageAmount());
        invoice.setDataCharge(result.dataCharge());
        invoice.setSmsCharge(result.smsCharge());
        invoice.setDiscount(result.discount());
        invoice.setTax(result.tax());
        invoice.setTotalAmount(result.totalAmount());
        invoice.setStatus("PENDING");
        invoice.setDueDate(Instant.now().plus(15, ChronoUnit.DAYS));
        invoice.setGeneratedDate(Instant.now());
        InvoiceDetails details = new InvoiceDetails();
        details.setPlanName(plan.getName());
        details.setIncludedDataGB(result.includedData());
        details.setActualDataGB(result.actualDataGB());
        details.setExtraDataGB(result.extraDataGB());
        details.setDataRatePerGB(result.dataRate());
        details.setIncludedSms(result.includedSms());
        details.setActualSms(result.actualSms());
        details.setExtraSms(result.extraSms());
        details.setTaxRate(0.18);
        invoice.setDetails(details);
        invoices.save(invoice);
        usageClient.markBilled(customer.getId(), billingPeriod);
        return invoice;
    }

    public Map<String, Object> cycle(String billingPeriod) {
        String period = (billingPeriod == null || billingPeriod.isBlank())
                ? java.time.YearMonth.now().toString()
                : billingPeriod;
        List<InvoiceView> generated = new ArrayList<>();
        List<Map<String, String>> errors = new ArrayList<>();
        for (SubscriptionView subscription : catalogClient.allActive()) {
            try {
                generated.add(toView(generate(subscription.getCustomerId(), period, 50), false, false));
            } catch (Exception ex) {
                errors.add(Map.of("customerId", subscription.getCustomerId(), "error", ex.getMessage()));
            }
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("message", "Billing cycle completed for period " + period + ". Generated " + generated.size() + " invoices.");
        body.put("generatedCount", generated.size());
        body.put("errorsCount", errors.size());
        body.put("data", generated);
        body.put("errors", errors);
        return body;
    }

    public Map<String, Object> list(String role, String userId, String customerId, String status, String billingPeriod, int page, int limit) {
        String scoped = customerId;
        if ("CUSTOMER".equals(role)) {
            scoped = customerClient.byUser(userId).getId();
        }
        String filterCustomer = scoped;
        Page<Invoice> result = invoices.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filterCustomer != null && !filterCustomer.isBlank()) {
                predicates.add(cb.equal(root.get("customerId"), filterCustomer));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (billingPeriod != null && !billingPeriod.isBlank()) {
                predicates.add(cb.equal(root.get("billingPeriod"), billingPeriod));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        }, PageRequest.of(Math.max(page - 1, 0), limit, Sort.by(Sort.Direction.DESC, "createdAt")));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("data", result.getContent().stream().map(invoice -> toView(invoice, true, false)).toList());
        body.put("pagination", PageMeta.of(result.getTotalElements(), page, limit));
        return body;
    }

    public Map<String, Object> getOne(String id, String role, String userId) {
        if (id.toUpperCase().startsWith("CUST")) {
            CustomerView customer = customerClient.byCode(id);
            if ("CUSTOMER".equals(role)) {
                CustomerView own = customerClient.byUser(userId);
                if (!own.getId().equals(customer.getId())) {
                    throw new ApiException(403, "Access denied to these invoices.");
                }
            }
            List<InvoiceView> rows = invoices.findByCustomerIdOrderByCreatedAtDesc(customer.getId()).stream()
                    .map(invoice -> toView(invoice, false, false)).toList();
            return Map.of("success", true, "data", rows);
        }
        Invoice invoice;
        if (HexIds.isObjectId(id)) {
            invoice = invoices.findById(id).orElseThrow(() -> new ApiException(404, "Invoice not found."));
        } else {
            invoice = invoices.findByInvoiceNumberIgnoreCase(id).orElseThrow(() -> new ApiException(404, "Invoice not found."));
        }
        if ("CUSTOMER".equals(role)) {
            CustomerView own = customerClient.byUser(userId);
            if (!own.getId().equals(invoice.getCustomerId())) {
                throw new ApiException(403, "Access denied to this invoice.");
            }
        }
        return Map.of("success", true, "data", toView(invoice, true, true));
    }

    public InvoiceView byId(String id) {
        return toView(invoices.findById(id).orElseThrow(() -> new ApiException(404, "Invoice not found")), false, false);
    }

    public List<InvoiceView> forCustomer(String customerId, int limit) {
        return invoices.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().limit(limit)
                .map(invoice -> toView(invoice, false, false)).toList();
    }

    @Transactional
    public InvoiceView markPaid(String id) {
        Invoice invoice = invoices.findById(id).orElseThrow(() -> new ApiException(404, "Invoice not found"));
        invoice.setStatus("PAID");
        invoices.save(invoice);
        return toView(invoice, false, false);
    }

    public Map<String, Object> aggregate() {
        double outstanding = 0;
        long pending = 0;
        long paid = 0;
        List<Map<String, Object>> groups = new ArrayList<>();
        for (Object[] row : invoices.aggregateByStatus()) {
            String status = String.valueOf(row[0]);
            long count = ((Number) row[1]).longValue();
            double total = ((Number) row[2]).doubleValue();
            groups.add(Map.of("_id", status, "count", count, "totalAmount", total));
            if ("PENDING".equals(status) || "OVERDUE".equals(status)) {
                outstanding += total;
                pending += count;
            } else if ("PAID".equals(status)) {
                paid += count;
            }
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("outstandingAmount", outstanding);
        body.put("pendingInvoicesCount", pending);
        body.put("paidInvoicesCount", paid);
        body.put("groups", groups);
        return body;
    }

    public List<InvoiceView> recent(int limit) {
        return invoices.findTop6ByOrderByCreatedAtDesc().stream().limit(limit)
                .map(invoice -> toView(invoice, true, false)).toList();
    }

    private InvoiceView toView(Invoice invoice, boolean populateCustomer, boolean includePayments) {
        InvoiceView view = new InvoiceView();
        view.setId(invoice.getId());
        view.setInvoiceNumber(invoice.getInvoiceNumber());
        if (populateCustomer) {
            try {
                view.setCustomerId(customerClient.byId(invoice.getCustomerId()));
            } catch (ApiException ex) {
                view.setCustomerId(invoice.getCustomerId());
            }
        } else {
            view.setCustomerId(invoice.getCustomerId());
        }
        view.setBillingPeriod(invoice.getBillingPeriod());
        view.setBaseAmount(invoice.getBaseAmount());
        view.setUsageAmount(invoice.getUsageAmount());
        view.setDataCharge(invoice.getDataCharge());
        view.setSmsCharge(invoice.getSmsCharge());
        view.setDiscount(invoice.getDiscount());
        view.setTax(invoice.getTax());
        view.setTotalAmount(invoice.getTotalAmount());
        view.setStatus(invoice.getStatus());
        view.setDueDate(invoice.getDueDate());
        view.setGeneratedDate(invoice.getGeneratedDate());
        view.setDetails(invoice.getDetails());
        view.setCreatedAt(invoice.getCreatedAt());
        view.setUpdatedAt(invoice.getUpdatedAt());
        if (includePayments) {
            view.setPayments(paymentClient.forInvoice(invoice.getId()));
        }
        return view;
    }

    private CustomerView requireCustomer(String customerId) {
        try {
            return customerClient.byId(customerId);
        } catch (ApiException ex) {
            throw new ApiException(500, "Customer not found");
        }
    }

    private SubscriptionView requireSubscription(String customerId, String code) {
        try {
            SubscriptionView subscription = catalogClient.active(customerId);
            if (subscription.getPlanId() == null) {
                throw new ApiException(500, "Subscription plan details missing");
            }
            return subscription;
        } catch (ApiException ex) {
            if (ex.getStatus() == 404) {
                throw new ApiException(500, "No active subscription found for customer " + code);
            }
            throw ex;
        }
    }

    private static BillingCalculator.PlanRates rates(PlanView plan) {
        return new BillingCalculator.PlanRates(plan.getName(), plan.getMonthlyPrice(), plan.getIncludedData(),
                plan.getIncludedSms(), plan.getDataOverageRate(), plan.getSmsOverageRate());
    }

    private static List<BillingCalculator.UsageSlice> slices(List<UsageView> usage) {
        return usage.stream().map(row -> new BillingCalculator.UsageSlice(row.getType(), row.getQuantity(), row.getUnit())).toList();
    }
}
