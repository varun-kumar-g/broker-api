package com.enterprise.broker.repository;

import com.enterprise.broker.entity.Quote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuoteRepository extends JpaRepository<Quote, Long> {
    Optional<Quote> findByQuoteId(String quoteId);
    List<Quote> findBySymbol(String symbol);
    List<Quote> findByIsActiveTrue();
}
