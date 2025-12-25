package com.enterprise.broker.entity;

import com.enterprise.broker.enums.TradeSide;
import com.enterprise.broker.enums.TradeStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "block_trades")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class BlockTrade extends BaseEntity {
    
    @Column(unique = true, nullable = false)
    private String tradeId;
    
    @Column(nullable = false)
    private String symbol;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeSide side;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal executedPrice;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal executedQuantity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeStatus status;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_id")
    private Counterparty counterparty;
    
    private LocalDateTime executionTime;
    private LocalDateTime settlementDate;
    
    private String executionVenue;
    private String notes;
}
