package com.enterprise.broker.repository;

import com.enterprise.broker.entity.Order;
import com.enterprise.broker.enums.TradeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderId(String orderId);
    List<Order> findByStatus(TradeStatus status);
    List<Order> findBySymbol(String symbol);
    Optional<Order> findByClientOrderId(String clientOrderId);
}
