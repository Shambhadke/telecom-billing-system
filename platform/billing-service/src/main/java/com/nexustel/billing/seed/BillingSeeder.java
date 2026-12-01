package com.nexustel.billing.seed;

import com.nexustel.common.DemoIds;
import com.nexustel.common.dto.InvoiceDetails;
import com.nexustel.billing.entity.Invoice;
import com.nexustel.billing.repo.InvoiceRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(name = "tbs.seed.enabled", havingValue = "true", matchIfMissing = true)
public class BillingSeeder implements ApplicationRunner {
    private final InvoiceRepository invoices;

    public BillingSeeder(InvoiceRepository invoices) {
        this.invoices = invoices;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (invoices.count() > 0) {
            return;
        }
        InvoiceDetails saver = details("Standard Saver 499", 5, 7, 2, 50, 100, 120, 20);
        save(DemoIds.INV_10001, "INV10001", DemoIds.CUST_1, "2026-10", 499, 120, 100, 20, 50, 102, 671, "PENDING",
                "2026-10-25T00:00:00Z", "2026-10-07T00:00:00Z", saver);
        save(DemoIds.INV_10000, "INV10000", DemoIds.CUST_1, "2026-09", 499, 0, 0, 0, 0, 90, 589, "PAID",
                "2026-09-25T00:00:00Z", "2026-09-05T00:00:00Z",
                details("Standard Saver 499", 5, 4.8, 0, 50, 100, 75, 0));
        save(DemoIds.INV_10002, "INV10002", DemoIds.CUST_2, "2026-09", 799, 0, 0, 0, 100, 126, 825, "PAID",
                "2026-09-28T00:00:00Z", "2026-09-08T00:00:00Z",
                details("Unlimited Pro 799", 25, 22, 0, 40, 300, 150, 0));
    }

    private void save(String id, String number, String customerId, String period, double base, double usage, double data,
                      double sms, double discount, double tax, double total, String status, String due, String generated,
                      InvoiceDetails details) {
        Invoice invoice = new Invoice();
        invoice.setId(id);
        invoice.setInvoiceNumber(number);
        invoice.setCustomerId(customerId);
        invoice.setBillingPeriod(period);
        invoice.setBaseAmount(base);
        invoice.setUsageAmount(usage);
        invoice.setDataCharge(data);
        invoice.setSmsCharge(sms);
        invoice.setDiscount(discount);
        invoice.setTax(tax);
        invoice.setTotalAmount(total);
        invoice.setStatus(status);
        invoice.setDueDate(Instant.parse(due));
        invoice.setGeneratedDate(Instant.parse(generated));
        invoice.setDetails(details);
        invoice.setCreatedAt(Instant.parse(generated));
        invoice.setUpdatedAt(Instant.parse(generated));
        invoices.save(invoice);
    }

    private InvoiceDetails details(String plan, double includedData, double actualData, double extraData, double rate,
                                   double includedSms, double actualSms, double extraSms) {
        InvoiceDetails details = new InvoiceDetails();
        details.setPlanName(plan);
        details.setIncludedDataGB(includedData);
        details.setActualDataGB(actualData);
        details.setExtraDataGB(extraData);
        details.setDataRatePerGB(rate);
        details.setIncludedSms(includedSms);
        details.setActualSms(actualSms);
        details.setExtraSms(extraSms);
        details.setTaxRate(0.18);
        return details;
    }
}
