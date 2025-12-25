package com.enterprise.broker.repository;

import com.enterprise.broker.entity.BlockTrade;
import com.enterprise.broker.enums.TradeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BlockTradeRepository extends JpaRepository<BlockTrade, Long> {
    Optional<BlockTrade> findByTradeId(String tradeId);
    List<BlockTrade> findByStatus(TradeStatus status);
    List<BlockTrade> findBySymbol(String symbol);
    List<BlockTrade> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<BlockTrade> findByCounterpartyId(Long counterpartyId);
}
