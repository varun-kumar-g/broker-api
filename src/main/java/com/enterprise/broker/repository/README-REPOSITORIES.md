# JPA Repositories - Block Trade System

## 📁 All 9 Repository Files

These files go in: `src/main/java/com/enterprise/blocktrade/repository/`

---

## 📋 Repository Overview

| Repository | Entity | Key Query Methods | Purpose |
|------------|--------|-------------------|---------|
| **UserRepository** | User | findByUsername, existsByEmail | User authentication |
| **BlockTradeRepository** | BlockTrade | findByTradeId, findByStatus | Trade management |
| **OrderRepository** | Order | findByOrderId, findBySymbol | Order management |
| **QuoteRepository** | Quote | findByQuoteId, findByIsActiveTrue | Quote retrieval |
| **CounterpartyRepository** | Counterparty | findByCounterpartyId, findByIsApprovedTrue | Counterparty mgmt |
| **PositionRepository** | Position | findBySymbolAndAccountId | Position tracking |
| **ComplianceCheckRepository** | ComplianceCheck | findByTradeId, findByStatus | Compliance checks |
| **SettlementRepository** | Settlement | findByTradeId, findBySettlementDate | Settlement processing |
| **NotificationRepository** | Notification | findByRecipient, findByIsReadFalse | Notifications |

**Total: 9 repositories**

---

## 🏗️ Base Repository Pattern

All repositories extend `JpaRepository<Entity, Long>`:

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Custom query methods
}
```

**Inherited Methods (from JpaRepository):**
- `save(entity)` - Save or update
- `findById(id)` - Find by primary key
- `findAll()` - Get all records
- `deleteById(id)` - Delete by ID
- `count()` - Count records
- `existsById(id)` - Check existence

---

## 1️⃣ UserRepository.java

**Entity:** User
**Primary Key:** Long id

**Custom Methods:**
```java
Optional<User> findByUsername(String username);
Optional<User> findByEmail(String email);
boolean existsByUsername(String username);
boolean existsByEmail(String email);
```

**Usage:**
```java
// Find user for authentication
Optional<User> user = userRepository.findByUsername("trader1");

// Check if username exists before registration
if (userRepository.existsByUsername("trader1")) {
    throw new RuntimeException("Username already exists");
}

// Find by email
User user = userRepository.findByEmail("user@example.com")
    .orElseThrow(() -> new RuntimeException("User not found"));
```

**SQL Generated:**
```sql
SELECT * FROM users WHERE username = ?
SELECT * FROM users WHERE email = ?
SELECT COUNT(*) > 0 FROM users WHERE username = ?
```

---

## 2️⃣ BlockTradeRepository.java

**Entity:** BlockTrade
**Primary Key:** Long id

**Custom Methods:**
```java
Optional<BlockTrade> findByTradeId(String tradeId);
List<BlockTrade> findByStatus(TradeStatus status);
List<BlockTrade> findBySymbol(String symbol);
List<BlockTrade> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
List<BlockTrade> findByCounterpartyId(Long counterpartyId);
```

**Usage:**
```java
// Find by business ID
BlockTrade trade = repository.findByTradeId("BT-ABC123")
    .orElseThrow(() -> new RuntimeException("Trade not found"));

// Get all pending trades
List<BlockTrade> pending = repository.findByStatus(TradeStatus.PENDING);

// Get trades for a symbol
List<BlockTrade> appleTrades = repository.findBySymbol("AAPL");

// Get today's trades
LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
LocalDateTime endOfDay = startOfDay.plusDays(1);
List<BlockTrade> today = repository.findByCreatedAtBetween(startOfDay, endOfDay);

// Get trades with specific counterparty
List<BlockTrade> cpTrades = repository.findByCounterpartyId(1L);
```

---

## 3️⃣ OrderRepository.java

**Entity:** Order
**Primary Key:** Long id

**Custom Methods:**
```java
Optional<Order> findByOrderId(String orderId);
List<Order> findByStatus(TradeStatus status);
List<Order> findBySymbol(String symbol);
Optional<Order> findByClientOrderId(String clientOrderId);
```

**Usage:**
```java
// Find by order ID
Order order = repository.findByOrderId("ORD-XYZ789")
    .orElseThrow(() -> new RuntimeException("Order not found"));

// Get executing orders
List<Order> executing = repository.findByStatus(TradeStatus.EXECUTING);

// Find by client reference
Order order = repository.findByClientOrderId("CLIENT-001")
    .orElse(null);
```

---

## 4️⃣ QuoteRepository.java

**Entity:** Quote  
**Primary Key:** Long id

**Custom Methods:**
```java
Optional<Quote> findByQuoteId(String quoteId);
List<Quote> findBySymbol(String symbol);
List<Quote> findByIsActiveTrue();
```

**Usage:**
```java
// Find specific quote
Quote quote = repository.findByQuoteId("QT-AAA111")
    .orElseThrow(() -> new RuntimeException("Quote not found"));

// Get all active quotes
List<Quote> active = repository.findByIsActiveTrue();

// Get quotes for symbol
List<Quote> quotes = repository.findBySymbol("MSFT");
```

---

## 5️⃣ CounterpartyRepository.java

**Entity:** Counterparty
**Primary Key:** Long id

**Custom Methods:**
```java
Optional<Counterparty> findByCounterpartyId(String counterpartyId);
List<Counterparty> findByIsActiveTrue();
List<Counterparty> findByIsApprovedTrue();
```

**Usage:**
```java
// Find counterparty
Counterparty cp = repository.findByCounterpartyId("CP-001")
    .orElseThrow(() -> new RuntimeException("Counterparty not found"));

// Get approved counterparties for trading
List<Counterparty> approved = repository.findByIsApprovedTrue();

// Get active counterparties
List<Counterparty> active = repository.findByIsActiveTrue();
```

---

## 6️⃣ PositionRepository.java

**Entity:** Position
**Primary Key:** Long id

**Custom Methods:**
```java
Optional<Position> findBySymbolAndAccountId(String symbol, String accountId);
List<Position> findByAccountId(String accountId);
List<Position> findBySymbol(String symbol);
```

**Usage:**
```java
// Get specific position
Position pos = repository.findBySymbolAndAccountId("AAPL", "ACC-001")
    .orElse(null);

// Get all positions for account
List<Position> positions = repository.findByAccountId("ACC-001");

// Get all positions for a symbol
List<Position> symbolPos = repository.findBySymbol("AAPL");
```

---

## 7️⃣ ComplianceCheckRepository.java

**Entity:** ComplianceCheck
**Primary Key:** Long id

**Custom Methods:**
```java
Optional<ComplianceCheck> findByCheckId(String checkId);
List<ComplianceCheck> findByTradeId(String tradeId);
List<ComplianceCheck> findByStatus(String status);
```

**Usage:**
```java
// Find specific check
ComplianceCheck check = repository.findByCheckId("CC-123")
    .orElseThrow(() -> new RuntimeException("Check not found"));

// Get all checks for a trade
List<ComplianceCheck> checks = repository.findByTradeId("BT-ABC123");

// Get pending checks
List<ComplianceCheck> pending = repository.findByStatus("PENDING");
```

---

## 8️⃣ SettlementRepository.java

**Entity:** Settlement
**Primary Key:** Long id

**Custom Methods:**
```java
Optional<Settlement> findBySettlementId(String settlementId);
List<Settlement> findByTradeId(String tradeId);
List<Settlement> findByStatus(String status);
List<Settlement> findBySettlementDate(LocalDate date);
```

**Usage:**
```java
// Find settlement
Settlement settlement = repository.findBySettlementId("ST-999")
    .orElseThrow(() -> new RuntimeException("Settlement not found"));

// Get settlements for trade
List<Settlement> settlements = repository.findByTradeId("BT-ABC123");

// Get pending settlements
List<Settlement> pending = repository.findByStatus("PENDING");

// Get settlements due today
List<Settlement> today = repository.findBySettlementDate(LocalDate.now());
```

---

## 9️⃣ NotificationRepository.java

**Entity:** Notification
**Primary Key:** Long id

**Custom Methods:**
```java
List<Notification> findByRecipient(String recipient);
List<Notification> findByRelatedTradeId(String tradeId);
List<Notification> findByIsReadFalse();
List<Notification> findByIsSentFalse();
```

**Usage:**
```java
// Get user notifications
List<Notification> userNotifs = repository.findByRecipient("trader1");

// Get trade notifications
List<Notification> tradeNotifs = repository.findByRelatedTradeId("BT-ABC123");

// Get unread notifications
List<Notification> unread = repository.findByIsReadFalse();

// Get unsent notifications (for processing)
List<Notification> unsent = repository.findByIsSentFalse();
```

---

## 🎯 Spring Data JPA Query Methods

### Method Naming Convention

**Pattern:** `findBy[Property][Condition]`

**Examples:**
```java
// Equals
findByUsername(String username)
findByStatus(TradeStatus status)

// Boolean properties
findByIsActiveTrue()
findByIsApprovedFalse()

// Multiple conditions
findBySymbolAndAccountId(String symbol, String accountId)

// Between
findByCreatedAtBetween(LocalDateTime start, LocalDateTime end)

// List results
List<Entity> findByStatus(Status status)

// Optional results
Optional<Entity> findByTradeId(String tradeId)

// Boolean checks
boolean existsByUsername(String username)
```

### Supported Keywords
- `findBy...` - Query
- `existsBy...` - Boolean check
- `countBy...` - Count
- `deleteBy...` - Delete
- `And` - Combine conditions
- `Or` - Alternative conditions
- `Between` - Range query
- `LessThan` - Less than
- `GreaterThan` - Greater than
- `Like` - String pattern
- `OrderBy...Asc/Desc` - Sorting

---

## 🔧 Advanced Repository Features

### Custom Queries with @Query

```java
@Repository
public interface BlockTradeRepository extends JpaRepository<BlockTrade, Long> {
    
    @Query("SELECT t FROM BlockTrade t WHERE t.symbol = :symbol AND t.status = :status")
    List<BlockTrade> findCustom(@Param("symbol") String symbol, 
                                @Param("status") TradeStatus status);
    
    // Native SQL
    @Query(value = "SELECT * FROM block_trades WHERE symbol = ?1", nativeQuery = true)
    List<BlockTrade> findBySymbolNative(String symbol);
}
```

### Pagination Support

```java
@Repository
public interface BlockTradeRepository extends JpaRepository<BlockTrade, Long> {
    Page<BlockTrade> findByStatus(TradeStatus status, Pageable pageable);
}

// Usage
Pageable pageable = PageRequest.of(0, 20, Sort.by("createdAt").descending());
Page<BlockTrade> page = repository.findByStatus(TradeStatus.PENDING, pageable);
```

### Sorting

```java
// In repository
List<BlockTrade> findByStatusOrderByCreatedAtDesc(TradeStatus status);

// Or at call time
Sort sort = Sort.by("createdAt").descending();
List<BlockTrade> trades = repository.findByStatus(TradeStatus.PENDING, sort);
```

---

## 💡 Best Practices

### 1. Use Optional for Single Results
```java
// GOOD ✅
Optional<User> findByUsername(String username);

// AVOID ❌
User findByUsername(String username);  // Returns null if not found
```

### 2. Use List for Multiple Results
```java
// GOOD ✅
List<BlockTrade> findByStatus(TradeStatus status);

// AVOID ❌
Set<BlockTrade> findByStatus(TradeStatus status);  // Less predictable
```

### 3. Boolean Methods for Existence Checks
```java
// GOOD ✅ - Efficient
boolean existsByUsername(String username);

// AVOID ❌ - Fetches entire object
Optional<User> user = findByUsername(username);
boolean exists = user.isPresent();
```

### 4. Use Between for Date Ranges
```java
// GOOD ✅
List<Trade> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

// AVOID ❌ - More complex
@Query("SELECT t FROM Trade t WHERE t.createdAt >= :start AND t.createdAt < :end")
```

### 5. Always Use @Repository Annotation
```java
// GOOD ✅
@Repository
public interface UserRepository extends JpaRepository<User, Long> {}

// WORKS but not recommended ❌
public interface UserRepository extends JpaRepository<User, Long> {}
```

---

## 🧪 Testing Repositories

### Repository Test Example
```java
@DataJpaTest
class UserRepositoryTest {
    
    @Autowired
    private UserRepository repository;
    
    @Test
    void testFindByUsername() {
        User user = User.builder()
            .username("trader1")
            .email("trader@test.com")
            .build();
        repository.save(user);
        
        Optional<User> found = repository.findByUsername("trader1");
        
        assertTrue(found.isPresent());
        assertEquals("trader1", found.get().getUsername());
    }
    
    @Test
    void testExistsByEmail() {
        User user = User.builder()
            .username("trader1")
            .email("trader@test.com")
            .build();
        repository.save(user);
        
        assertTrue(repository.existsByEmail("trader@test.com"));
        assertFalse(repository.existsByEmail("other@test.com"));
    }
}
```

---

## 📊 Performance Tips

### 1. Use Projections for Large Objects
```java
interface TradeProjection {
    String getTradeId();
    String getSymbol();
    TradeStatus getStatus();
}

List<TradeProjection> findByStatus(TradeStatus status);
```

### 2. Fetch Lazy Relationships Explicitly
```java
@Query("SELECT t FROM BlockTrade t LEFT JOIN FETCH t.counterparty WHERE t.tradeId = :id")
Optional<BlockTrade> findByTradeIdWithCounterparty(@Param("id") String id);
```

### 3. Use Batch Fetching
```java
@Entity
@BatchSize(size = 10)
public class BlockTrade {
    @ManyToOne(fetch = FetchType.LAZY)
    private Counterparty counterparty;
}
```

---

## ✅ Common Query Examples

### Find Active Items
```java
List<Quote> findByIsActiveTrue();
List<Counterparty> findByIsApprovedTrue();
```

### Date Queries
```java
List<Trade> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
List<Settlement> findBySettlementDate(LocalDate date);
```

### Multiple Conditions
```java
Optional<Position> findBySymbolAndAccountId(String symbol, String accountId);
```

### Related Entity Queries
```java
List<BlockTrade> findByCounterpartyId(Long id);
List<ComplianceCheck> findByTradeId(String tradeId);
```

---

## 📦 Dependencies

```xml
<!-- Spring Data JPA - Provides repository support -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
```

---

**Last Updated:** December 2024
**Total Repositories:** 9
**Package:** com.enterprise.broker.repository
**Pattern:** Spring Data JPA Interface-based
