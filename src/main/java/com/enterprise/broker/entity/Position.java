package com.enterprise.broker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "positions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Position extends BaseEntity {
    
    @Column(nullable = false)
    private String symbol;
    
    @Column(nullable = false)
    private String accountId;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal averagePrice;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal marketValue;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal unrealizedPnL;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal realizedPnL;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal exposure;
}
