# JPA Entities - Block Trade System

## 📁 All 11 Entity Files

These files go in: `src/main/java/com/enterprise/blocktrade/entity/`

---

## 📋 Entity Overview

| Entity | Table Name | Purpose | Key Features |
|--------|-----------|---------|--------------|
| **BaseEntity** | N/A | Abstract base class | ID, timestamps, audit fields, version |
| **User** | users | System users | Spring Security UserDetails, roles |
| **BlockTrade** | block_trades | Block trades | Main trading entity |
| **Order** | orders | Order management | Multiple order types |
| **Quote** | quotes | Pricing quotes | Bid/ask spreads |
| **Counterparty** | counterparties | Trading partners | Approval workflow |
| **Position** | positions | Position tracking | P&L calculation |
| **ComplianceCheck** | compliance_checks | Pre-trade checks | Risk validation |
| **Settlement** | settlements | Trade settlement | Payment processing |
| **Notification** | notifications | Alert system | Multi-channel |
| **TradeNotification** | trade_notifications | Trade alerts | Legacy entity |

**Total: 11 entities (1 base + 10 domain)**

---

## 🏗️ Base Entity

### BaseEntity.java (Abstract)

**Purpose:** Base class for all entities with common fields

**Features:**
- Auto-incrementing ID
- Audit timestamps (created/modified)
- Audit users (who created/modified)
- Optimistic locking with @Version

**Fields:**
```java
@Id @GeneratedValue
Long id                    // Primary key

@CreatedDate
LocalDateTime createdAt    // Auto-set on creation

@LastModifiedDate
LocalDateTime updatedAt    // Auto-updated on modification

@CreatedBy
String createdBy          // Username who created

@LastModifiedBy
String lastModifiedBy     // Username who last modified

@Version
Long version              // Optimistic locking
```

**Annotations:**
- `@MappedSuperclass` - Not a table itself, fields inherited by subclasses
- `@EntityListeners(AuditingEntityListener.class)` - Enables JPA auditing
- `@Data` - Lombok: getters/setters/toString

**All other entities extend this class!**

---

## 👤 User Entity

### User.java

**Table:** `users`

**Purpose:** System users with Spring Security integration

**Special:** Implements `UserDetails` for Spring Security

**Fields:**
```java
String username            // Unique, required
String password            // BCrypt hashed
String email               // Required
String firstName           // Optional
String lastName            // Optional
UserRole role              // TRADER, COMPLIANCE_OFFICER, etc.
boolean enabled            // Account active status
boolean accountNonExpired  // Spring Security field
boolean accountNonLocked   // Spring Security field
boolean credentialsNonExpired // Spring Security field
```

**Constraints:**
- ✅ Username must be unique
- ✅ Email required
- ✅ Password stored as BCrypt hash
- ✅ Role stored as STRING enum

**Relationships:**
- None (independent entity)

**Spring Security Integration:**
```java
@Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
}
```

**Database:**
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    role VARCHAR(50) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    account_non_expired BOOLEAN DEFAULT TRUE,
    account_non_locked BOOLEAN DEFAULT TRUE,
    credentials_non_expired BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    last_modified_by VARCHAR(255),
    version BIGINT
);
```

---

## 💰 BlockTrade Entity

### BlockTrade.java

**Table:** `block_trades`

**Purpose:** Core entity for large block trades

**Fields:**
```java
String tradeId             // Unique trade identifier (BT-XXXXXXXX)
String symbol              // Stock symbol (e.g., AAPL)
TradeSide side             // BUY or SELL
BigDecimal quantity        // Number of shares (precision 19, scale 4)
BigDecimal price           // Price per share
BigDecimal executedPrice   // Actual execution price
BigDecimal executedQuantity // Actual executed quantity
TradeStatus status         // PENDING, EXECUTED, SETTLED, etc.
Counterparty counterparty  // @ManyToOne relationship
LocalDateTime executionTime // When trade was executed
LocalDateTime settlementDate // Settlement date
String executionVenue      // Exchange/venue
String notes               // Additional notes
```

**Relationships:**
- `@ManyToOne` to Counterparty (LAZY fetch)

**Constraints:**
- ✅ tradeId unique
- ✅ symbol, side, quantity, price, status required
- ✅ BigDecimal with precision 19, scale 4

**Trade Lifecycle:**
```
PENDING → SUBMITTED → EXECUTING → EXECUTED → SETTLED
         ↓
      CANCELLED
```

**Example:**
```java
BlockTrade trade = BlockTrade.builder()
    .tradeId("BT-ABC12345")
    .symbol("AAPL")
    .side(TradeSide.BUY)
    .quantity(new BigDecimal("100000"))
    .price(new BigDecimal("150.50"))
    .status(TradeStatus.PENDING)
    .build();
```

---

## 📋 Order Entity

### Order.java

**Table:** `orders`

**Purpose:** Order management with multiple order types

**Fields:**
```java
String orderId             // Unique (ORD-XXXXXXXX)
String symbol              // Stock symbol
OrderType orderType        // MARKET, LIMIT, STOP_LOSS, etc.
TradeSide side             // BUY or SELL
BigDecimal quantity        // Order quantity
BigDecimal limitPrice      // For limit orders
BigDecimal filledQuantity  // Partially filled amount
BigDecimal averagePrice    // Average fill price
TradeStatus status         // Order status
LocalDateTime expiryTime   // When order expires
String clientOrderId       // Client's reference ID
```

**Order Types:**
- MARKET - Execute at current market price
- LIMIT - Execute at specified price or better
- STOP_LOSS - Trigger when price hits stop
- ICEBERG - Large order split into smaller pieces
- VWAP - Volume Weighted Average Price
- TWAP - Time Weighted Average Price

**Constraints:**
- ✅ orderId unique
- ✅ symbol, orderType, side, quantity, status required

---

## 💵 Quote Entity

### Quote.java

**Table:** `quotes`

**Purpose:** Pricing quotes for block trades

**Fields:**
```java
String quoteId             // Unique (QT-XXXXXXXX)
String symbol              // Stock symbol
TradeSide side             // BUY or SELL
BigDecimal quantity        // Quote quantity
BigDecimal bidPrice        // Bid price
BigDecimal askPrice        // Ask price
BigDecimal midPrice        // (bid + ask) / 2
BigDecimal spread          // ask - bid
LocalDateTime validUntil   // Quote expiration
boolean isActive           // Quote still valid
```

**Auto-calculated Fields:**
- midPrice = (bidPrice + askPrice) / 2
- spread = askPrice - bidPrice

**Constraints:**
- ✅ quoteId unique
- ✅ symbol, side, quantity, bidPrice, askPrice required

---

## 🤝 Counterparty Entity

### Counterparty.java

**Table:** `counterparties`

**Purpose:** Trading partners/counterparties

**Fields:**
```java
String counterpartyId      // Unique (CP-XXXXXXXX)
String name                // Counterparty name
String legalEntityIdentifier // LEI code
String address             // Physical address
String country             // Country code
String contactEmail        // Contact email (required)
String contactPhone        // Contact phone
boolean isActive           // Currently active
boolean isApproved         // Approved for trading
String riskRating          // Risk rating (A, B, C)
String notes               // Additional notes
```

**Workflow:**
1. Create counterparty (isApproved = false)
2. Compliance reviews
3. Approve counterparty (isApproved = true)
4. Can now trade with counterparty

**Constraints:**
- ✅ counterpartyId unique
- ✅ name and contactEmail required

---

## 📊 Position Entity

### Position.java

**Table:** `positions`

**Purpose:** Track trading positions and exposure

**Fields:**
```java
String symbol              // Stock symbol
String accountId           // Account identifier
BigDecimal quantity        // Position size (positive = long, negative = short)
BigDecimal averagePrice    // Average entry price
BigDecimal marketValue     // Current market value
BigDecimal unrealizedPnL   // Unrealized profit/loss
BigDecimal realizedPnL     // Realized profit/loss
BigDecimal exposure        // Total exposure amount
```

**Calculations:**
- marketValue = quantity × currentPrice
- unrealizedPnL = (currentPrice - averagePrice) × quantity
- exposure = |quantity × currentPrice|

**Constraints:**
- ✅ symbol and accountId required
- ✅ Composite unique key on (symbol, accountId)

---

## ✅ ComplianceCheck Entity

### ComplianceCheck.java

**Table:** `compliance_checks`

**Purpose:** Pre-trade compliance verification

**Fields:**
```java
String checkId             // Unique (CC-XXXXXXXX)
String tradeId             // Related trade ID
String checkType           // Type of check
String status              // PASSED, FAILED, PENDING, APPROVED
String reviewer            // Compliance officer
String comments            // Review comments
String failureReason       // Why check failed
```

**Check Types:**
- RISK_LIMIT - Position/exposure limits
- COUNTERPARTY - Counterparty approval
- REGULATORY - Regulatory restrictions
- CREDIT - Credit limit checks
- POSITION_LIMIT - Position size limits

**Workflow:**
1. Trade submitted
2. Automatic compliance checks run
3. Check passes/fails
4. If failed, requires manual approval
5. Compliance officer reviews
6. Approves or rejects

**Constraints:**
- ✅ checkId unique
- ✅ tradeId, checkType, status required

---

## 💳 Settlement Entity

### Settlement.java

**Table:** `settlements`

**Purpose:** Trade settlement and payment processing

**Fields:**
```java
String settlementId        // Unique (ST-XXXXXXXX)
String tradeId             // Related trade ID
LocalDate settlementDate   // Settlement date (T+2, T+3, etc.)
BigDecimal amount          // Settlement amount
String currency            // Currency code (USD, EUR, etc.)
String status              // PENDING, SETTLED, FAILED
String settlementAccount   // Account for settlement
String confirmationNumber  // Payment confirmation
String notes               // Additional notes
```

**Settlement Cycle:**
- T+2: Most equities (settle 2 days after trade)
- T+1: Some securities
- T+0: Same-day settlement

**Workflow:**
1. Trade executed
2. Settlement created (status = PENDING)
3. Payment processed
4. Confirmation received
5. Mark as SETTLED

**Constraints:**
- ✅ settlementId unique
- ✅ tradeId, settlementDate, amount, currency, status required

---

## 🔔 Notification Entity

### Notification.java

**Table:** `notifications`

**Purpose:** Multi-channel notification system

**Fields:**
```java
String recipient           // Email/phone/username
String subject             // Notification subject
String message             // Notification body (TEXT field)
String notificationType    // EMAIL, SMS, IN_APP
String relatedTradeId      // Optional trade reference
boolean isRead             // User has read notification
boolean isSent             // Notification sent successfully
```

**Notification Types:**
- EMAIL - Email notification
- SMS - Text message
- IN_APP - In-app notification

**Use Cases:**
- Trade execution alerts
- Compliance check results
- Settlement confirmations
- System alerts

**Constraints:**
- ✅ recipient, subject, notificationType required
- ✅ message stored as TEXT (large content)

---

## 🗄️ Database Schema Summary

### Table Relationships

```
BlockTrade ──> Counterparty (ManyToOne)
```

**No other foreign key relationships** - intentionally kept simple for performance

### Indexes Recommended

```sql
-- For queries
CREATE INDEX idx_trades_symbol ON block_trades(symbol);
CREATE INDEX idx_trades_status ON block_trades(status);
CREATE INDEX idx_orders_symbol ON orders(symbol);
CREATE INDEX idx_positions_account ON positions(account_id);
CREATE INDEX idx_compliance_trade ON compliance_checks(trade_id);
CREATE INDEX idx_settlement_trade ON settlements(trade_id);
CREATE INDEX idx_notification_recipient ON notifications(recipient);

-- For unique constraints
CREATE UNIQUE INDEX idx_trades_trade_id ON block_trades(trade_id);
CREATE UNIQUE INDEX idx_orders_order_id ON orders(order_id);
CREATE UNIQUE INDEX idx_positions_symbol_account ON positions(symbol, account_id);
```

---

## 🔧 Common JPA Annotations

### Class Level
- `@Entity` - Marks class as JPA entity
- `@Table(name = "...")` - Specifies table name
- `@Data` - Lombok: generates getters/setters
- `@Builder` - Lombok: builder pattern
- `@EqualsAndHashCode(callSuper = true)` - Includes superclass fields

### Field Level
- `@Id` - Primary key
- `@GeneratedValue(strategy = IDENTITY)` - Auto-increment
- `@Column(...)` - Column configuration
- `@Enumerated(EnumType.STRING)` - Store enum as string
- `@ManyToOne` - Many-to-one relationship
- `@Version` - Optimistic locking

### Audit Annotations
- `@CreatedDate` - Auto-set creation time
- `@LastModifiedDate` - Auto-update modification time
- `@CreatedBy` - Auto-set creator username
- `@LastModifiedBy` - Auto-set modifier username

---

## 💡 Design Patterns

### 1. Inheritance
All entities extend `BaseEntity` for common fields

### 2. Optimistic Locking
`@Version` field prevents concurrent update conflicts

### 3. Audit Trail
Automatic tracking of who/when created/modified

### 4. Soft Delete
Use boolean flags (isActive) instead of hard deletes

### 5. Lazy Loading
Relationships use `FetchType.LAZY` for performance

---

## 🧪 Entity Usage Examples

### Save Entity
```java
BlockTrade trade = BlockTrade.builder()
    .tradeId("BT-" + UUID.randomUUID())
    .symbol("AAPL")
    .side(TradeSide.BUY)
    .quantity(new BigDecimal("100000"))
    .price(new BigDecimal("150.50"))
    .status(TradeStatus.PENDING)
    .build();

tradeRepository.save(trade);
```

### Query Entity
```java
// Find by unique ID
Optional<BlockTrade> trade = tradeRepository.findByTradeId("BT-ABC123");

// Find by status
List<BlockTrade> pending = tradeRepository.findByStatus(TradeStatus.PENDING);

// Find with relationship
BlockTrade trade = tradeRepository.findByTradeId("BT-ABC123").get();
Counterparty cp = trade.getCounterparty(); // Lazy load
```

### Update Entity
```java
BlockTrade trade = tradeRepository.findByTradeId("BT-ABC123").get();
trade.setStatus(TradeStatus.EXECUTED);
trade.setExecutedPrice(new BigDecimal("150.45"));
trade.setExecutionTime(LocalDateTime.now());
tradeRepository.save(trade); // Triggers version increment
```

---

## 🔒 Optimistic Locking Example

```java
// Thread 1
BlockTrade trade1 = tradeRepository.findById(1L).get(); // version = 0
trade1.setNotes("Updated by Thread 1");

// Thread 2
BlockTrade trade2 = tradeRepository.findById(1L).get(); // version = 0
trade2.setNotes("Updated by Thread 2");

// Thread 1 saves first
tradeRepository.save(trade1); // Success, version = 1

// Thread 2 saves second
tradeRepository.save(trade2); // OptimisticLockException!
```

---

## ✅ Best Practices

1. **Always extend BaseEntity** for audit trail
2. **Use BigDecimal** for monetary values (never float/double)
3. **Use enums** for status fields (type safety)
4. **Add @Version** for optimistic locking
5. **Use LAZY fetch** for relationships
6. **Index frequently queried columns**
7. **Use business IDs** (tradeId, orderId) not just database IDs
8. **Set precision/scale** for BigDecimal columns
9. **Use TEXT** for large text fields
10. **Document enum values** in comments

---

## 🐛 Common Issues

**Issue:** LazyInitializationException
- **Cause:** Accessing lazy relationship outside transaction
- **Solution:** Use `@Transactional` or fetch eagerly when needed

**Issue:** BigDecimal precision loss
- **Cause:** Not specifying precision/scale
- **Solution:** Use `@Column(precision = 19, scale = 4)`

**Issue:** Enum stored as integers
- **Cause:** Using `EnumType.ORDINAL`
- **Solution:** Always use `EnumType.STRING`

**Issue:** Audit fields not populated
- **Cause:** JPA auditing not enabled
- **Solution:** Add `@EnableJpaAuditing` to config class

---

## 📦 Required Dependencies

```xml
<!-- Spring Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
</dependency>

<!-- Database (H2 for dev, PostgreSQL for prod) -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
</dependency>
```

---

**Last Updated:** December 2024
**Total Entities:** 11 (1 base + 10 domain)
**JPA Version:** Jakarta Persistence 3.0
**Lombok Required:** Yes
