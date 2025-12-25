package com.enterprise.broker.controller;

import com.enterprise.broker.dto.response.ApiResponse;
import com.enterprise.broker.entity.Counterparty;
import com.enterprise.broker.service.CounterpartyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/counterparties")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Counterparty", description = "Counterparty management")
public class CounterpartyController {
    
    private final CounterpartyService counterpartyService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('OPERATIONS', 'ADMIN')")
    @Operation(summary = "Create a new counterparty")
    public ResponseEntity<ApiResponse<Counterparty>> createCounterparty(@RequestBody Counterparty counterparty) {
        Counterparty created = counterpartyService.createCounterparty(counterparty);
        return ResponseEntity.ok(ApiResponse.success("Counterparty created successfully", created));
    }
    
    @GetMapping("/{counterpartyId}")
    @Operation(summary = "Get counterparty by ID")
    public ResponseEntity<ApiResponse<Counterparty>> getCounterpartyById(@PathVariable String counterpartyId) {
        Counterparty counterparty = counterpartyService.getCounterpartyById(counterpartyId);
        return ResponseEntity.ok(ApiResponse.success(counterparty));
    }
    
    @GetMapping
    @Operation(summary = "Get all counterparties")
    public ResponseEntity<ApiResponse<List<Counterparty>>> getAllCounterparties() {
        List<Counterparty> counterparties = counterpartyService.getAllCounterparties();
        return ResponseEntity.ok(ApiResponse.success(counterparties));
    }
    
    @PutMapping("/{counterpartyId}/approve")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER', 'ADMIN')")
    @Operation(summary = "Approve a counterparty")
    public ResponseEntity<ApiResponse<Counterparty>> approveCounterparty(@PathVariable String counterpartyId) {
        Counterparty counterparty = counterpartyService.approveCounterparty(counterpartyId);
        return ResponseEntity.ok(ApiResponse.success("Counterparty approved successfully", counterparty));
    }
}
