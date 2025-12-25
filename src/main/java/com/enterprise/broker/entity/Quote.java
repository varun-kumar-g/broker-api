package com.enterprise.broker.entity;

import com.enterprise.broker.enums.TradeSide;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "quotes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Quote extends BaseEntity {
    
    @Column(unique = true, nullable = false)
    private String quoteId;
    
    @Column(nullable = false)
    private String symbol;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeSide side;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal bidPrice;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal askPrice;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal midPrice;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal spread;
    
    private LocalDateTime validUntil;
    private boolean isActive = true;
}
