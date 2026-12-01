package com.nexustel.payment.rules;

import com.nexustel.common.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentRulesTest {
    @Test
    void rejectsAmountMismatchAndPaidInvoice() {
        ApiException paid = assertThrows(ApiException.class, () -> PaymentRules.assertPayable("PAID", 671, 671));
        assertEquals(409, paid.getStatus());
        ApiException mismatch = assertThrows(ApiException.class, () -> PaymentRules.assertPayable("PENDING", 100, 671));
        assertEquals(400, mismatch.getStatus());
        PaymentRules.assertPayable("PENDING", 671, 671);
    }
}
