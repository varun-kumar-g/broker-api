# Business Services - Block Trade System

## 📁 All 11 Service Files

These files go in: `src/main/java/com/enterprise/blocktrade/service/`

---

## 📋 Service Overview

| Service | Purpose | Key Methods | Transactions |
|---------|---------|-------------|--------------|
| **AuthService** | User authentication | register(), login() | Yes |
| **TradeService** | Trade management | submitTrade(), executeTrade() | Yes |
| **OrderService** | Order management | createOrder(), cancelOrder() | Yes |
| **QuoteService** | Quote generation | requestQuote(), getActiveQuotes() | Yes |
| **CounterpartyService** | Counterparty mgmt | createCounterparty(), approveCounterparty() | Yes |
| **PositionService** | Position tracking | getPosition(), updatePosition() | Read-only |
| **ComplianceService** | Compliance checks | performCheck(), approveCheck() | Yes |
| **SettlementService** | Settlement processing | createSettlement(), settlePayment() | Yes |
| **NotificationService** | Notification system | createNotification(), markAsRead() | Yes |
| **ReportingService** | Report generation | generateDailyReport(), generateVolumeReport() | Read-only |
| **CustomUserDetailsService** | Spring Security | loadUserByUsername() | Read-only |

**Total: 11 services**

---

## 🏗️ Service Layer Architecture

```
Controller Layer (REST endpoints)
        ↓
Service Layer (Business logic) ← YOU ARE HERE
        ↓
Repository Layer (Data access)
        ↓
Database
```

**Service Layer Responsibilities:**
- Business logic implementation
- Transaction management
- Data validation
- Exception handling
- Coordination between repositories

---

## 1️⃣ AuthService.java

**Purpose:** User registration and authentication

**Dependencies:**
- UserRepository
- PasswordEncoder (BCrypt)
- JwtUtil
- AuthenticationManager

**Methods:**

### register(RegisterRequest)
```java
@Transactional
public AuthResponse register(RegisterRequest request)
```

**Flow:**
1. Check if username exists
2. Check if email exists
3. Hash password with BCrypt
4. Save user to database
5. Generate JWT token
6. Return token + user info

**Example:**
```java
RegisterRequest request = new RegisterRequest();
request.setUsername("trader1");
request.setPassword("password123");
request.setEmail("trader@example.com");
request.setRole(UserRole.TRADER);

AuthResponse response = authService.register(request);
String token = response.getToken(); // Use this for authentication
```

**Throws:**
- RuntimeException("Username already exists")
- RuntimeException("Email already exists")

---

### login(LoginRequest)
```java
public AuthResponse login(LoginRequest request)
```

**Flow:**
1. Authenticate with Spring Security
2. If successful, fetch user from database
3. Generate JWT token
4. Return token + user info

**Example:**
```java
LoginRequest request = new LoginRequest("trader1", "password123");
AuthResponse response = authService.login(request);
String token = response.getToken();
```

**Throws:**
- BadCredentialsException (wrong password)
- RuntimeException("User not found")

---

## 2️⃣ TradeService.java

**Purpose:** Block trade management

**Dependencies:**
- BlockTradeRepository
- CounterpartyRepository

**Methods:**

### submitTrade(BlockTradeRequest)
```java
@Transactional
public BlockTrade submitTrade(BlockTradeRequest request)
```

**Flow:**
1. Validate counterparty (if provided)
2. Generate unique trade ID (BT-XXXXXXXX)
3. Create trade with PENDING status
4. Save to database

**Example:**
```java
BlockTradeRequest request = BlockTradeRequest.builder()
    .symbol("AAPL")
    .side(TradeSide.BUY)
    .quantity(new BigDecimal("100000"))
    .price(new BigDecimal("150.50"))
    .counterpartyId(1L)
    .build();

BlockTrade trade = tradeService.submitTrade(request);
// Trade ID: BT-A1B2C3D4
```

---

### executeTrade(tradeId, executedPrice, executedQuantity)
```java
@Transactional
public BlockTrade executeTrade(String tradeId, BigDecimal executedPrice, BigDecimal executedQuantity)
```

**Flow:**
1. Find trade by ID
2. Update status to EXECUTED
3. Set executed price and quantity
4. Set execution timestamp
5. Save changes

**Example:**
```java
BlockTrade trade = tradeService.executeTrade(
    "BT-A1B2C3D4",
    new BigDecimal("150.45"),
    new BigDecimal("100000")
);
```

---

### getTradeById(tradeId)
```java
public BlockTrade getTradeById(String tradeId)
```

**Example:**
```java
BlockTrade trade = tradeService.getTradeById("BT-A1B2C3D4");
```

---

### getAllTrades()
```java
public List<BlockTrade> getAllTrades()
```

**Example:**
```java
List<BlockTrade> allTrades = tradeService.getAllTrades();
```

---

### getTradesByStatus(status)
```java
public List<BlockTrade> getTradesByStatus(TradeStatus status)
```

**Example:**
```java
List<BlockTrade> pending = tradeService.getTradesByStatus(TradeStatus.PENDING);
```

---

### cancelTrade(tradeId)
```java
@Transactional
public BlockTrade cancelTrade(String tradeId)
```

**Example:**
```java
BlockTrade cancelled = tradeService.cancelTrade("BT-A1B2C3D4");
```

---

## 3️⃣ OrderService.java

**Purpose:** Order lifecycle management

**Dependencies:**
- OrderRepository

**Key Methods:**
```java
@Transactional
public Order createOrder(OrderRequest request)

public Order getOrderById(String orderId)

public List<Order> getAllOrders()

@Transactional
public Order cancelOrder(String orderId)
```

**Example:**
```java
OrderRequest request = OrderRequest.builder()
    .symbol("MSFT")
    .orderType(OrderType.LIMIT)
    .side(TradeSide.SELL)
    .quantity(new BigDecimal("50000"))
    .limitPrice(new BigDecimal("320.00"))
    .build();

Order order = orderService.createOrder(request);
// Order ID: ORD-X1Y2Z3A4
```

---

## 4️⃣ QuoteService.java

**Purpose:** Generate and manage pricing quotes

**Dependencies:**
- QuoteRepository

**Key Methods:**
```java
@Transactional
public Quote requestQuote(QuoteRequest request)

public Quote getQuoteById(String quoteId)

public List<Quote> getActiveQuotes()
```

**Example:**
```java
QuoteRequest request = QuoteRequest.builder()
    .symbol("AAPL")
    .side(TradeSide.BUY)
    .quantity(new BigDecimal("100000"))
    .build();

Quote quote = quoteService.requestQuote(request);
// Returns bid/ask/mid prices and spread
```

**Business Logic:**
- Calculates bid and ask prices
- Computes midPrice = (bid + ask) / 2
- Calculates spread = ask - bid
- Sets quote expiration time
- Marks as active

---

## 5️⃣ CounterpartyService.java

**Purpose:** Trading partner management

**Dependencies:**
- CounterpartyRepository

**Key Methods:**
```java
@Transactional
public Counterparty createCounterparty(Counterparty counterparty)

public Counterparty getCounterpartyById(String counterpartyId)

public List<Counterparty> getAllCounterparties()

@Transactional
public Counterparty approveCounterparty(String counterpartyId)
```

**Example:**
```java
Counterparty cp = Counterparty.builder()
    .counterpartyId("CP-GS001")
    .name("Goldman Sachs")
    .contactEmail("trading@gs.com")
    .isActive(true)
    .build();

Counterparty created = counterpartyService.createCounterparty(cp);

// Later, compliance approves
Counterparty approved = counterpartyService.approveCounterparty("CP-GS001");
```

---

## 6️⃣ PositionService.java

**Purpose:** Track and calculate positions

**Dependencies:**
- PositionRepository

**Key Methods:**
```java
public List<Position> getAllPositions()

public List<Position> getPositionsByAccount(String accountId)

public Position getPosition(String symbol, String accountId)
```

**Example:**
```java
// Get specific position
Position position = positionService.getPosition("AAPL", "ACC-001");

// Get all positions for account
List<Position> positions = positionService.getPositionsByAccount("ACC-001");
```

**Business Logic:**
- Calculates unrealized P&L
- Computes market value
- Tracks exposure

---

## 7️⃣ ComplianceService.java

**Purpose:** Pre-trade compliance verification

**Dependencies:**
- ComplianceCheckRepository

**Key Methods:**
```java
@Transactional
public ComplianceCheck performCheck(String tradeId, String checkType)

public List<ComplianceCheck> getChecksByTradeId(String tradeId)

@Transactional
public ComplianceCheck approveCheck(String checkId, String reviewer, String comments)
```

**Example:**
```java
// Perform compliance check
ComplianceCheck check = complianceService.performCheck(
    "BT-A1B2C3D4",
    "RISK_LIMIT"
);

// If failed, compliance officer approves
ComplianceCheck approved = complianceService.approveCheck(
    "CC-123",
    "compliance_officer",
    "Approved after review"
);
```

**Check Types:**
- RISK_LIMIT
- COUNTERPARTY
- REGULATORY
- CREDIT
- POSITION_LIMIT

---

## 8️⃣ SettlementService.java

**Purpose:** Trade settlement processing

**Dependencies:**
- SettlementRepository

**Key Methods:**
```java
@Transactional
public Settlement createSettlement(String tradeId, LocalDate settlementDate, 
                                   BigDecimal amount, String currency)

public Settlement getSettlementById(String settlementId)

public List<Settlement> getSettlementsByTradeId(String tradeId)

@Transactional
public Settlement settlePayment(String settlementId, String confirmationNumber)
```

**Example:**
```java
// Create settlement
Settlement settlement = settlementService.createSettlement(
    "BT-A1B2C3D4",
    LocalDate.now().plusDays(2), // T+2
    new BigDecimal("15050000"),
    "USD"
);

// Mark as settled
Settlement settled = settlementService.settlePayment(
    "ST-999",
    "CONF-12345"
);
```

---

## 9️⃣ NotificationService.java

**Purpose:** Multi-channel notification system

**Dependencies:**
- NotificationRepository

**Key Methods:**
```java
@Transactional
public Notification createNotification(String recipient, String subject, 
                                       String message, String notificationType, 
                                       String relatedTradeId)

public List<Notification> getNotificationsByRecipient(String recipient)

public List<Notification> getUnreadNotifications()

@Transactional
public Notification markAsRead(Long notificationId)
```

**Example:**
```java
// Create notification
Notification notif = notificationService.createNotification(
    "trader1@example.com",
    "Trade Executed",
    "Your trade BT-A1B2C3D4 has been executed",
    "EMAIL",
    "BT-A1B2C3D4"
);

// Mark as read
notificationService.markAsRead(notif.getId());
```

**Notification Types:**
- EMAIL
- SMS
- IN_APP

---

## 🔟 ReportingService.java

**Purpose:** Generate reports and analytics

**Dependencies:**
- BlockTradeRepository

**Key Methods:**
```java
public Map<String, Object> generateDailyReport(LocalDateTime date)

public Map<String, Object> generateVolumeReport(String symbol)
```

**Example:**
```java
// Daily report
Map<String, Object> dailyReport = reportingService.generateDailyReport(
    LocalDateTime.now()
);

// Volume report
Map<String, Object> volumeReport = reportingService.generateVolumeReport("AAPL");
```

**Report Contents:**
- Total trades
- Total volume
- Total value
- Trade list

---

## 1️⃣1️⃣ CustomUserDetailsService.java

**Purpose:** Load user for Spring Security

**Dependencies:**
- UserRepository

**Key Method:**
```java
@Override
public UserDetails loadUserByUsername(String username)
```

**Example:**
```java
// Called automatically by Spring Security
UserDetails user = userDetailsService.loadUserByUsername("trader1");
```

**Used By:** Spring Security authentication

---

## 🎯 Service Layer Best Practices

### 1. Transaction Management
```java
// ALWAYS use @Transactional for write operations
@Transactional
public BlockTrade submitTrade(BlockTradeRequest request) {
    // Multiple database operations in one transaction
    Counterparty cp = counterpartyRepository.findById(id).get();
    BlockTrade trade = BlockTrade.builder().build();
    return tradeRepository.save(trade);
}

// Read-only operations don't need @Transactional
public BlockTrade getTradeById(String tradeId) {
    return tradeRepository.findByTradeId(tradeId).orElseThrow();
}
```

### 2. Exception Handling
```java
// Throw descriptive exceptions
public BlockTrade getTradeById(String tradeId) {
    return tradeRepository.findByTradeId(tradeId)
        .orElseThrow(() -> new RuntimeException("Trade not found: " + tradeId));
}

// GlobalExceptionHandler will catch and format this
```

### 3. Use Constructor Injection
```java
// GOOD ✅ - With Lombok
@Service
@RequiredArgsConstructor
public class TradeService {
    private final BlockTradeRepository tradeRepository;
    private final CounterpartyRepository counterpartyRepository;
}

// AVOID ❌ - Field injection
@Service
public class TradeService {
    @Autowired
    private BlockTradeRepository tradeRepository;
}
```

### 4. Keep Services Focused
```java
// GOOD ✅ - Each service handles one domain
AuthService - Authentication only
TradeService - Trade operations only
OrderService - Order operations only

// AVOID ❌ - God service doing everything
BusinessService - Everything in one class
```

### 5. Validate Input
```java
@Transactional
public BlockTrade submitTrade(BlockTradeRequest request) {
    // Validation happens in DTO with @Valid
    // Additional business validation here
    
    if (request.getCounterpartyId() != null) {
        Counterparty cp = counterpartyRepository.findById(request.getCounterpartyId())
            .orElseThrow(() -> new RuntimeException("Counterparty not found"));
        
        if (!cp.isApproved()) {
            throw new RuntimeException("Counterparty not approved for trading");
        }
    }
    
    // Continue with trade creation
}
```

---

## 🧪 Testing Services

### Unit Test Example
```java
@ExtendWith(MockitoExtension.class)
class TradeServiceTest {
    
    @Mock
    private BlockTradeRepository tradeRepository;
    
    @Mock
    private CounterpartyRepository counterpartyRepository;
    
    @InjectMocks
    private TradeService tradeService;
    
    @Test
    void testSubmitTrade() {
        // Given
        BlockTradeRequest request = BlockTradeRequest.builder()
            .symbol("AAPL")
            .side(TradeSide.BUY)
            .quantity(new BigDecimal("1000"))
            .price(new BigDecimal("150"))
            .build();
        
        BlockTrade savedTrade = BlockTrade.builder()
            .tradeId("BT-TEST")
            .build();
        
        when(tradeRepository.save(any())).thenReturn(savedTrade);
        
        // When
        BlockTrade result = tradeService.submitTrade(request);
        
        // Then
        assertNotNull(result);
        assertEquals("BT-TEST", result.getTradeId());
        verify(tradeRepository).save(any());
    }
}
```

### Integration Test Example
```java
@SpringBootTest
@Transactional
class TradeServiceIntegrationTest {
    
    @Autowired
    private TradeService tradeService;
    
    @Autowired
    private BlockTradeRepository tradeRepository;
    
    @Test
    void testSubmitAndExecuteTrade() {
        // Submit trade
        BlockTradeRequest request = BlockTradeRequest.builder()
            .symbol("AAPL")
            .side(TradeSide.BUY)
            .quantity(new BigDecimal("1000"))
            .price(new BigDecimal("150"))
            .build();
        
        BlockTrade trade = tradeService.submitTrade(request);
        
        // Execute trade
        BlockTrade executed = tradeService.executeTrade(
            trade.getTradeId(),
            new BigDecimal("150.50"),
            new BigDecimal("1000")
        );
        
        // Verify
        assertEquals(TradeStatus.EXECUTED, executed.getStatus());
        assertNotNull(executed.getExecutionTime());
    }
}
```

---

## 💡 Common Patterns

### Pattern 1: Generate Unique IDs
```java
String tradeId = "BT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
// Result: BT-A1B2C3D4
```

### Pattern 2: Optional Handling
```java
// Find or throw
BlockTrade trade = tradeRepository.findByTradeId(tradeId)
    .orElseThrow(() -> new RuntimeException("Trade not found"));

// Find or return null
Counterparty cp = request.getCounterpartyId() != null
    ? counterpartyRepository.findById(request.getCounterpartyId()).orElse(null)
    : null;
```

### Pattern 3: Builder Pattern
```java
BlockTrade trade = BlockTrade.builder()
    .tradeId(generatedId)
    .symbol(request.getSymbol())
    .side(request.getSide())
    .status(TradeStatus.PENDING)
    .build();
```

### Pattern 4: Status Updates
```java
@Transactional
public BlockTrade executeTrade(String tradeId, ...) {
    BlockTrade trade = getTradeById(tradeId);
    trade.setStatus(TradeStatus.EXECUTED);
    trade.setExecutionTime(LocalDateTime.now());
    return tradeRepository.save(trade);
}
```

---

## 🔄 Service Communication

### Services Can Call Other Services
```java
@Service
@RequiredArgsConstructor
public class TradeService {
    private final ComplianceService complianceService;
    private final NotificationService notificationService;
    
    @Transactional
    public BlockTrade submitTrade(BlockTradeRequest request) {
        BlockTrade trade = createAndSaveTrade(request);
        
        // Perform compliance check
        complianceService.performCheck(trade.getTradeId(), "RISK_LIMIT");
        
        // Send notification
        notificationService.createNotification(
            "trader@example.com",
            "Trade Submitted",
            "Trade " + trade.getTradeId() + " submitted",
            "EMAIL",
            trade.getTradeId()
        );
        
        return trade;
    }
}
```

---

## 📦 Dependencies

```xml
<!-- Spring Boot Starter - includes @Service, @Transactional -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Spring Security - for authentication -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- Lombok - for @RequiredArgsConstructor -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
</dependency>
```

---

## ✅ Service Layer Checklist

- [ ] All write operations use @Transactional
- [ ] Constructor injection with @RequiredArgsConstructor
- [ ] Descriptive exception messages
- [ ] Input validation where needed
- [ ] Unique ID generation for entities
- [ ] Proper Optional handling
- [ ] Each service has single responsibility
- [ ] Services don't depend on controllers
- [ ] Unit tests for business logic
- [ ] Integration tests for workflows

---

**Last Updated:** December 2024
**Total Services:** 11
**Package:** com.enterprise.broker.service
**Pattern:** Spring Service Layer with @Transactional
