package com.nexustel.catalog.repo;

import com.nexustel.catalog.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlanRepository extends JpaRepository<Plan, String> {
    List<Plan> findByStatusNotOrderByMonthlyPriceAsc(String status);
    Optional<Plan> findByPlanCode(String planCode);
    Optional<Plan> findFirstByStatusOrderByMonthlyPriceAsc(String status);
    long countByStatus(String status);
}
