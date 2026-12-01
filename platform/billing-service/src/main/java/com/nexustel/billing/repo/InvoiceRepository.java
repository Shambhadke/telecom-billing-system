package com.nexustel.billing.repo;

import com.nexustel.billing.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, String>, JpaSpecificationExecutor<Invoice> {
    Optional<Invoice> findByInvoiceNumberIgnoreCase(String invoiceNumber);
    List<Invoice> findByCustomerIdAndBillingPeriod(String customerId, String billingPeriod);
    List<Invoice> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    Page<Invoice> findByCustomerId(String customerId, Pageable pageable);
    Page<Invoice> findByStatus(String status, Pageable pageable);
    Page<Invoice> findByBillingPeriod(String billingPeriod, Pageable pageable);
    Page<Invoice> findByCustomerIdAndStatus(String customerId, String status, Pageable pageable);
    List<Invoice> findTop6ByOrderByCreatedAtDesc();

    @Query("select i.status, count(i), coalesce(sum(i.totalAmount), 0) from Invoice i group by i.status")
    List<Object[]> aggregateByStatus();
}
