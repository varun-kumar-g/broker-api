package com.enterprise.broker.controller;

import com.enterprise.broker.dto.response.ApiResponse;
import com.enterprise.broker.entity.Settlement;
import com.enterprise.broker.service.SettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Settlement", description = "Trade settlement handling")
public class SettlementController {
    
    private final SettlementService settlementService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('OPERATIONS', 'ADMIN')")
    @Operation(summary = "Create a settlement")
    public ResponseEntity<ApiResponse<Settlement>> createSettlement(
            @RequestParam String tradeId,
            @RequestParam LocalDate settlementDate,
            @RequestParam BigDecimal amount,
            @RequestParam String currency) {
        Settlement settlement = settlementService.createSettlement(tradeId, settlementDate, amount, currency);
        return ResponseEntity.ok(ApiResponse.success("Settlement created successfully", settlement));
    }
    
    @GetMapping("/{settlementId}")
    @Operation(summary = "Get settlement by ID")
    public ResponseEntity<ApiResponse<Settlement>> getSettlementById(@PathVariable String settlementId) {
        Settlement settlement = settlementService.getSettlementById(settlementId);
        return ResponseEntity.ok(ApiResponse.success(settlement));
    }
    
    @GetMapping("/trade/{tradeId}")
    @Operation(summary = "Get settlements for a trade")
    public ResponseEntity<ApiResponse<List<Settlement>>> getSettlementsByTradeId(@PathVariable String tradeId) {
        List<Settlement> settlements = settlementService.getSettlementsByTradeId(tradeId);
        return ResponseEntity.ok(ApiResponse.success(settlements));
    }
    
    @PutMapping("/{settlementId}/settle")
    @PreAuthorize("hasAnyRole('OPERATIONS', 'ADMIN')")
    @Operation(summary = "Mark settlement as settled")
    public ResponseEntity<ApiResponse<Settlement>> settlePayment(
            @PathVariable String settlementId,
            @RequestParam String confirmationNumber) {
        Settlement settlement = settlementService.settlePayment(settlementId, confirmationNumber);
        return ResponseEntity.ok(ApiResponse.success("Settlement completed successfully", settlement));
    }
}
