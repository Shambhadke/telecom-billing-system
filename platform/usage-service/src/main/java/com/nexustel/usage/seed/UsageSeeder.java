package com.nexustel.usage.seed;

import com.nexustel.common.DemoIds;
import com.nexustel.usage.entity.UsageRecord;
import com.nexustel.usage.repo.UsageRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(name = "tbs.seed.enabled", havingValue = "true", matchIfMissing = true)
public class UsageSeeder implements ApplicationRunner {
    private final UsageRepository usage;

    public UsageSeeder(UsageRepository usage) {
        this.usage = usage;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usage.count() > 0) {
            return;
        }
        row(DemoIds.USE_1, DemoIds.CUST_1, "DATA", 3.5, "GB", "2026-10-02T00:00:00Z", true);
        row(DemoIds.USE_2, DemoIds.CUST_1, "DATA", 3.5, "GB", "2026-10-04T00:00:00Z", true);
        row(DemoIds.USE_3, DemoIds.CUST_1, "SMS", 120, "SMS", "2026-10-03T00:00:00Z", true);
        row(DemoIds.USE_4, DemoIds.CUST_1, "VOICE", 420, "MINS", "2026-10-05T00:00:00Z", true);
        row(DemoIds.USE_5, DemoIds.CUST_2, "DATA", 18.2, "GB", "2026-10-03T00:00:00Z", false);
        row(DemoIds.USE_6, DemoIds.CUST_2, "VOICE", 215, "MINS", "2026-10-04T00:00:00Z", false);
        row(DemoIds.USE_7, DemoIds.CUST_3, "DATA", 42.8, "GB", "2026-10-05T00:00:00Z", false);
    }

    private void row(String id, String customerId, String type, double quantity, String unit, String date, boolean billed) {
        UsageRecord record = new UsageRecord();
        record.setId(id);
        record.setCustomerId(customerId);
        record.setType(type);
        record.setQuantity(quantity);
        record.setUnit(unit);
        record.setUsageDate(Instant.parse(date));
        record.setBillingPeriod("2026-10");
        record.setCharge(0);
        record.setBilled(billed);
        record.setCreatedAt(Instant.parse(date));
        record.setUpdatedAt(Instant.parse(date));
        usage.save(record);
    }
}
