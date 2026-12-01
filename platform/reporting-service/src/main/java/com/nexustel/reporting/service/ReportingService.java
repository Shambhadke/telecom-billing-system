package com.nexustel.reporting.service;

import com.nexustel.common.ApiException;
import com.nexustel.common.client.BillingClient;
import com.nexustel.common.client.CatalogClient;
import com.nexustel.common.client.CustomerClient;
import com.nexustel.common.client.PaymentClient;
import com.nexustel.common.client.UsageClient;
import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.InvoiceView;
import com.nexustel.common.dto.ProvisionRequest;
import com.nexustel.common.dto.SubscriptionView;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportingService {
    private final CustomerClient customerClient;
    private final CatalogClient catalogClient;
    private final BillingClient billingClient;
    private final UsageClient usageClient;
    private final PaymentClient paymentClient;

    public ReportingService(CustomerClient customerClient, CatalogClient catalogClient, BillingClient billingClient,
                            UsageClient usageClient, PaymentClient paymentClient) {
        this.customerClient = customerClient;
        this.catalogClient = catalogClient;
        this.billingClient = billingClient;
        this.usageClient = usageClient;
        this.paymentClient = paymentClient;
    }

    public Map<String, Object> dashboard(String role, String userId) {
        if ("CUSTOMER".equals(role)) {
            return customerDashboard(userId);
        }
        Map<String, Long> customerCounts = customerClient.counts();
        Map<String, Long> catalogCounts = catalogClient.counts();
        Map<String, Object> invoiceAgg = billingClient.aggregate();
        Map<String, Object> usage = usageClient.summary(null);
        var recentPayments = paymentClient.recent(6);
        var recentInvoices = billingClient.recent(6);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalCustomers", customerCounts.get("totalCustomers"));
        data.put("activeSubscriptionsCount", catalogCounts.get("activeSubscriptionsCount"));
        data.put("suspendedCustomersCount", customerCounts.get("suspendedCustomersCount"));
        data.put("plansCount", catalogCounts.get("plansCount"));
        data.put("pendingInvoicesCount", invoiceAgg.get("pendingInvoicesCount"));
        data.put("paidInvoicesCount", invoiceAgg.get("paidInvoicesCount"));
        data.put("usageBreakdown", usage.get("breakdown"));
        data.put("recentInvoices", recentInvoices);
        data.put("recentPayments", recentPayments);
        if ("SUPPORT".equals(role)) {
            data.put("role", "SUPPORT");
            return Map.of("success", true, "data", data);
        }
        Map<String, Object> revenue = paymentClient.revenue();
        data.put("role", "ADMIN");
        data.put("totalRevenue", revenue.get("totalRevenue"));
        data.put("outstandingAmount", invoiceAgg.get("outstandingAmount"));
        data.put("totalTransactions", revenue.get("totalTransactions"));
        return Map.of("success", true, "data", data);
    }

    private Map<String, Object> customerDashboard(String userId) {
        CustomerView customer;
        try {
            customer = customerClient.byUser(userId);
        } catch (ApiException ex) {
            if (ex.getStatus() != 404) {
                throw ex;
            }
            customer = customerClient.provision(new ProvisionRequest(userId, null, null));
            catalogClient.ensureDefault(Map.of("customerId", customer.getId()));
        }
        SubscriptionView subscription = null;
        try {
            subscription = catalogClient.active(customer.getId());
        } catch (ApiException ex) {
            if (ex.getStatus() != 404) {
                throw ex;
            }
        }
        List<InvoiceView> invoices = billingClient.forCustomer(customer.getId(), 50);
        double outstanding = 0;
        double paid = 0;
        int pendingCount = 0;
        int paidCount = 0;
        for (InvoiceView invoice : invoices) {
            if ("PENDING".equals(invoice.getStatus())) {
                outstanding += invoice.getTotalAmount();
                pendingCount++;
            } else if ("PAID".equals(invoice.getStatus())) {
                paid += invoice.getTotalAmount();
                paidCount++;
            }
        }
        Map<String, Object> usage = usageClient.summary(customer.getId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("customer", customer);
        data.put("activeSubscription", subscription);
        data.put("outstandingAmount", outstanding);
        data.put("totalPaidAmount", paid);
        data.put("pendingInvoicesCount", pendingCount);
        data.put("paidInvoicesCount", paidCount);
        data.put("usageStats", usageStats(usage.get("breakdown")));
        data.put("recentInvoices", invoices.stream().limit(5).toList());
        return Map.of("success", true, "data", data);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> usageStats(Object breakdown) {
        double data = 0;
        double voice = 0;
        double sms = 0;
        if (breakdown instanceof List<?> rows) {
            for (Object row : rows) {
                if (!(row instanceof Map<?, ?> map)) {
                    continue;
                }
                String type = String.valueOf(map.get("_id"));
                double total = map.get("totalQuantity") instanceof Number number ? number.doubleValue() : 0;
                if ("DATA".equals(type)) {
                    data = Math.round(total * 10.0) / 10.0;
                } else if ("VOICE".equals(type)) {
                    voice = Math.round(total);
                } else if ("SMS".equals(type)) {
                    sms = total;
                }
            }
        }
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("data", data);
        stats.put("voice", voice);
        stats.put("sms", sms);
        return stats;
    }
}
