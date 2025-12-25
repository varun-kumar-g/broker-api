package com.enterprise.broker.entity;

import com.enterprise.broker.enums.OrderType;
import com.enterprise.broker.enums.TradeSide;
import com.enterprise.broker.enums.TradeStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Order extends BaseEntity {
    
    @Column(unique = true, nullable = false)
    private String orderId;
    
    @Column(nullable = false)
    private String symbol;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType orderType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeSide side;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal limitPrice;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal filledQuantity;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal averagePrice;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeStatus status;
    
    private LocalDateTime expiryTime;
    private String clientOrderId;
}
