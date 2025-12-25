package com.enterprise.broker.controller;

import com.enterprise.broker.dto.response.ApiResponse;
import com.enterprise.broker.entity.ComplianceCheck;
import com.enterprise.broker.service.ComplianceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Compliance", description = "Pre-trade compliance checks and approvals")
public class ComplianceController {
    
    private final ComplianceService complianceService;
    
    @PostMapping("/check")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER', 'ADMIN')")
    @Operation(summary = "Perform compliance check")
    public ResponseEntity<ApiResponse<ComplianceCheck>> performCheck(
            @RequestParam String tradeId,
            @RequestParam String checkType) {
        ComplianceCheck check = complianceService.performCheck(tradeId, checkType);
        return ResponseEntity.ok(ApiResponse.success("Compliance check completed", check));
    }
    
    @GetMapping("/trade/{tradeId}")
    @Operation(summary = "Get compliance checks for a trade")
    public ResponseEntity<ApiResponse<List<ComplianceCheck>>> getChecksByTradeId(@PathVariable String tradeId) {
        List<ComplianceCheck> checks = complianceService.getChecksByTradeId(tradeId);
        return ResponseEntity.ok(ApiResponse.success(checks));
    }
    
    @PutMapping("/{checkId}/approve")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER', 'ADMIN')")
    @Operation(summary = "Approve a compliance check")
    public ResponseEntity<ApiResponse<ComplianceCheck>> approveCheck(
            @PathVariable String checkId,
            @RequestParam String reviewer,
            @RequestParam(required = false) String comments) {
        ComplianceCheck check = complianceService.approveCheck(checkId, reviewer, comments);
        return ResponseEntity.ok(ApiResponse.success("Compliance check approved", check));
    }
}
