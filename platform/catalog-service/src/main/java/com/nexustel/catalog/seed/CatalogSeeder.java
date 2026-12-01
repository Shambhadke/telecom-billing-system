package com.nexustel.catalog.seed;

import com.nexustel.common.DemoIds;
import com.nexustel.catalog.entity.Plan;
import com.nexustel.catalog.entity.Subscription;
import com.nexustel.catalog.repo.PlanRepository;
import com.nexustel.catalog.repo.SubscriptionRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(name = "tbs.seed.enabled", havingValue = "true", matchIfMissing = true)
public class CatalogSeeder implements ApplicationRunner {
    private final PlanRepository plans;
    private final SubscriptionRepository subscriptions;

    public CatalogSeeder(PlanRepository plans, SubscriptionRepository subscriptions) {
        this.plans = plans;
        this.subscriptions = subscriptions;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (plans.count() > 0) {
            return;
        }
        plan(DemoIds.PLAN_SAVER, "Standard Saver 499", "PLAN_SAVER_499", 499, 5, 100, "Unlimited Local + STD Calls", 50, 1, "4G/5G 100 Mbps",
                "Ideal for basic browsing and regular communication with crystal-clear voice calling.");
        plan(DemoIds.PLAN_PRO, "Unlimited Pro 799", "PLAN_PRO_799", 799, 25, 300, "Unlimited Calls + Free Roaming", 40, 1, "5G Ultra Speed (Up to 500 Mbps)",
                "High-speed 5G streaming, gaming, and remote work connectivity with generous quotas.");
        plan(DemoIds.PLAN_MAX, "Infinity Max 1299", "PLAN_MAX_1299", 1299, 75, 1000, "Unlimited Calls + Free Roaming + 100 Int Mins", 30, 0.5, "5G Gigabit Priority Speed",
                "Top-tier plan designed for power users, creators, and international travelers.");
        plan(DemoIds.PLAN_ENT, "Enterprise Ultra 2499", "PLAN_ENT_2499", 2499, 250, 5000, "Dedicated VoLTE Line + Unlimited Int Mins", 20, 0.25, "Dedicated 5G mmWave 2 Gbps",
                "Enterprise grade connectivity with dedicated SLA, static IP support and priority routing.");
        sub(DemoIds.SUB_1, DemoIds.CUST_1, DemoIds.PLAN_SAVER, Instant.parse("2026-09-01T00:00:00Z"));
        sub(DemoIds.SUB_2, DemoIds.CUST_2, DemoIds.PLAN_PRO, Instant.parse("2026-09-15T00:00:00Z"));
        sub(DemoIds.SUB_3, DemoIds.CUST_3, DemoIds.PLAN_MAX, Instant.parse("2026-08-01T00:00:00Z"));
    }

    private void plan(String id, String name, String code, double price, double data, double sms, String calls, double dataRate, double smsRate, String speed, String description) {
        Plan plan = new Plan();
        plan.setId(id);
        plan.setName(name);
        plan.setPlanCode(code);
        plan.setMonthlyPrice(price);
        plan.setIncludedData(data);
        plan.setIncludedSms(sms);
        plan.setCallPolicy(calls);
        plan.setDataOverageRate(dataRate);
        plan.setSmsOverageRate(smsRate);
        plan.setSpeed(speed);
        plan.setDescription(description);
        plan.setStatus("ACTIVE");
        Instant now = Instant.parse("2026-08-01T00:00:00Z");
        plan.setCreatedAt(now);
        plan.setUpdatedAt(now);
        plans.save(plan);
    }

    private void sub(String id, String customerId, String planId, Instant start) {
        Subscription subscription = new Subscription();
        subscription.setId(id);
        subscription.setCustomerId(customerId);
        subscription.setPlanId(planId);
        subscription.setStartDate(start);
        subscription.setStatus("ACTIVE");
        subscription.setBillingCycleDay(1);
        subscription.setCreatedAt(start);
        subscription.setUpdatedAt(start);
        subscriptions.save(subscription);
    }
}
