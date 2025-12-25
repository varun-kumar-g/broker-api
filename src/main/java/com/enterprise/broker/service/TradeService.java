package com.enterprise.broker.service;

import com.enterprise.broker.dto.request.BlockTradeRequest;
import com.enterprise.broker.entity.BlockTrade;
import com.enterprise.broker.entity.Counterparty;
import com.enterprise.broker.enums.TradeStatus;
import com.enterprise.broker.repository.BlockTradeRepository;
import com.enterprise.broker.repository.CounterpartyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TradeService {
    
    private final BlockTradeRepository tradeRepository;
    private final CounterpartyRepository counterpartyRepository;
    
    @Transactional
    public BlockTrade submitTrade(BlockTradeRequest request) {
        Counterparty counterparty = null;
        if (request.getCounterpartyId() != null) {
            counterparty = counterpartyRepository.findById(request.getCounterpartyId())
                    .orElseThrow(() -> new RuntimeException("Counterparty not found"));
        }
        
        BlockTrade trade = BlockTrade.builder()
                .tradeId("BT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .symbol(request.getSymbol())
                .side(request.getSide())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .status(TradeStatus.PENDING)
                .counterparty(counterparty)
                .executionVenue(request.getExecutionVenue())
                .notes(request.getNotes())
                .build();
        
        return tradeRepository.save(trade);
    }
    
    @Transactional
    public BlockTrade executeTrade(String tradeId, BigDecimal executedPrice, BigDecimal executedQuantity) {
        BlockTrade trade = tradeRepository.findByTradeId(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));
        
        trade.setStatus(TradeStatus.EXECUTED);
        trade.setExecutedPrice(executedPrice);
        trade.setExecutedQuantity(executedQuantity);
        trade.setExecutionTime(LocalDateTime.now());
        
        return tradeRepository.save(trade);
    }
    
    public BlockTrade getTradeById(String tradeId) {
        return tradeRepository.findByTradeId(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));
    }
    
    public List<BlockTrade> getAllTrades() {
        return tradeRepository.findAll();
    }
    
    public List<BlockTrade> getTradesByStatus(TradeStatus status) {
        return tradeRepository.findByStatus(status);
    }
    
    public List<BlockTrade> getTradesBySymbol(String symbol) {
        return tradeRepository.findBySymbol(symbol);
    }
    
    @Transactional
    public BlockTrade cancelTrade(String tradeId) {
        BlockTrade trade = tradeRepository.findByTradeId(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));
        
        trade.setStatus(TradeStatus.CANCELLED);
        return tradeRepository.save(trade);
    }
}
