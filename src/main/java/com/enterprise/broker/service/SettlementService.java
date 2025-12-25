package com.enterprise.broker.service;

import com.enterprise.broker.entity.Settlement;
import com.enterprise.broker.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SettlementService {
    
    private final SettlementRepository settlementRepository;
    
    @Transactional
    public Settlement createSettlement(String tradeId, LocalDate settlementDate, BigDecimal amount, String currency) {
        Settlement settlement = Settlement.builder()
                .settlementId("ST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .tradeId(tradeId)
                .settlementDate(settlementDate)
                .amount(amount)
                .currency(currency)
                .status("PENDING")
                .build();
        
        return settlementRepository.save(settlement);
    }
    
    public Settlement getSettlementById(String settlementId) {
        return settlementRepository.findBySettlementId(settlementId)
                .orElseThrow(() -> new RuntimeException("Settlement not found"));
    }
    
    public List<Settlement> getSettlementsByTradeId(String tradeId) {
        return settlementRepository.findByTradeId(tradeId);
    }
    
    public List<Settlement> getSettlementsByStatus(String status) {
        return settlementRepository.findByStatus(status);
    }
    
    @Transactional
    public Settlement settlePayment(String settlementId, String confirmationNumber) {
        Settlement settlement = getSettlementById(settlementId);
        settlement.setStatus("SETTLED");
        settlement.setConfirmationNumber(confirmationNumber);
        return settlementRepository.save(settlement);
    }
}
