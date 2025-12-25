package com.enterprise.broker.config;

import com.enterprise.broker.entity.Counterparty;
import com.enterprise.broker.entity.User;
import com.enterprise.broker.enums.UserRole;
import com.enterprise.broker.repository.CounterpartyRepository;
import com.enterprise.broker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final CounterpartyRepository counterpartyRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        loadUsers();
        loadCounterparties();
    }
    
    private void loadUsers() {
        if (userRepository.count() == 0) {
            // Create admin user
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@blocktrade.com")
                    .fullName("System Administrator")
                    .role(UserRole.ADMIN)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            
            // Create trader
            User trader = User.builder()
                    .username("trader")
                    .password(passwordEncoder.encode("trader123"))
                    .email("trader@blocktrade.com")
                    .fullName("John Trader")
                    .role(UserRole.TRADER)
                    .enabled(true)
                    .build();
            userRepository.save(trader);
            
            // Create compliance officer
            User compliance = User.builder()
                    .username("compliance")
                    .password(passwordEncoder.encode("compliance123"))
                    .email("compliance@blocktrade.com")
                    .fullName("Jane Compliance")
                    .role(UserRole.COMPLIANCE_OFFICER)
                    .enabled(true)
                    .build();
            userRepository.save(compliance);
            
            // Create operations user
            User operations = User.builder()
                    .username("operations")
                    .password(passwordEncoder.encode("operations123"))
                    .email("operations@blocktrade.com")
                    .fullName("Mike Operations")
                    .role(UserRole.OPERATIONS)
                    .enabled(true)
                    .build();
            userRepository.save(operations);
        }
    }
    
    private void loadCounterparties() {
        if (counterpartyRepository.count() == 0) {
            Counterparty cp1 = Counterparty.builder()
                    .counterpartyId("CP-DEMO001")
                    .name("Goldman Sachs")
                    .legalEntity("Goldman Sachs International")
                    .contactEmail("trading@gs.com")
                    .contactPhone("+1-212-902-1000")
                    .creditLimit(new BigDecimal("100000000"))
                    .currentExposure(BigDecimal.ZERO)
                    .isActive(true)
                    .build();
            counterpartyRepository.save(cp1);
            
            Counterparty cp2 = Counterparty.builder()
                    .counterpartyId("CP-DEMO002")
                    .name("JP Morgan")
                    .legalEntity("JP Morgan Securities LLC")
                    .contactEmail("trading@jpmorgan.com")
                    .contactPhone("+1-212-270-6000")
                    .creditLimit(new BigDecimal("150000000"))
                    .currentExposure(BigDecimal.ZERO)
                    .isActive(true)
                    .build();
            counterpartyRepository.save(cp2);
        }
    }
}
