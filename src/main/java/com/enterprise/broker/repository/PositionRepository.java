package com.enterprise.broker.repository;

import com.enterprise.broker.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PositionRepository extends JpaRepository<Position, Long> {
    Optional<Position> findBySymbolAndAccountId(String symbol, String accountId);
    List<Position> findByAccountId(String accountId);
    List<Position> findBySymbol(String symbol);
}
