package com.enterprise.broker.service;

import com.enterprise.broker.entity.Counterparty;
import com.enterprise.broker.repository.CounterpartyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CounterpartyService {
    
    private final CounterpartyRepository counterpartyRepository;
    
    @Transactional
    public Counterparty createCounterparty(Counterparty counterparty) {
        counterparty.setCounterpartyId("CP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return counterpartyRepository.save(counterparty);
    }
    
    public Counterparty getCounterpartyById(String counterpartyId) {
        return counterpartyRepository.findByCounterpartyId(counterpartyId)
                .orElseThrow(() -> new RuntimeException("Counterparty not found"));
    }
    
    public List<Counterparty> getAllCounterparties() {
        return counterpartyRepository.findAll();
    }
    
    public List<Counterparty> getActiveCounterparties() {
        return counterpartyRepository.findByIsActiveTrue();
    }
    
    public List<Counterparty> getApprovedCounterparties() {
        return counterpartyRepository.findByIsApprovedTrue();
    }
    
    @Transactional
    public Counterparty approveCounterparty(String counterpartyId) {
        Counterparty counterparty = getCounterpartyById(counterpartyId);
        counterparty.setApproved(true);
        return counterpartyRepository.save(counterparty);
    }
    
    @Transactional
    public Counterparty updateCounterparty(String counterpartyId, Counterparty updates) {
        Counterparty counterparty = getCounterpartyById(counterpartyId);
        counterparty.setName(updates.getName());
        counterparty.setAddress(updates.getAddress());
        counterparty.setCountry(updates.getCountry());
        counterparty.setContactEmail(updates.getContactEmail());
        counterparty.setContactPhone(updates.getContactPhone());
        counterparty.setRiskRating(updates.getRiskRating());
        counterparty.setNotes(updates.getNotes());
        return counterpartyRepository.save(counterparty);
    }
}
