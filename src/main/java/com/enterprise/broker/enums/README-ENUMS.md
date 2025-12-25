# Enumerations - Block Trade System

## 📁 All 4 Enum Files

These files go in: `src/main/java/com/enterprise/blocktrade/enums/`

---

## 📋 Enum Overview

| Enum | Values | Purpose | Used By |
|------|--------|---------|---------|
| **UserRole** | 5 values | User access control | User entity, Security |
| **TradeStatus** | 9 values | Trade lifecycle states | BlockTrade, Order entities |
| **TradeSide** | 2 values | Buy or Sell direction | BlockTrade, Order, Quote |
| **OrderType** | 6 values | Order execution types | Order entity |

---

## 1️⃣ UserRole.java

**Purpose:** Define user roles for role-based access control (RBAC)

**Values:**
```java
TRADER              // Can submit and execute trades
COMPLIANCE_OFFICER  // Can approve compliance checks and counterparties
RISK_MANAGER        // Can view reports and positions
OPERATIONS          // Can manage settlements and counterparties
ADMIN               // Full system access
```

**Usage in Code:**
```java
// Entity
@Enumerated(EnumType.STRING)
private UserRole role;

// Controller
@PreAuthorize("hasRole('TRADER')")
public void submitTrade() { ... }

// Creating user
User user = User.builder()
    .role(UserRole.TRADER)
    .build();
```

**Spring Security Mapping:**
- Stored as STRING in database
- Converted to `ROLE_TRADER`, `ROLE_ADMIN`, etc.
- Used with `@PreAuthorize` annotations

**Permissions Matrix:**

| Feature | TRADER | COMPLIANCE | RISK_MGR | OPERATIONS | ADMIN |
|---------|--------|------------|----------|------------|-------|
| Submit Trade | ✅ | ❌ | ❌ | ❌ | ✅ |
| Execute Trade | ✅ | ❌ | ❌ | ❌ | ✅ |
| Approve Compliance | ❌ | ✅ | ❌ | ❌ | ✅ |
| Approve Counterparty | ❌ | ✅ | ❌ | ❌ | ✅ |
| Create Settlement | ❌ | ❌ | ❌ | ✅ | ✅ |
| View Reports | ❌ | ❌ | ✅ | ❌ | ✅ |
| View Positions | ✅ | ✅ | ✅ | ✅ | ✅ |
| Actuator Endpoints | ❌ | ❌ | ❌ | ❌ | ✅ |

---

## 2️⃣ TradeStatus.java

**Purpose:** Track the lifecycle state of trades and orders

**Values:**
```java
PENDING      // Initial state, awaiting action
SUBMITTED    // Submitted to market
APPROVED     // Compliance approved
REJECTED     // Compliance rejected
EXECUTING    // Currently being executed
EXECUTED     // Successfully executed
SETTLED      // Settlement completed
FAILED       // Execution failed
CANCELLED    // Cancelled by user
```

**Trade Lifecycle Flow:**
```
Initial State
     ↓
  PENDING ──→ SUBMITTED ──→ APPROVED ──→ EXECUTING ──→ EXECUTED ──→ SETTLED
     ↓            ↓            ↓              ↓
CANCELLED   CANCELLED    REJECTED       FAILED
```

**Usage:**
```java
// Set initial status
BlockTrade trade = BlockTrade.builder()
    .status(TradeStatus.PENDING)
    .build();

// Update status
trade.setStatus(TradeStatus.EXECUTED);

// Query by status
List<BlockTrade> pending = repository.findByStatus(TradeStatus.PENDING);
```

**Status Meanings:**

**PENDING** - Trade created, awaiting submission
- User can still edit
- Can be cancelled

**SUBMITTED** - Sent to market/execution venue
- Awaiting compliance approval
- Can be cancelled

**APPROVED** - Compliance checks passed
- Ready for execution
- Can be cancelled

**REJECTED** - Failed compliance checks
- Requires review
- Terminal state (unless re-submitted)

**EXECUTING** - Currently being filled
- Partial fills possible
- Cannot be cancelled

**EXECUTED** - Completely filled
- Execution price/quantity set
- Awaiting settlement

**SETTLED** - Payment completed
- Final state
- Cannot be modified

**FAILED** - Execution failed
- Terminal state
- Requires manual review

**CANCELLED** - User cancelled
- Terminal state
- Can be before or during execution

---

## 3️⃣ TradeSide.java

**Purpose:** Specify buy or sell direction

**Values:**
```java
BUY   // Buy/Long position
SELL  // Sell/Short position
```

**Usage:**
```java
// In trade
BlockTrade trade = BlockTrade.builder()
    .side(TradeSide.BUY)
    .build();

// In DTO
BlockTradeRequest request = new BlockTradeRequest();
request.setSide(TradeSide.SELL);

// JSON format
{
  "side": "BUY"  // Must be uppercase
}
```

**Business Logic:**

**BUY Side:**
- Increases position (goes long)
- Cash flows: OUT (paying)
- Quote type: ASK price

**SELL Side:**
- Decreases position (goes short)
- Cash flows: IN (receiving)
- Quote type: BID price

**Position Impact:**
```java
// BUY: Add to position
position.setQuantity(position.getQuantity().add(tradeQuantity));

// SELL: Subtract from position
position.setQuantity(position.getQuantity().subtract(tradeQuantity));
```

---

## 4️⃣ OrderType.java

**Purpose:** Define order execution strategies

**Values:**
```java
MARKET     // Execute at current market price
LIMIT      // Execute at specified price or better
STOP_LOSS  // Trigger when price hits stop level
ICEBERG    // Large order split into smaller pieces
VWAP       // Volume Weighted Average Price
TWAP       // Time Weighted Average Price
```

**Order Type Details:**

### MARKET
- **Execution:** Immediate at best available price
- **Priority:** Speed over price
- **Risk:** Price slippage on large orders
- **Use Case:** Need immediate execution

```java
Order order = Order.builder()
    .orderType(OrderType.MARKET)
    .quantity(new BigDecimal("10000"))
    // No limit price needed
    .build();
```

### LIMIT
- **Execution:** Only at specified price or better
- **Priority:** Price over speed
- **Risk:** May not fill if price not reached
- **Use Case:** Price-sensitive trades

```java
Order order = Order.builder()
    .orderType(OrderType.LIMIT)
    .quantity(new BigDecimal("10000"))
    .limitPrice(new BigDecimal("150.50"))  // Required
    .build();
```

### STOP_LOSS
- **Execution:** Becomes market order when stop price hit
- **Priority:** Risk management
- **Risk:** Slippage after trigger
- **Use Case:** Limit losses on positions

```java
Order order = Order.builder()
    .orderType(OrderType.STOP_LOSS)
    .quantity(new BigDecimal("10000"))
    .limitPrice(new BigDecimal("145.00"))  // Stop price
    .build();
```

### ICEBERG
- **Execution:** Large order shown in small pieces
- **Priority:** Hide order size
- **Risk:** May take time to fill
- **Use Case:** Large institutional orders

```java
Order order = Order.builder()
    .orderType(OrderType.ICEBERG)
    .quantity(new BigDecimal("100000"))  // Total
    // Display only 10,000 at a time
    .build();
```

### VWAP
- **Execution:** Match volume-weighted average price
- **Priority:** Fair pricing based on volume
- **Risk:** May differ from closing price
- **Use Case:** Large orders, benchmarking

```java
Order order = Order.builder()
    .orderType(OrderType.VWAP)
    .quantity(new BigDecimal("50000"))
    .expiryTime(LocalDateTime.now().plusHours(4))
    .build();
```

### TWAP
- **Execution:** Evenly distribute over time period
- **Priority:** Minimize market impact
- **Risk:** Market may move during execution
- **Use Case:** Large orders, steady execution

```java
Order order = Order.builder()
    .orderType(OrderType.TWAP)
    .quantity(new BigDecimal("50000"))
    .expiryTime(LocalDateTime.now().plusHours(8))
    .build();
```

---

## 🎯 Best Practices

### 1. Always Use EnumType.STRING
```java
// CORRECT ✅
@Enumerated(EnumType.STRING)
private UserRole role;

// WRONG ❌ - Uses ordinal (0, 1, 2...) which breaks if enum order changes
@Enumerated(EnumType.ORDINAL)
private UserRole role;
```

### 2. JSON Validation
```java
// Valid JSON
{
  "role": "TRADER",      // ✅ Correct
  "side": "BUY"          // ✅ Correct
}

// Invalid JSON
{
  "role": "trader",      // ❌ Must be uppercase
  "role": "INVALID",     // ❌ Not a valid enum value
  "side": "Buy"          // ❌ Must be uppercase
}
```

### 3. Null Checks
```java
// Always validate enum fields in DTOs
@NotNull(message = "Side is required")
private TradeSide side;
```

### 4. Switch Statements
```java
// Use switch with enums
switch (status) {
    case PENDING -> processPending();
    case EXECUTED -> processExecuted();
    case CANCELLED -> processCancelled();
    default -> throw new IllegalStateException("Unknown status: " + status);
}
```

### 5. Database Column Size
```sql
-- String enums need adequate column size
CREATE TABLE users (
    role VARCHAR(50) NOT NULL  -- Allow for longest enum name
);
```

---

## 🔧 Common Usage Patterns

### Enum Validation in Controller
```java
@PostMapping("/trades")
public ResponseEntity<?> createTrade(@Valid @RequestBody BlockTradeRequest request) {
    // @Valid automatically validates enum is valid value
    // If invalid, returns 400 Bad Request
}
```

### Querying by Enum
```java
// Repository method
List<BlockTrade> findByStatus(TradeStatus status);

// Service usage
List<BlockTrade> pending = repository.findByStatus(TradeStatus.PENDING);
```

### Enum Conversion
```java
// String to Enum
TradeStatus status = TradeStatus.valueOf("PENDING");

// Enum to String
String statusStr = TradeStatus.PENDING.name();

// Check if valid
try {
    TradeStatus.valueOf(input);
} catch (IllegalArgumentException e) {
    // Invalid enum value
}
```

---

## 🐛 Common Issues

**Issue:** Enum stored as integer in database
- **Cause:** Using `EnumType.ORDINAL`
- **Solution:** Always use `EnumType.STRING`

**Issue:** "No enum constant" exception
- **Cause:** JSON has wrong case or invalid value
- **Solution:** Ensure exact uppercase match

**Issue:** Enum order changed, database values wrong
- **Cause:** Using `ORDINAL` and reordered enum
- **Solution:** Use `STRING` type always

**Issue:** Cannot add new enum value without migration
- **Cause:** Column size too small
- **Solution:** Use adequate VARCHAR size (50+)

---

## ✅ Testing Enums

### Unit Test Example
```java
@Test
void testTradeStatusFlow() {
    BlockTrade trade = new BlockTrade();
    
    // Initial state
    trade.setStatus(TradeStatus.PENDING);
    assertEquals(TradeStatus.PENDING, trade.getStatus());
    
    // Status progression
    trade.setStatus(TradeStatus.SUBMITTED);
    trade.setStatus(TradeStatus.EXECUTED);
    
    // Should be EXECUTED
    assertEquals(TradeStatus.EXECUTED, trade.getStatus());
}

@Test
void testInvalidEnumValue() {
    assertThrows(IllegalArgumentException.class, () -> {
        TradeStatus.valueOf("INVALID");
    });
}
```

### Integration Test
```java
@Test
void testEnumValidation() throws Exception {
    mockMvc.perform(post("/api/trades")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"side\":\"INVALID\"}"))
        .andExpect(status().isBadRequest());
}
```

---

## 📦 Dependencies

Enums use standard Java - no additional dependencies required!

---

**Last Updated:** December 2024
**Total Enums:** 4
**Total Enum Values:** 22 (5 + 9 + 2 + 6)
**Package:** com.enterprise.broker.enums
