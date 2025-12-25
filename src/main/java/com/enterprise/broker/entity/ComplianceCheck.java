package com.enterprise.broker.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "compliance_checks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class ComplianceCheck extends BaseEntity {
    
    @Column(unique = true, nullable = false)
    private String checkId;
    
    @Column(nullable = false)
    private String tradeId;
    
    @Column(nullable = false)
    private String checkType;
    
    @Column(nullable = false)
    private String status; // PASSED, FAILED, PENDING
    
    private String reviewer;
    private String comments;
    private String failureReason;
}
