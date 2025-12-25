package com.enterprise.broker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "counterparties")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Counterparty extends BaseEntity {
    
    @Column(unique = true, nullable = false)
    private String counterpartyId;
    
    @Column(nullable = false)
    private String name;

    private String legalEntity;

    private BigDecimal creditLimit;

    private BigDecimal currentExposure;
    
    private String legalEntityIdentifier;
    private String address;
    private String country;
    
    @Column(nullable = false)
    private String contactEmail;
    
    private String contactPhone;
    
    private boolean isActive = true;
    private boolean isApproved = false;
    
    private String riskRating;
    private String notes;
}
