package com.nexustel.catalog.repo;

import com.nexustel.catalog.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {
    Optional<Subscription> findFirstByCustomerIdAndStatus(String customerId, String status);
    List<Subscription> findByCustomerIdAndStatus(String customerId, String status);
    List<Subscription> findByStatus(String status);
    long countByStatus(String status);
}
