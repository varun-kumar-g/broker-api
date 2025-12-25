package com.enterprise.broker.repository;

import com.enterprise.broker.entity.ComplianceCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplianceCheckRepository extends JpaRepository<ComplianceCheck, Long> {
    Optional<ComplianceCheck> findByCheckId(String checkId);
    List<ComplianceCheck> findByTradeId(String tradeId);
    List<ComplianceCheck> findByStatus(String status);
}
