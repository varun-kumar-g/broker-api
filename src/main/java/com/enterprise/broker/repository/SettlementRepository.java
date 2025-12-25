package com.enterprise.broker.repository;

import com.enterprise.broker.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    Optional<Settlement> findBySettlementId(String settlementId);
    List<Settlement> findByTradeId(String tradeId);
    List<Settlement> findByStatus(String status);
    List<Settlement> findBySettlementDate(LocalDate date);
}
