package com.nexustel.payment.rules;

import com.nexustel.common.ApiException;

public final class PaymentRules {
    private PaymentRules() {
    }

    public static void assertPayable(String status, double amount, double invoiceTotal) {
        if ("PAID".equals(status)) {
            throw new ApiException(409, "This invoice has already been paid in full.");
        }
        if ("CANCELLED".equals(status)) {
            throw new ApiException(400, "Cannot make payment against a cancelled invoice.");
        }
        if (Math.abs(amount - invoiceTotal) > 0.001) {
            throw new ApiException(400, "Payment amount ₹" + trim(amount) + " does not match invoice total ₹" + trim(invoiceTotal));
        }
    }

    private static String trim(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
