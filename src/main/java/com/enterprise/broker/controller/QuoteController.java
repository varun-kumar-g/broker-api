package com.enterprise.broker.controller;

import com.enterprise.broker.dto.request.QuoteRequest;
import com.enterprise.broker.dto.response.ApiResponse;
import com.enterprise.broker.entity.Quote;
import com.enterprise.broker.service.QuoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quotes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Quote", description = "Quote management for block trades")
public class QuoteController {
    
    private final QuoteService quoteService;
    
    @PostMapping
    @Operation(summary = "Request a new quote")
    public ResponseEntity<ApiResponse<Quote>> requestQuote(@Valid @RequestBody QuoteRequest request) {
        Quote quote = quoteService.requestQuote(request);
        return ResponseEntity.ok(ApiResponse.success("Quote generated successfully", quote));
    }
    
    @GetMapping("/{quoteId}")
    @Operation(summary = "Get quote by ID")
    public ResponseEntity<ApiResponse<Quote>> getQuoteById(@PathVariable String quoteId) {
        Quote quote = quoteService.getQuoteById(quoteId);
        return ResponseEntity.ok(ApiResponse.success(quote));
    }
    
    @GetMapping("/active")
    @Operation(summary = "Get all active quotes")
    public ResponseEntity<ApiResponse<List<Quote>>> getActiveQuotes() {
        List<Quote> quotes = quoteService.getActiveQuotes();
        return ResponseEntity.ok(ApiResponse.success(quotes));
    }
}
