package com.nexustel.payment.seed;

import com.nexustel.common.DemoIds;
import com.nexustel.payment.entity.Payment;
import com.nexustel.payment.repo.PaymentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "tbs.seed.enabled", havingValue = "true", matchIfMissing = true)
public class PaymentSeeder implements ApplicationRunner {
    private final PaymentRepository payments;

    public PaymentSeeder(PaymentRepository payments) {
        this.payments = payments;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (payments.count() > 0) {
            return;
        }
        save(DemoIds.PAY_1, DemoIds.INV_10000, DemoIds.CUST_1, 589, "TXN-20260920-8812", "IDEMP-INV10000-001", "UPI", "2026-09-20T00:00:00Z", "AUTH_SEPT_OK");
        save(DemoIds.PAY_2, DemoIds.INV_10002, DemoIds.CUST_2, 825, "TXN-20260925-9923", "IDEMP-INV10002-001", "CREDIT_CARD", "2026-09-25T00:00:00Z", "AUTH_CARD_OK");
    }

    private void save(String id, String invoiceId, String customerId, double amount, String txn, String key, String method, String paidAt, String auth) {
        Payment payment = new Payment();
        payment.setId(id);
        payment.setInvoiceId(invoiceId);
        payment.setCustomerId(customerId);
        payment.setAmount(amount);
        payment.setTransactionId(txn);
        payment.setIdempotencyKey(key);
        payment.setPaymentMethod(method);
        payment.setStatus("SUCCESS");
        payment.setGatewayResponse(Map.of("authCode", auth, "status", "SUCCESS"));
        payment.setPaidAt(Instant.parse(paidAt));
        payment.setCreatedAt(Instant.parse(paidAt));
        payment.setUpdatedAt(Instant.parse(paidAt));
        payments.save(payment);
    }
}
