package com.enterprise.broker.service;

import com.enterprise.broker.entity.ComplianceCheck;
import com.enterprise.broker.repository.ComplianceCheckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ComplianceService {
    
    private final ComplianceCheckRepository complianceCheckRepository;
    
    @Transactional
    public ComplianceCheck performCheck(String tradeId, String checkType) {
        // Simulate compliance check (in real system, this would call compliance engine)
        boolean passed = Math.random() > 0.1; // 90% pass rate
        
        ComplianceCheck check = ComplianceCheck.builder()
                .checkId("CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .tradeId(tradeId)
                .checkType(checkType)
                .status(passed ? "PASSED" : "FAILED")
                .failureReason(passed ? null : "Risk limit exceeded")
                .build();
        
        return complianceCheckRepository.save(check);
    }
    
    public List<ComplianceCheck> getChecksByTradeId(String tradeId) {
        return complianceCheckRepository.findByTradeId(tradeId);
    }
    
    public List<ComplianceCheck> getChecksByStatus(String status) {
        return complianceCheckRepository.findByStatus(status);
    }
    
    @Transactional
    public ComplianceCheck approveCheck(String checkId, String reviewer, String comments) {
        ComplianceCheck check = complianceCheckRepository.findByCheckId(checkId)
                .orElseThrow(() -> new RuntimeException("Compliance check not found"));
        
        check.setStatus("APPROVED");
        check.setReviewer(reviewer);
        check.setComments(comments);
        
        return complianceCheckRepository.save(check);
    }
}
