package com.nexustel.customer.seed;

import com.nexustel.common.DemoIds;
import com.nexustel.common.dto.Address;
import com.nexustel.customer.entity.Customer;
import com.nexustel.customer.repo.CustomerRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(name = "tbs.seed.enabled", havingValue = "true", matchIfMissing = true)
public class CustomerSeeder implements ApplicationRunner {
    private final CustomerRepository customers;

    public CustomerSeeder(CustomerRepository customers) {
        this.customers = customers;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (customers.count() > 0) {
            return;
        }
        save(DemoIds.CUST_1, DemoIds.USER_1, "CUST1001", "+91 98765 43210",
                new Address("42 MG Road, Indiranagar", "Bengaluru", "Karnataka", "560038"));
        save(DemoIds.CUST_2, DemoIds.USER_2, "CUST1002", "+91 91234 56789",
                new Address("15 Bandra Kurla Complex", "Mumbai", "Maharashtra", "400051"));
        save(DemoIds.CUST_3, DemoIds.USER_3, "CUST1003", "+91 99887 76655",
                new Address("88 Cyber City, DLF Phase 2", "Gurugram", "Haryana", "122002"));
    }

    private void save(String id, String userId, String code, String phone, Address address) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setUserId(userId);
        customer.setCustomerCode(code);
        customer.setPhone(phone);
        customer.setAddress(address);
        customer.setAccountStatus("ACTIVE");
        Instant now = Instant.parse("2026-09-01T00:00:00Z");
        customer.setCreatedAt(now);
        customer.setUpdatedAt(now);
        customers.save(customer);
    }
}
