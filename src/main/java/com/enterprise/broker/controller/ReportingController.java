package com.enterprise.broker.controller;

import com.enterprise.broker.dto.response.ApiResponse;
import com.enterprise.broker.service.ReportingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reporting", description = "Regulatory and internal reports")
public class ReportingController {
    
    private final ReportingService reportingService;
    
    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('RISK_MANAGER', 'ADMIN')")
    @Operation(summary = "Generate daily trading report")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDailyReport(
            @RequestParam LocalDateTime date) {
        Map<String, Object> report = reportingService.generateDailyReport(date);
        return ResponseEntity.ok(ApiResponse.success("Daily report generated successfully", report));
    }
    
    @GetMapping("/volume")
    @PreAuthorize("hasAnyRole('RISK_MANAGER', 'ADMIN')")
    @Operation(summary = "Generate volume report by symbol")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVolumeReport(
            @RequestParam String symbol) {
        Map<String, Object> report = reportingService.generateVolumeReport(symbol);
        return ResponseEntity.ok(ApiResponse.success("Volume report generated successfully", report));
    }
}
