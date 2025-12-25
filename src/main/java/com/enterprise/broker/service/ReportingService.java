package com.enterprise.broker.service;

import com.enterprise.broker.entity.BlockTrade;
import com.enterprise.broker.repository.BlockTradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportingService {
    
    private final BlockTradeRepository tradeRepository;
    
    public Map<String, Object> generateDailyReport(LocalDateTime date) {
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        List<BlockTrade> trades = tradeRepository.findByCreatedAtBetween(startOfDay, endOfDay);
        
        BigDecimal totalVolume = trades.stream()
                .map(BlockTrade::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalValue = trades.stream()
                .map(t -> t.getQuantity().multiply(t.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> report = new HashMap<>();
        report.put("date", date.toLocalDate());
        report.put("totalTrades", trades.size());
        report.put("totalVolume", totalVolume);
        report.put("totalValue", totalValue);
        report.put("trades", trades);
        
        return report;
    }
    
    public Map<String, Object> generateVolumeReport(String symbol) {
        List<BlockTrade> trades = tradeRepository.findBySymbol(symbol);
        
        BigDecimal totalVolume = trades.stream()
                .map(BlockTrade::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> report = new HashMap<>();
        report.put("symbol", symbol);
        report.put("totalTrades", trades.size());
        report.put("totalVolume", totalVolume);
        
        return report;
    }
}
