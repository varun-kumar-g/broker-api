package com.enterprise.broker.controller;

import com.enterprise.broker.dto.request.BlockTradeRequest;
import com.enterprise.broker.dto.response.ApiResponse;
import com.enterprise.broker.entity.BlockTrade;
import com.enterprise.broker.enums.TradeStatus;
import com.enterprise.broker.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Trade", description = "Block trade management")
public class TradeController {
    
    private final TradeService tradeService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('TRADER', 'ADMIN')")
    @Operation(summary = "Submit a new block trade")
    public ResponseEntity<ApiResponse<BlockTrade>> submitTrade(@Valid @RequestBody BlockTradeRequest request) {
        BlockTrade trade = tradeService.submitTrade(request);
        return ResponseEntity.ok(ApiResponse.success("Trade submitted successfully", trade));
    }
    
    @GetMapping("/{tradeId}")
    @Operation(summary = "Get trade by ID")
    public ResponseEntity<ApiResponse<BlockTrade>> getTradeById(@PathVariable String tradeId) {
        BlockTrade trade = tradeService.getTradeById(tradeId);
        return ResponseEntity.ok(ApiResponse.success(trade));
    }
    
    @GetMapping
    @Operation(summary = "Get all trades")
    public ResponseEntity<ApiResponse<List<BlockTrade>>> getAllTrades() {
        List<BlockTrade> trades = tradeService.getAllTrades();
        return ResponseEntity.ok(ApiResponse.success(trades));
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Get trades by status")
    public ResponseEntity<ApiResponse<List<BlockTrade>>> getTradesByStatus(@PathVariable TradeStatus status) {
        List<BlockTrade> trades = tradeService.getTradesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(trades));
    }
    
    @PutMapping("/{tradeId}/execute")
    @PreAuthorize("hasAnyRole('TRADER', 'ADMIN')")
    @Operation(summary = "Execute a trade")
    public ResponseEntity<ApiResponse<BlockTrade>> executeTrade(
            @PathVariable String tradeId,
            @RequestParam BigDecimal executedPrice,
            @RequestParam BigDecimal executedQuantity) {
        BlockTrade trade = tradeService.executeTrade(tradeId, executedPrice, executedQuantity);
        return ResponseEntity.ok(ApiResponse.success("Trade executed successfully", trade));
    }
    
    @PutMapping("/{tradeId}/cancel")
    @PreAuthorize("hasAnyRole('TRADER', 'ADMIN')")
    @Operation(summary = "Cancel a trade")
    public ResponseEntity<ApiResponse<BlockTrade>> cancelTrade(@PathVariable String tradeId) {
        BlockTrade trade = tradeService.cancelTrade(tradeId);
        return ResponseEntity.ok(ApiResponse.success("Trade cancelled successfully", trade));
    }
}
