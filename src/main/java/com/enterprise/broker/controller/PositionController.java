package com.enterprise.broker.controller;

import com.enterprise.broker.dto.response.ApiResponse;
import com.enterprise.broker.entity.Position;
import com.enterprise.broker.service.PositionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/positions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Position", description = "Position tracking and exposure management")
public class PositionController {
    
    private final PositionService positionService;
    
    @GetMapping
    @Operation(summary = "Get all positions")
    public ResponseEntity<ApiResponse<List<Position>>> getAllPositions() {
        List<Position> positions = positionService.getAllPositions();
        return ResponseEntity.ok(ApiResponse.success(positions));
    }
    
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get positions by account")
    public ResponseEntity<ApiResponse<List<Position>>> getPositionsByAccount(@PathVariable String accountId) {
        List<Position> positions = positionService.getPositionsByAccount(accountId);
        return ResponseEntity.ok(ApiResponse.success(positions));
    }
    
    @GetMapping("/{symbol}/{accountId}")
    @Operation(summary = "Get specific position")
    public ResponseEntity<ApiResponse<Position>> getPosition(
            @PathVariable String symbol,
            @PathVariable String accountId) {
        Position position = positionService.getPosition(symbol, accountId);
        return ResponseEntity.ok(ApiResponse.success(position));
    }
}
