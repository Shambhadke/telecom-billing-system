package com.nexustel.catalog.service;

import com.nexustel.common.ApiException;
import com.nexustel.common.client.CustomerClient;
import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.PlanView;
import com.nexustel.common.dto.SubscriptionView;
import com.nexustel.catalog.entity.Plan;
import com.nexustel.catalog.entity.Subscription;
import com.nexustel.catalog.repo.PlanRepository;
import com.nexustel.catalog.repo.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CatalogService {
    private final PlanRepository plans;
    private final SubscriptionRepository subscriptions;
    private final CustomerClient customerClient;

    public CatalogService(PlanRepository plans, SubscriptionRepository subscriptions, CustomerClient customerClient) {
        this.plans = plans;
        this.subscriptions = subscriptions;
        this.customerClient = customerClient;
    }

    public Map<String, Object> listPlans() {
        return Map.of("success", true, "data", plans.findByStatusNotOrderByMonthlyPriceAsc("ARCHIVED").stream().map(this::planView).toList());
    }

    @Transactional
    public Map<String, Object> create(Map<String, Object> body) {
        String name = text(body.get("name"));
        String planCode = text(body.get("planCode"));
        if (name == null || planCode == null || body.get("monthlyPrice") == null || body.get("includedData") == null) {
            throw new ApiException(400, "Please provide name, planCode, monthlyPrice, and includedData.");
        }
        String code = planCode.toUpperCase(Locale.ROOT).trim();
        if (plans.findByPlanCode(code).isPresent()) {
            throw new ApiException(409, "Plan with this plan code already exists.");
        }
        Plan plan = new Plan();
        plan.setName(name);
        plan.setPlanCode(code);
        plan.setMonthlyPrice(number(body.get("monthlyPrice")));
        plan.setIncludedData(number(body.get("includedData")));
        plan.setIncludedSms(body.get("includedSms") == null ? 100 : number(body.get("includedSms")));
        plan.setCallPolicy(body.get("callPolicy") == null ? "Unlimited Local + STD Calls" : text(body.get("callPolicy")));
        plan.setDataOverageRate(body.get("dataOverageRate") == null ? 50 : number(body.get("dataOverageRate")));
        plan.setSmsOverageRate(body.get("smsOverageRate") == null ? 1 : number(body.get("smsOverageRate")));
        plan.setSpeed(body.get("speed") == null ? "5G Speed" : text(body.get("speed")));
        plan.setDescription(text(body.get("description")));
        plan.setStatus("ACTIVE");
        plans.save(plan);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Plan created successfully");
        response.put("data", planView(plan));
        return response;
    }

    @Transactional
    public Map<String, Object> update(String id, Map<String, Object> body) {
        Plan plan = plans.findById(id).orElseThrow(() -> new ApiException(404, "Plan not found."));
        if (body.containsKey("name") && body.get("name") != null) plan.setName(text(body.get("name")));
        if (body.containsKey("planCode") && body.get("planCode") != null) plan.setPlanCode(text(body.get("planCode")).toUpperCase(Locale.ROOT));
        if (body.get("monthlyPrice") != null) plan.setMonthlyPrice(number(body.get("monthlyPrice")));
        if (body.get("includedData") != null) plan.setIncludedData(number(body.get("includedData")));
        if (body.get("includedSms") != null) plan.setIncludedSms(number(body.get("includedSms")));
        if (body.get("callPolicy") != null) plan.setCallPolicy(text(body.get("callPolicy")));
        if (body.get("dataOverageRate") != null) plan.setDataOverageRate(number(body.get("dataOverageRate")));
        if (body.get("smsOverageRate") != null) plan.setSmsOverageRate(number(body.get("smsOverageRate")));
        if (body.get("speed") != null) plan.setSpeed(text(body.get("speed")));
        if (body.get("description") != null) plan.setDescription(text(body.get("description")));
        if (body.get("status") != null) plan.setStatus(text(body.get("status")));
        plans.save(plan);
        return Map.of("success", true, "message", "Plan updated", "data", planView(plan));
    }

    @Transactional
    public Map<String, Object> subscribe(String role, String userId, String customerId, String planId) {
        if ("CUSTOMER".equals(role)) {
            CustomerView own = customerClient.byUser(userId);
            customerId = own.getId();
        }
        CustomerView customer = customerClient.byId(customerId);
        Plan plan = plans.findById(planId).orElseThrow(() -> new ApiException(404, "Plan not found."));
        Instant now = Instant.now();
        subscriptions.findByCustomerIdAndStatus(customer.getId(), "ACTIVE").forEach(existing -> {
            existing.setStatus("UPGRADED");
            existing.setEndDate(now);
            subscriptions.save(existing);
        });
        Subscription subscription = new Subscription();
        subscription.setCustomerId(customer.getId());
        subscription.setPlanId(plan.getId());
        subscription.setStartDate(now);
        subscription.setStatus("ACTIVE");
        subscription.setBillingCycleDay(1);
        subscriptions.save(subscription);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Subscribed " + customer.getCustomerCode() + " to " + plan.getName() + " successfully.");
        response.put("data", subscriptionView(subscription, false));
        return response;
    }

    @Transactional
    public SubscriptionView ensureDefault(String customerId) {
        return subscriptions.findFirstByCustomerIdAndStatus(customerId, "ACTIVE")
                .map(sub -> subscriptionView(sub, true))
                .orElseGet(() -> {
                    Plan plan = plans.findByPlanCode("PLAN499")
                            .or(() -> plans.findFirstByStatusOrderByMonthlyPriceAsc("ACTIVE"))
                            .orElse(null);
                    if (plan == null) {
                        return new SubscriptionView();
                    }
                    Subscription subscription = new Subscription();
                    subscription.setCustomerId(customerId);
                    subscription.setPlanId(plan.getId());
                    subscription.setStartDate(Instant.now());
                    subscription.setStatus("ACTIVE");
                    subscription.setBillingCycleDay(1);
                    subscriptions.save(subscription);
                    return subscriptionView(subscription, true);
                });
    }

    public SubscriptionView active(String customerId) {
        Subscription subscription = subscriptions.findFirstByCustomerIdAndStatus(customerId, "ACTIVE")
                .orElseThrow(() -> new ApiException(404, "No active subscription found"));
        return subscriptionView(subscription, true);
    }

    public List<SubscriptionView> allActive() {
        return subscriptions.findByStatus("ACTIVE").stream().map(sub -> subscriptionView(sub, true)).toList();
    }

    public PlanView plan(String id) {
        return planView(plans.findById(id).orElseThrow(() -> new ApiException(404, "Plan not found.")));
    }

    public Map<String, Long> counts() {
        return Map.of(
                "activeSubscriptionsCount", subscriptions.countByStatus("ACTIVE"),
                "plansCount", plans.countByStatus("ACTIVE"));
    }

    private PlanView planView(Plan plan) {
        PlanView view = new PlanView();
        view.setId(plan.getId());
        view.setName(plan.getName());
        view.setPlanCode(plan.getPlanCode());
        view.setMonthlyPrice(plan.getMonthlyPrice());
        view.setIncludedData(plan.getIncludedData());
        view.setIncludedSms(plan.getIncludedSms());
        view.setCallPolicy(plan.getCallPolicy());
        view.setDataOverageRate(plan.getDataOverageRate());
        view.setSmsOverageRate(plan.getSmsOverageRate());
        view.setSpeed(plan.getSpeed());
        view.setDescription(plan.getDescription());
        view.setStatus(plan.getStatus());
        view.setCreatedAt(plan.getCreatedAt());
        view.setUpdatedAt(plan.getUpdatedAt());
        return view;
    }

    private SubscriptionView subscriptionView(Subscription subscription, boolean populatePlan) {
        SubscriptionView view = new SubscriptionView();
        view.setId(subscription.getId());
        view.setCustomerId(subscription.getCustomerId());
        view.setPlanId(populatePlan ? planView(plans.findById(subscription.getPlanId()).orElseThrow()) : subscription.getPlanId());
        view.setStartDate(subscription.getStartDate());
        view.setEndDate(subscription.getEndDate());
        view.setStatus(subscription.getStatus());
        view.setBillingCycleDay(subscription.getBillingCycleDay());
        view.setCreatedAt(subscription.getCreatedAt());
        view.setUpdatedAt(subscription.getUpdatedAt());
        return view;
    }

    private static String text(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static double number(Object value) {
        return Double.parseDouble(String.valueOf(value));
    }
}
