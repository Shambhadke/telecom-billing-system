package com.nexustel.usage.repo;

import com.nexustel.usage.entity.UsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface UsageRepository extends JpaRepository<UsageRecord, String>, JpaSpecificationExecutor<UsageRecord> {
    List<UsageRecord> findByCustomerIdAndBillingPeriod(String customerId, String billingPeriod);
    List<UsageRecord> findTop10ByCustomerIdOrderByUsageDateDesc(String customerId);
    List<UsageRecord> findByCustomerIdAndBillingPeriodAndBilledFalse(String customerId, String billingPeriod);
}
