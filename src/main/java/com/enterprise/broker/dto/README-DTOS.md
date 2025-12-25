# Data Transfer Objects (DTOs) - Block Trade System

## 📁 All 7 DTO Files

DTOs are split into two packages:
- **Request DTOs**: `src/main/java/com/enterprise/blocktrade/dto/request/`
- **Response DTOs**: `src/main/java/com/enterprise/blocktrade/dto/response/`

---

## 📋 DTO Overview

| DTO | Type | Purpose | Validation |
|-----|------|---------|------------|
| **LoginRequest** | Request | User login credentials | Required fields |
| **RegisterRequest** | Request | New user registration | Email + required fields |
| **BlockTradeRequest** | Request | Submit block trade | Positive amounts |
| **OrderRequest** | Request | Create order | Required fields |
| **QuoteRequest** | Request | Request pricing quote | Positive quantity |
| **AuthResponse** | Response | JWT token + user info | N/A |
| **ApiResponse<T>** | Response | Generic wrapper for all responses | N/A |

---

## 📥 REQUEST DTOs

### 1️⃣ LoginRequest.java

**Package:** `com.enterprise.broker.dto.request`

**Purpose:** User authentication

**Fields:**
```java
@NotBlank String username  // Required
@NotBlank String password  // Required
```

**Example:**
```json
{
  "username": "trader1",
  "password": "password123"
}
```

**Used By:** 
- `POST /api/auth/login`

**Validation:**
- ✅ Both fields required
- ✅ Cannot be blank

---

### 2️⃣ RegisterRequest.java

**Package:** `com.enterprise.broker.dto.request`

**Purpose:** New user registration

**Fields:**
```java
@NotBlank String username    // Required
@NotBlank String password    // Required
@NotBlank @Email String email // Required, must be valid email
String firstName             // Optional
String lastName              // Optional
@NotNull UserRole role       // Required (TRADER, COMPLIANCE_OFFICER, etc.)
```

**Example:**
```json
{
  "username": "trader1",
  "password": "password123",
  "email": "trader1@enterprise.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "TRADER"
}
```

**Used By:**
- `POST /api/auth/register`

**Validation:**
- ✅ Username, password, email required
- ✅ Email must be valid format
- ✅ Role must be valid enum value
- ✅ firstName/lastName optional

**Valid Roles:**
- TRADER
- COMPLIANCE_OFFICER
- RISK_MANAGER
- OPERATIONS
- ADMIN

---

### 3️⃣ BlockTradeRequest.java

**Package:** `com.enterprise.broker.dto.request`

**Purpose:** Submit new block trade

**Fields:**
```java
@NotBlank String symbol            // Required (e.g., "AAPL")
@NotNull TradeSide side            // Required (BUY/SELL)
@NotNull @Positive BigDecimal quantity  // Required, must be > 0
@NotNull @Positive BigDecimal price     // Required, must be > 0
Long counterpartyId                // Optional
String executionVenue              // Optional
String notes                       // Optional
```

**Example:**
```json
{
  "symbol": "AAPL",
  "side": "BUY",
  "quantity": 100000,
  "price": 150.50,
  "counterpartyId": 1,
  "executionVenue": "NYSE",
  "notes": "Large institutional purchase"
}
```

**Used By:**
- `POST /api/trades`

**Validation:**
- ✅ Symbol required and not blank
- ✅ Side must be BUY or SELL
- ✅ Quantity must be positive number
- ✅ Price must be positive number
- ✅ Optional fields can be null

---

### 4️⃣ OrderRequest.java

**Package:** `com.enterprise.broker.dto.request`

**Purpose:** Create new order

**Fields:**
```java
@NotBlank String symbol            // Required
@NotNull OrderType orderType       // Required
@NotNull TradeSide side            // Required (BUY/SELL)
@NotNull @Positive BigDecimal quantity  // Required
BigDecimal limitPrice              // Optional (required for LIMIT orders)
LocalDateTime expiryTime           // Optional
String clientOrderId               // Optional
```

**Example - Limit Order:**
```json
{
  "symbol": "MSFT",
  "orderType": "LIMIT",
  "side": "SELL",
  "quantity": 50000,
  "limitPrice": 320.00,
  "expiryTime": "2025-01-15T16:00:00",
  "clientOrderId": "CLIENT-ORDER-001"
}
```

**Example - Market Order:**
```json
{
  "symbol": "GOOGL",
  "orderType": "MARKET",
  "side": "BUY",
  "quantity": 25000
}
```

**Used By:**
- `POST /api/orders`

**Validation:**
- ✅ Symbol required
- ✅ OrderType must be valid enum
- ✅ Quantity must be positive
- ✅ limitPrice required for LIMIT orders

**Valid Order Types:**
- MARKET
- LIMIT
- STOP_LOSS
- ICEBERG
- VWAP
- TWAP

---

### 5️⃣ QuoteRequest.java

**Package:** `com.enterprise.broker.dto.request`

**Purpose:** Request pricing quote for large order

**Fields:**
```java
@NotBlank String symbol            // Required
@NotNull TradeSide side            // Required (BUY/SELL)
@NotNull @Positive BigDecimal quantity  // Required
```

**Example:**
```json
{
  "symbol": "AAPL",
  "side": "BUY",
  "quantity": 100000
}
```

**Used By:**
- `POST /api/quotes`

**Validation:**
- ✅ All fields required
- ✅ Quantity must be positive
- ✅ Side must be BUY or SELL

---

## 📤 RESPONSE DTOs

### 6️⃣ AuthResponse.java

**Package:** `com.enterprise.broker.dto.response`

**Purpose:** Return JWT token and user info after login/register

**Fields:**
```java
String token      // JWT token
String type       // Always "Bearer"
String username   // User's username
String email      // User's email
String role       // User's role
```

**Example:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "trader1",
  "email": "trader1@enterprise.com",
  "role": "TRADER"
}
```

**Returned By:**
- `POST /api/auth/login`
- `POST /api/auth/register`

**Usage:**
- Save the token
- Include in all subsequent requests: `Authorization: Bearer <token>`

---

### 7️⃣ ApiResponse<T>.java

**Package:** `com.enterprise.broker.dto.response`

**Purpose:** Generic wrapper for all API responses

**Fields:**
```java
boolean success       // true/false
String message        // Success/error message
T data                // Generic data payload
LocalDateTime timestamp  // Response timestamp
```

**Success Response Example:**
```json
{
  "success": true,
  "message": "Trade submitted successfully",
  "data": {
    "tradeId": "BT-ABC123",
    "symbol": "AAPL",
    "quantity": 100000,
    ...
  },
  "timestamp": "2025-01-10T10:30:00"
}
```

**Error Response Example:**
```json
{
  "success": false,
  "message": "Trade not found",
  "timestamp": "2025-01-10T10:30:00"
}
```

**Validation Error Example:**
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "symbol": "Symbol is required",
    "quantity": "Quantity must be positive"
  },
  "timestamp": "2025-01-10T10:30:00"
}
```

**Static Helper Methods:**
```java
// Success with data only
ApiResponse.success(data)

// Success with message and data
ApiResponse.success("Trade created", trade)

// Error with message
ApiResponse.error("Trade not found")
```

**Used By:** ALL controllers to wrap responses

---

## 🎯 Validation Rules Summary

### String Validations
- `@NotBlank` - Cannot be null, empty, or whitespace
- `@Email` - Must be valid email format

### Number Validations
- `@NotNull` - Cannot be null
- `@Positive` - Must be > 0

### Enum Validations
- Must be valid enum value
- Case-sensitive

### Example Validation Errors
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "username": "Username is required",
    "email": "Email must be valid",
    "quantity": "Quantity must be positive",
    "side": "Side is required"
  }
}
```

---

## 🔧 Using DTOs in Code

### Request DTO Example (Controller)
```java
@PostMapping
public ResponseEntity<ApiResponse<BlockTrade>> submitTrade(
    @Valid @RequestBody BlockTradeRequest request) {
    // @Valid triggers validation
    // If validation fails, returns 400 with error details
    
    BlockTrade trade = tradeService.submitTrade(request);
    return ResponseEntity.ok(ApiResponse.success("Success", trade));
}
```

### Response DTO Example (Service)
```java
public AuthResponse login(LoginRequest request) {
    // Process login...
    
    return AuthResponse.builder()
        .token(jwtToken)
        .username(user.getUsername())
        .email(user.getEmail())
        .role(user.getRole().name())
        .build();
}
```

---

## 📦 Dependencies Required

These DTOs use the following dependencies (already in pom.xml):

**Lombok:**
- `@Data` - Generates getters/setters/toString/equals/hashCode
- `@Builder` - Builder pattern
- `@NoArgsConstructor` - No-argument constructor
- `@AllArgsConstructor` - All-arguments constructor

**Jakarta Validation:**
- `@NotBlank` - String validation
- `@NotNull` - Null check
- `@Email` - Email format validation
- `@Positive` - Number > 0 validation

---

## 🧪 Testing DTOs

### Manual Validation Test
```java
ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
Validator validator = factory.getValidator();

LoginRequest request = new LoginRequest();
request.setUsername("");  // Invalid - blank
request.setPassword("test");

Set<ConstraintViolation<LoginRequest>> violations = 
    validator.validate(request);

// violations will contain: "Username is required"
```

### Controller Test with MockMvc
```java
@Test
void testInvalidLogin() throws Exception {
    mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\":\"\",\"password\":\"test\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.data.username").exists());
}
```

---

## 📝 Common Usage Patterns

### 1. Login Flow
```java
// Create request
LoginRequest request = new LoginRequest("trader1", "password123");

// Call controller
AuthResponse response = authController.login(request);

// Save token
String token = response.getToken();
```

### 2. Submit Trade Flow
```java
// Create request
BlockTradeRequest request = BlockTradeRequest.builder()
    .symbol("AAPL")
    .side(TradeSide.BUY)
    .quantity(new BigDecimal("100000"))
    .price(new BigDecimal("150.50"))
    .build();

// Submit (validation happens automatically)
ApiResponse<BlockTrade> response = tradeController.submitTrade(request);
```

### 3. Error Handling
```java
try {
    ApiResponse<Trade> response = tradeService.getTrade(tradeId);
    if (response.isSuccess()) {
        Trade trade = response.getData();
        // Process trade
    }
} catch (RuntimeException e) {
    // Returns ApiResponse.error(e.getMessage())
}
```

---

## ✅ Best Practices

1. **Always use @Valid in controllers** to trigger validation
2. **Use ApiResponse for consistency** across all endpoints
3. **Add custom validation messages** for clarity
4. **Use Builder pattern** for complex DTOs
5. **Keep DTOs simple** - no business logic
6. **Document required vs optional fields** clearly
7. **Use appropriate validation annotations** (@NotBlank vs @NotNull)

---

## 🐛 Common Issues

**Issue:** Validation not working
- **Solution:** Add `@Valid` annotation in controller method parameter

**Issue:** "Email must be valid" for correct email
- **Solution:** Check for extra whitespace, use trim()

**Issue:** BigDecimal validation fails
- **Solution:** Use `@Positive` not `@Min(1)` for decimals

**Issue:** Enum validation fails
- **Solution:** Ensure exact case match (e.g., "BUY" not "buy")

---

## 📚 Related Components

**Enums Used:**
- `UserRole` (TRADER, COMPLIANCE_OFFICER, RISK_MANAGER, OPERATIONS, ADMIN)
- `TradeSide` (BUY, SELL)
- `OrderType` (MARKET, LIMIT, STOP_LOSS, ICEBERG, VWAP, TWAP)

**Controllers Using These DTOs:**
- AuthController
- TradeController
- OrderController
- QuoteController

**Exception Handler:**
- GlobalExceptionHandler (handles validation errors)

---

**Last Updated:** December 2024
**Total DTOs:** 7 (5 Request + 2 Response)
**Validation Framework:** Jakarta Bean Validation 3.0
**Lombok Required:** Yes
