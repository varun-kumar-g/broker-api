package com.enterprise.broker.service;

import com.enterprise.broker.entity.Position;
import com.enterprise.broker.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PositionService {
    
    private final PositionRepository positionRepository;
    
    public Position getPosition(String symbol, String accountId) {
        return positionRepository.findBySymbolAndAccountId(symbol, accountId)
                .orElse(null);
    }
    
    public List<Position> getAllPositions() {
        return positionRepository.findAll();
    }
    
    public List<Position> getPositionsByAccount(String accountId) {
        return positionRepository.findByAccountId(accountId);
    }
    
    @Transactional
    public Position updatePosition(String symbol, String accountId, BigDecimal quantity, BigDecimal price) {
        Position position = positionRepository.findBySymbolAndAccountId(symbol, accountId)
                .orElse(Position.builder()
                        .symbol(symbol)
                        .accountId(accountId)
                        .quantity(BigDecimal.ZERO)
                        .averagePrice(BigDecimal.ZERO)
                        .realizedPnL(BigDecimal.ZERO)
                        .build());
        
        // Update position
        BigDecimal newQuantity = position.getQuantity().add(quantity);
        position.setQuantity(newQuantity);
        position.setAveragePrice(price);
        
        // Calculate exposure and P&L (simplified)
        position.setExposure(newQuantity.multiply(price));
        
        return positionRepository.save(position);
    }
}
