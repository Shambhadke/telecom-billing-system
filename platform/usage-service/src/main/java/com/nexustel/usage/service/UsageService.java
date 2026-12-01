package com.nexustel.usage.service;

import com.nexustel.common.ApiException;
import com.nexustel.common.HexIds;
import com.nexustel.common.client.CustomerClient;
import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.PageMeta;
import com.nexustel.common.dto.UsageView;
import com.nexustel.usage.entity.UsageRecord;
import com.nexustel.usage.repo.UsageRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class UsageService {
    private final UsageRepository usage;
    private final CustomerClient customerClient;

    public UsageService(UsageRepository usage, CustomerClient customerClient) {
        this.usage = usage;
        this.customerClient = customerClient;
    }

    @Transactional
    public Map<String, Object> log(Map<String, Object> body) {
        String identifier = text(body.get("customerId"));
        if (identifier == null) {
            identifier = text(body.get("customerCode"));
        }
        String type = text(body.get("type"));
        String unit = text(body.get("unit"));
        if (identifier == null || type == null || body.get("quantity") == null || unit == null) {
            throw new ApiException(400, "Missing required CDR fields: customerId or customerCode, type (DATA|VOICE|SMS), quantity, unit.");
        }
        CustomerView customer = resolve(identifier);
        Instant usageDate = body.get("usageDate") == null ? Instant.now() : Instant.parse(String.valueOf(body.get("usageDate")));
        String period = text(body.get("billingPeriod"));
        if (period == null || period.isBlank()) {
            var date = usageDate.atZone(ZoneOffset.UTC);
            period = date.getYear() + "-" + String.format("%02d", date.getMonthValue());
        }
        UsageRecord record = new UsageRecord();
        record.setCustomerId(customer.getId());
        record.setType(type);
        record.setQuantity(Double.parseDouble(String.valueOf(body.get("quantity"))));
        record.setUnit(unit);
        record.setUsageDate(usageDate);
        record.setBillingPeriod(period);
        record.setCharge(0);
        record.setBilled(false);
        usage.save(record);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Usage record logged successfully.");
        response.put("data", toView(record, false));
        return response;
    }

    public Map<String, Object> list(String role, String userId, String customerId, String type, String startDate, String endDate, String billingPeriod, int page, int limit) {
        String target = customerId;
        if ("CUSTOMER".equals(role)) {
            target = customerClient.byUser(userId).getId();
        }
        String filterCustomer = target;
        Page<UsageRecord> result = usage.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filterCustomer != null && !filterCustomer.isBlank()) {
                predicates.add(cb.equal(root.get("customerId"), filterCustomer));
            }
            if (type != null && !type.isBlank()) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (billingPeriod != null && !billingPeriod.isBlank()) {
                predicates.add(cb.equal(root.get("billingPeriod"), billingPeriod));
            }
            if (startDate != null && !startDate.isBlank()) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("usageDate"), Instant.parse(startDate)));
            }
            if (endDate != null && !endDate.isBlank()) {
                predicates.add(cb.lessThanOrEqualTo(root.get("usageDate"), Instant.parse(endDate)));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        }, PageRequest.of(Math.max(page - 1, 0), limit, Sort.by(Sort.Direction.DESC, "usageDate")));
        List<UsageView> rows = result.getContent().stream().map(row -> toView(row, true)).toList();
        List<Map<String, Object>> summary = summarize(result.getContent());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("data", rows);
        body.put("pagination", PageMeta.of(result.getTotalElements(), page, limit));
        body.put("summary", summary);
        return body;
    }

    public Map<String, Object> stats(String role, String userId, String customerId) {
        String target = customerId;
        if ("CUSTOMER".equals(role)) {
            CustomerView own = customerClient.byUser(userId);
            target = own.getId();
        }
        String filter = target;
        List<UsageRecord> rows = usage.findAll((root, query, cb) -> {
            if (filter == null || filter.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(root.get("customerId"), filter);
        });
        Map<String, double[]> grouped = new LinkedHashMap<>();
        for (UsageRecord row : rows) {
            String key = row.getType() + "|" + row.getBillingPeriod();
            grouped.computeIfAbsent(key, k -> new double[2]);
            grouped.get(key)[0] += row.getQuantity();
            grouped.get(key)[1] += 1;
        }
        List<Map<String, Object>> data = new ArrayList<>();
        grouped.entrySet().stream()
                .sorted((a, b) -> b.getKey().split("\\|")[1].compareTo(a.getKey().split("\\|")[1]))
                .forEach(entry -> {
                    String[] parts = entry.getKey().split("\\|");
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("_id", Map.of("type", parts[0], "period", parts[1]));
                    item.put("total", entry.getValue()[0]);
                    item.put("count", (int) entry.getValue()[1]);
                    data.add(item);
                });
        return Map.of("success", true, "data", data);
    }

    @Transactional
    public Map<String, Object> simulate(String role, String userId, String customerId, String customerCode) {
        CustomerView customer;
        if (customerId != null && !customerId.isBlank()) {
            customer = customerClient.byId(customerId);
        } else if (customerCode != null && !customerCode.isBlank()) {
            customer = customerClient.byCode(customerCode);
        } else if ("CUSTOMER".equals(role)) {
            customer = customerClient.byUser(userId);
        } else {
            customer = customerClient.byCode("CUST1001");
        }
        List<UsageView> inserted = new ArrayList<>();
        inserted.add(saveRandom(customer.getId(), "DATA", round1(ThreadLocalRandom.current().nextDouble() * 1.8 + 0.4), "GB"));
        inserted.add(saveRandom(customer.getId(), "VOICE", ThreadLocalRandom.current().nextInt(5, 40), "MINS"));
        inserted.add(saveRandom(customer.getId(), "SMS", ThreadLocalRandom.current().nextInt(2, 12), "SMS"));
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Simulated " + inserted.size() + " real-time telecom network events for " + customer.getCustomerCode() + ".");
        response.put("data", inserted);
        return response;
    }

    public List<UsageView> forPeriod(String customerId, String billingPeriod) {
        return usage.findByCustomerIdAndBillingPeriod(customerId, billingPeriod).stream().map(row -> toView(row, false)).toList();
    }

    public List<UsageView> recent(String customerId, int limit) {
        return usage.findTop10ByCustomerIdOrderByUsageDateDesc(customerId).stream().limit(limit).map(row -> toView(row, false)).toList();
    }

    public Map<String, Object> summary(String customerId) {
        List<UsageRecord> rows = usage.findAll((root, query, cb) ->
                customerId == null || customerId.isBlank() ? cb.conjunction() : cb.equal(root.get("customerId"), customerId));
        return Map.of("summary", summarize(rows), "breakdown", breakdown(rows));
    }

    @Transactional
    public void markBilled(String customerId, String billingPeriod) {
        usage.findByCustomerIdAndBillingPeriodAndBilledFalse(customerId, billingPeriod).forEach(row -> {
            row.setBilled(true);
            usage.save(row);
        });
    }

    private UsageView saveRandom(String customerId, String type, double quantity, String unit) {
        UsageRecord record = new UsageRecord();
        record.setCustomerId(customerId);
        record.setType(type);
        record.setQuantity(quantity);
        record.setUnit(unit);
        record.setUsageDate(Instant.now());
        record.setBillingPeriod("2026-10");
        record.setCharge(0);
        record.setBilled(false);
        usage.save(record);
        return toView(record, false);
    }

    private UsageView toView(UsageRecord record, boolean populate) {
        UsageView view = new UsageView();
        view.setId(record.getId());
        if (populate) {
            try {
                view.setCustomerId(customerClient.byId(record.getCustomerId()));
            } catch (ApiException ex) {
                view.setCustomerId(record.getCustomerId());
            }
        } else {
            view.setCustomerId(record.getCustomerId());
        }
        view.setType(record.getType());
        view.setQuantity(record.getQuantity());
        view.setUnit(record.getUnit());
        view.setUsageDate(record.getUsageDate());
        view.setCharge(record.getCharge());
        view.setBillingPeriod(record.getBillingPeriod());
        view.setIsBilled(record.isBilled());
        view.setCreatedAt(record.getCreatedAt());
        view.setUpdatedAt(record.getUpdatedAt());
        return view;
    }

    private List<Map<String, Object>> summarize(List<UsageRecord> rows) {
        Map<String, double[]> grouped = new LinkedHashMap<>();
        for (UsageRecord row : rows) {
            grouped.computeIfAbsent(row.getType(), key -> new double[2]);
            grouped.get(row.getType())[0] += row.getQuantity();
            grouped.get(row.getType())[1] += 1;
        }
        List<Map<String, Object>> summary = new ArrayList<>();
        grouped.forEach((type, values) -> summary.add(Map.of(
                "_id", type,
                "totalQuantity", values[0],
                "recordsCount", (int) values[1])));
        return summary;
    }

    private List<Map<String, Object>> breakdown(List<UsageRecord> rows) {
        return summarize(rows).stream().map(item -> Map.<String, Object>of(
                "_id", item.get("_id"),
                "totalQuantity", item.get("totalQuantity"),
                "count", item.get("recordsCount"))).toList();
    }

    private CustomerView resolve(String identifier) {
        try {
            if (HexIds.isObjectId(identifier)) {
                return customerClient.byId(identifier);
            }
            return customerClient.byCode(identifier);
        } catch (ApiException ex) {
            throw new ApiException(404, "Customer '" + identifier + "' not found.");
        }
    }

    private static String text(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
