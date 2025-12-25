package com.enterprise.broker.service;

import com.enterprise.broker.dto.request.QuoteRequest;
import com.enterprise.broker.entity.Quote;
import com.enterprise.broker.repository.QuoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuoteService {
    
    private final QuoteRepository quoteRepository;
    
    @Transactional
    public Quote requestQuote(QuoteRequest request) {
        // Simulate quote generation (in real system, this would call pricing engine)
        BigDecimal bidPrice = BigDecimal.valueOf(100.0 + Math.random() * 10);
        BigDecimal askPrice = bidPrice.add(BigDecimal.valueOf(0.5));
        BigDecimal midPrice = bidPrice.add(askPrice).divide(BigDecimal.valueOf(2));
        BigDecimal spread = askPrice.subtract(bidPrice);
        
        Quote quote = Quote.builder()
                .quoteId("QT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .symbol(request.getSymbol())
                .side(request.getSide())
                .quantity(request.getQuantity())
                .bidPrice(bidPrice)
                .askPrice(askPrice)
                .midPrice(midPrice)
                .spread(spread)
                .validUntil(LocalDateTime.now().plusMinutes(5))
                .isActive(true)
                .build();
        
        return quoteRepository.save(quote);
    }
    
    public Quote getQuoteById(String quoteId) {
        return quoteRepository.findByQuoteId(quoteId)
                .orElseThrow(() -> new RuntimeException("Quote not found"));
    }
    
    public List<Quote> getActiveQuotes() {
        return quoteRepository.findByIsActiveTrue();
    }
    
    public List<Quote> getQuotesBySymbol(String symbol) {
        return quoteRepository.findBySymbol(symbol);
    }
}
