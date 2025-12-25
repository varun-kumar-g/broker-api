# Exception Handling - Block Trade System

## 📁 All 2 Exception Files

These files go in: `src/main/java/com/enterprise/blocktrade/exception/`

---

## 📋 Exception Files Overview

| File | Type | Purpose |
|------|------|---------|
| **GlobalExceptionHandler.java** | @RestControllerAdvice | Centralized exception handling |
| **ErrorResponse.java** | DTO | Error response structure |

---

## 1️⃣ GlobalExceptionHandler.java

**Purpose:** Centralized exception handling for all REST controllers

**Annotation:** `@RestControllerAdvice`

**Handles 5 Exception Types:**

### 1. RuntimeException
```java
@ExceptionHandler(RuntimeException.class)
public ResponseEntity<ApiResponse<Void>> handleRuntimeException(RuntimeException ex)
```
- **Status:** 400 BAD_REQUEST
- **When:** Generic business logic errors
- **Example:** "Trade not found", "Counterparty not approved"

**Example Response:**
```json
{
  "success": false,
  "message": "Trade not found",
  "timestamp": "2025-01-10T10:30:00"
}
```

### 2. UsernameNotFoundException
```java
@ExceptionHandler(UsernameNotFoundException.class)
public ResponseEntity<ApiResponse<Void>> handleUsernameNotFoundException(UsernameNotFoundException ex)
```
- **Status:** 404 NOT_FOUND
- **When:** User not found in database
- **Example:** Login with non-existent username

**Example Response:**
```json
{
  "success": false,
  "message": "User not found: trader99",
  "timestamp": "2025-01-10T10:30:00"
}
```

### 3. BadCredentialsException
```java
@ExceptionHandler(BadCredentialsException.class)
public ResponseEntity<ApiResponse<Void>> handleBadCredentialsException(BadCredentialsException ex)
```
- **Status:** 401 UNAUTHORIZED
- **When:** Wrong password during login
- **Message:** Always "Invalid username or password" (security best practice)

**Example Response:**
```json
{
  "success": false,
  "message": "Invalid username or password",
  "timestamp": "2025-01-10T10:30:00"
}
```

### 4. MethodArgumentNotValidException (MOST IMPORTANT!)
```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex)
```
- **Status:** 400 BAD_REQUEST
- **When:** DTO validation fails (@Valid annotation)
- **Returns:** Field-level error messages

**Example Response:**
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "username": "Username is required",
    "email": "Email must be valid",
    "quantity": "Quantity must be positive"
  },
  "timestamp": "2025-01-10T10:30:00"
}
```

**Triggered By:**
```java
@PostMapping
public ResponseEntity<?> createTrade(@Valid @RequestBody BlockTradeRequest request) {
    // @Valid triggers validation
    // If validation fails, this exception is thrown
}
```

### 5. Exception (Catch-all)
```java
@ExceptionHandler(Exception.class)
public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex)
```
- **Status:** 500 INTERNAL_SERVER_ERROR
- **When:** Unexpected errors
- **Example:** Database connection failure, null pointer

**Example Response:**
```json
{
  "success": false,
  "message": "An unexpected error occurred: Connection refused",
  "timestamp": "2025-01-10T10:30:00"
}
```

---

## 2️⃣ ErrorResponse.java

**Purpose:** Standard error response format (Currently unused, but available)

**Fields:**
```java
LocalDateTime timestamp  // When error occurred
int status              // HTTP status code (400, 401, 404, 500)
String error            // Error type (Bad Request, Unauthorized, etc.)
String message          // Detailed error message
```

**Usage Example:**
```java
ErrorResponse error = ErrorResponse.builder()
    .timestamp(LocalDateTime.now())
    .status(400)
    .error("Bad Request")
    .message("Trade ID is required")
    .build();
```

**Note:** Currently, the system uses `ApiResponse<T>` for consistency across all endpoints (both success and error). `ErrorResponse` is available if you want a different error format.

---

## 🎯 Exception Handling Flow

### Request Flow:
```
1. Client sends request
        ↓
2. Spring validates @Valid DTOs
        ↓ (if validation fails)
3. MethodArgumentNotValidException thrown
        ↓
4. GlobalExceptionHandler catches it
        ↓
5. Returns 400 with field errors
        ↓
6. Client receives error response
```

### Business Logic Flow:
```
1. Controller calls service
        ↓
2. Service throws RuntimeException("Trade not found")
        ↓
3. GlobalExceptionHandler catches it
        ↓
4. Returns 400 with error message
        ↓
5. Client receives error response
```

---

## 📝 Error Response Format

All errors use the `ApiResponse<T>` wrapper for consistency:

```java
public class ApiResponse<T> {
    boolean success;       // Always false for errors
    String message;        // Error description
    T data;               // Error details (for validation errors)
    LocalDateTime timestamp; // When error occurred
}
```

**This provides consistent response format across the entire API!**

---

## 🔧 How to Use

### 1. Throw Exceptions in Service Layer
```java
@Service
public class TradeService {
    
    public BlockTrade getTradeById(String tradeId) {
        return repository.findByTradeId(tradeId)
            .orElseThrow(() -> new RuntimeException("Trade not found: " + tradeId));
            // GlobalExceptionHandler will catch this!
    }
}
```

### 2. Use @Valid for Input Validation
```java
@PostMapping
public ResponseEntity<?> createTrade(@Valid @RequestBody BlockTradeRequest request) {
    // Spring automatically validates
    // If validation fails, GlobalExceptionHandler catches it
    // No try-catch needed!
}
```

### 3. Let GlobalExceptionHandler Handle Everything
```java
// DON'T DO THIS ❌
@PostMapping
public ResponseEntity<?> createTrade(@RequestBody BlockTradeRequest request) {
    try {
        Trade trade = service.create(request);
        return ResponseEntity.ok(trade);
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}

// DO THIS INSTEAD ✅
@PostMapping
public ResponseEntity<?> createTrade(@Valid @RequestBody BlockTradeRequest request) {
    Trade trade = service.create(request);
    return ResponseEntity.ok(ApiResponse.success(trade));
    // GlobalExceptionHandler handles all exceptions!
}
```

---

## 🧪 Testing Error Handling

### Test Validation Errors
```java
@Test
void testValidationError() throws Exception {
    mockMvc.perform(post("/api/trades")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"symbol\":\"\"}"))  // Empty symbol
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.data.symbol").exists());
}
```

### Test Business Logic Errors
```java
@Test
void testTradeNotFound() throws Exception {
    mockMvc.perform(get("/api/trades/INVALID-ID"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value(containsString("not found")));
}
```

### Test Authentication Errors
```java
@Test
void testBadCredentials() throws Exception {
    mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\":\"user\",\"password\":\"wrong\"}"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.message").value("Invalid username or password"));
}
```

---

## 🎨 HTTP Status Code Mapping

| Status Code | Exception | When |
|-------------|-----------|------|
| **400** Bad Request | RuntimeException | Business logic errors |
| **400** Bad Request | MethodArgumentNotValidException | Validation errors |
| **401** Unauthorized | BadCredentialsException | Wrong password |
| **404** Not Found | UsernameNotFoundException | User not found |
| **500** Internal Server Error | Exception | Unexpected errors |

---

## 🚀 Adding Custom Exceptions

### Step 1: Create Custom Exception
```java
package com.enterprise.broker.exception;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
```

### Step 2: Add Handler to GlobalExceptionHandler
```java
@ExceptionHandler(InsufficientBalanceException.class)
public ResponseEntity<ApiResponse<Void>> handleInsufficientBalance(InsufficientBalanceException ex) {
    return ResponseEntity
        .status(HttpStatus.PAYMENT_REQUIRED)  // 402
        .body(ApiResponse.error(ex.getMessage()));
}
```

### Step 3: Throw in Service
```java
public void executeTrade(Trade trade) {
    if (account.getBalance().compareTo(trade.getAmount()) < 0) {
        throw new InsufficientBalanceException("Insufficient balance for trade");
    }
}
```

---

## 💡 Best Practices

### 1. Don't Catch Exceptions in Controllers
```java
// WRONG ❌
@PostMapping
public ResponseEntity<?> create(@RequestBody Request req) {
    try {
        service.create(req);
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}

// RIGHT ✅
@PostMapping
public ResponseEntity<?> create(@Valid @RequestBody Request req) {
    return ResponseEntity.ok(ApiResponse.success(service.create(req)));
}
```

### 2. Use Specific Exceptions
```java
// WRONG ❌
throw new Exception("Something went wrong");

// RIGHT ✅
throw new RuntimeException("Trade not found: " + tradeId);
```

### 3. Don't Expose Internal Details
```java
// WRONG ❌ - Exposes stack trace
.body(ApiResponse.error(ex.toString()));

// RIGHT ✅ - User-friendly message
.body(ApiResponse.error("Trade not found"));
```

### 4. Always Use @Valid for DTOs
```java
// Ensures validation errors are caught
@PostMapping
public ResponseEntity<?> create(@Valid @RequestBody Request req) {
    // ...
}
```

### 5. Log Errors (Add Logging)
```java
@ExceptionHandler(Exception.class)
public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
    log.error("Unexpected error", ex);  // Add logging!
    return ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiResponse.error("An unexpected error occurred"));
}
```

---

## 🔍 Common Scenarios

### Scenario 1: Invalid Input
```
Request: POST /api/trades
Body: {"symbol": "", "quantity": -100}

Response: 400 Bad Request
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "symbol": "Symbol is required",
    "quantity": "Quantity must be positive"
  }
}
```

### Scenario 2: Resource Not Found
```
Request: GET /api/trades/INVALID-123

Response: 400 Bad Request
{
  "success": false,
  "message": "Trade not found: INVALID-123"
}
```

### Scenario 3: Authentication Failed
```
Request: POST /api/auth/login
Body: {"username": "trader1", "password": "wrong"}

Response: 401 Unauthorized
{
  "success": false,
  "message": "Invalid username or password"
}
```

### Scenario 4: Unexpected Error
```
Request: POST /api/trades
(Database connection fails)

Response: 500 Internal Server Error
{
  "success": false,
  "message": "An unexpected error occurred: Connection refused"
}
```

---

## ✅ Benefits of This Approach

1. **Consistency** - All errors use same ApiResponse format
2. **Simplicity** - Controllers don't need try-catch
3. **Centralized** - All error handling in one place
4. **Maintainable** - Easy to add new error types
5. **Clean Code** - Controllers focus on business logic
6. **Testable** - Easy to test error scenarios
7. **User-Friendly** - Clear, structured error messages

---

## 📦 Dependencies

```xml
<!-- Already included in Spring Boot Starter Web -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- For validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

---

**Last Updated:** December 2024
**Total Exception Handlers:** 5
**Package:** com.enterprise.broker.exception
