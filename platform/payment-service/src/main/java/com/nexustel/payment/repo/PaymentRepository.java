package com.nexustel.payment.repo;

import com.nexustel.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String>, JpaSpecificationExecutor<Payment> {
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
    List<Payment> findByInvoiceIdOrderByCreatedAtDesc(String invoiceId);
    List<Payment> findTop6ByStatusOrderByCreatedAtDesc(String status);

    @Query("select coalesce(sum(p.amount), 0), count(p) from Payment p where p.status = 'SUCCESS'")
    Object[] revenue();
}
