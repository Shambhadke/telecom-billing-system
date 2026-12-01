package com.nexustel.customer.repo;

import com.nexustel.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, String>, JpaSpecificationExecutor<Customer> {
    Optional<Customer> findByUserId(String userId);
    Optional<Customer> findByCustomerCodeIgnoreCase(String customerCode);
    List<Customer> findByIdIn(Collection<String> ids);
    long countByAccountStatus(String accountStatus);
}
