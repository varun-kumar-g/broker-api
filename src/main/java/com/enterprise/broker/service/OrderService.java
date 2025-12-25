package com.enterprise.broker.service;

import com.enterprise.broker.dto.request.OrderRequest;
import com.enterprise.broker.entity.Order;
import com.enterprise.broker.enums.TradeStatus;
import com.enterprise.broker.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    
    @Transactional
    public Order createOrder(OrderRequest request) {
        Order order = Order.builder()
                .orderId("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .symbol(request.getSymbol())
                .orderType(request.getOrderType())
                .side(request.getSide())
                .quantity(request.getQuantity())
                .limitPrice(request.getLimitPrice())
                .filledQuantity(BigDecimal.ZERO)
                .status(TradeStatus.PENDING)
                .expiryTime(request.getExpiryTime())
                .clientOrderId(request.getClientOrderId())
                .build();
        
        return orderRepository.save(order);
    }
    
    public Order getOrderById(String orderId) {
        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public List<Order> getOrdersByStatus(TradeStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    @Transactional
    public Order cancelOrder(String orderId) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setStatus(TradeStatus.CANCELLED);
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order updateOrder(String orderId, BigDecimal filledQuantity, BigDecimal averagePrice) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setFilledQuantity(filledQuantity);
        order.setAveragePrice(averagePrice);
        
        if (filledQuantity.compareTo(order.getQuantity()) >= 0) {
            order.setStatus(TradeStatus.EXECUTED);
        } else {
            order.setStatus(TradeStatus.EXECUTING);
        }
        
        return orderRepository.save(order);
    }
}
