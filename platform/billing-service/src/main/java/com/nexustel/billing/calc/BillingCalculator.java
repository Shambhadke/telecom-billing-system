package com.nexustel.billing.calc;

import java.util.List;

public final class BillingCalculator {
    private BillingCalculator() {
    }

    public record UsageSlice(String type, double quantity, String unit) {
    }

    public record PlanRates(String name, double monthlyPrice, double includedData, double includedSms,
                            double dataOverageRate, double smsOverageRate) {
    }

    public record Result(double actualDataGB, double extraDataGB, double actualSms, double extraSms, double actualVoiceMins,
                         double baseAmount, double dataCharge, double smsCharge, double usageAmount, double discount,
                         double tax, double totalAmount, double dataRate, double includedData, double includedSms) {
    }

    public static Result calculate(PlanRates plan, List<UsageSlice> usage, double discount) {
        double actualDataGB = 0;
        double actualSms = 0;
        double actualVoiceMins = 0;
        for (UsageSlice record : usage) {
            if ("DATA".equals(record.type())) {
                actualDataGB += "MB".equals(record.unit()) ? record.quantity() / 1024.0 : record.quantity();
            } else if ("SMS".equals(record.type())) {
                actualSms += record.quantity();
            } else if ("VOICE".equals(record.type())) {
                actualVoiceMins += record.quantity();
            }
        }
        actualDataGB = Math.round(actualDataGB * 10.0) / 10.0;
        double includedData = plan.includedData();
        double extraDataGB = Math.max(0, actualDataGB - includedData);
        double dataRate = plan.dataOverageRate() == 0 ? 50 : plan.dataOverageRate();
        double dataCharge = Math.round(extraDataGB * dataRate);
        double includedSms = plan.includedSms() == 0 ? 100 : plan.includedSms();
        double extraSms = Math.max(0, actualSms - includedSms);
        double smsRate = plan.smsOverageRate() == 0 ? 1 : plan.smsOverageRate();
        double smsCharge = Math.round(extraSms * smsRate);
        double usageAmount = dataCharge + smsCharge;
        double baseAmount = plan.monthlyPrice();
        double subTotal = Math.max(0, baseAmount + usageAmount - discount);
        double tax = Math.round(subTotal * 0.18);
        double total = subTotal + tax;
        return new Result(actualDataGB, extraDataGB, actualSms, extraSms, actualVoiceMins, baseAmount, dataCharge,
                smsCharge, usageAmount, discount, tax, total, dataRate, includedData, includedSms);
    }
}
