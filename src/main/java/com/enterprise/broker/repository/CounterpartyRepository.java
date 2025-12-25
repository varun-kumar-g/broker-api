package com.enterprise.broker.repository;

import com.enterprise.broker.entity.Counterparty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CounterpartyRepository extends JpaRepository<Counterparty, Long> {
    Optional<Counterparty> findByCounterpartyId(String counterpartyId);
    List<Counterparty> findByIsActiveTrue();
    List<Counterparty> findByIsApprovedTrue();
}
