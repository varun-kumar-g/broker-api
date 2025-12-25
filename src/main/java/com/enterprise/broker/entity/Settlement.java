package com.enterprise.broker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "settlements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Settlement extends BaseEntity {
    
    @Column(unique = true, nullable = false)
    private String settlementId;
    
    @Column(nullable = false)
    private String tradeId;
    
    @Column(nullable = false)
    private LocalDate settlementDate;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;
    
    @Column(nullable = false)
    private String currency;
    
    @Column(nullable = false)
    private String status; // PENDING, SETTLED, FAILED
    
    private String settlementAccount;
    private String confirmationNumber;
    private String notes;
}
