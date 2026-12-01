package com.nexustel.billing.calc;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillingCalculatorTest {
    @Test
    void referenceBillIs671() {
        BillingCalculator.PlanRates plan = new BillingCalculator.PlanRates(
                "Standard Saver 499", 499, 5, 100, 50, 1);
        List<BillingCalculator.UsageSlice> usage = List.of(
                new BillingCalculator.UsageSlice("DATA", 3.5, "GB"),
                new BillingCalculator.UsageSlice("DATA", 3.5, "GB"),
                new BillingCalculator.UsageSlice("SMS", 120, "SMS"),
                new BillingCalculator.UsageSlice("VOICE", 420, "MINS"));
        BillingCalculator.Result result = BillingCalculator.calculate(plan, usage, 50);
        assertEquals(499, result.baseAmount());
        assertEquals(100, result.dataCharge());
        assertEquals(20, result.smsCharge());
        assertEquals(50, result.discount());
        assertEquals(102, result.tax());
        assertEquals(671, result.totalAmount());
        assertEquals(420, result.actualVoiceMins());
    }

    @Test
    void megabytesConvertToGigabytes() {
        BillingCalculator.PlanRates plan = new BillingCalculator.PlanRates("P", 0, 0, 100, 50, 1);
        BillingCalculator.Result result = BillingCalculator.calculate(plan,
                List.of(new BillingCalculator.UsageSlice("DATA", 1024, "MB")), 0);
        assertEquals(1.0, result.actualDataGB());
        assertEquals(50, result.dataCharge());
    }
}
