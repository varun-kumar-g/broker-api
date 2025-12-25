# Test Files - Block Trade System

## 📁 Test File

This file goes in: `src/test/java/com/enterprise/blocktrade/controller/`

---

## 📋 Test Overview

| Test Class | Purpose | Tests | Framework |
|------------|---------|-------|-----------|
| **AuthControllerTest** | Integration tests for authentication | 2 tests | JUnit 5 + MockMvc |

---

## AuthControllerTest.java

**Purpose:** Integration testing for authentication endpoints

**Framework:**
- JUnit 5 (@Test)
- Spring Boot Test (@SpringBootTest)
- MockMvc (@AutoConfigureMockMvc)
- Jackson ObjectMapper

**Annotations:**
```java
@SpringBootTest              // Loads full Spring context
@AutoConfigureMockMvc        // Auto-configures MockMvc
```

---

## Test Methods

### 1️⃣ shouldLoginSuccessfully()

**Purpose:** Test successful login

**Test Flow:**
1. Create LoginRequest with valid credentials
2. Convert to JSON
3. POST to /api/auth/login
4. Verify HTTP 200 OK
5. Verify JWT token exists in response
6. Verify username and role

**Code:**
```java
@Test
void shouldLoginSuccessfully() throws Exception {
    LoginRequest request = new LoginRequest("trader", "trader123");
    
    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.username").value("trader"))
            .andExpect(jsonPath("$.role").value("TRADER"));
}
```

**Expected Response:**
```json
{
  "token": "eyJhbGc...",
  "type": "Bearer",
  "username": "trader",
  "email": "trader@blocktrade.com",
  "role": "TRADER"
}
```

---

### 2️⃣ shouldFailLoginWithInvalidCredentials()

**Purpose:** Test login failure with wrong password

**Test Flow:**
1. Create LoginRequest with invalid password
2. POST to /api/auth/login
3. Verify HTTP 401 Unauthorized

**Code:**
```java
@Test
void shouldFailLoginWithInvalidCredentials() throws Exception {
    LoginRequest request = new LoginRequest("trader", "wrongpassword");
    
    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnauthorized());
}
```

---

## How to Run Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AuthControllerTest
```

### Run Specific Test Method
```bash
mvn test -Dtest=AuthControllerTest#shouldLoginSuccessfully
```

### Run with Coverage
```bash
mvn test jacoco:report
```

### Run in IDE
- IntelliJ IDEA: Right-click test class → Run
- Eclipse: Right-click test class → Run As → JUnit Test

---

## Test Dependencies

```xml
<!-- JUnit 5 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- Includes:
     - JUnit 5
     - Mockito
     - MockMvc
     - Hamcrest
     - AssertJ
     - JSONPath
-->
```

---

## Writing More Tests

### Example: Test Registration
```java
@Test
void shouldRegisterNewUser() throws Exception {
    RegisterRequest request = RegisterRequest.builder()
        .username("newuser")
        .password("password123")
        .email("newuser@test.com")
        .role(UserRole.TRADER)
        .build();
    
    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.username").value("newuser"));
}
```

### Example: Test Trade Creation
```java
@Test
void shouldCreateTrade() throws Exception {
    // First, login to get token
    String token = loginAndGetToken();
    
    BlockTradeRequest request = BlockTradeRequest.builder()
        .symbol("AAPL")
        .side(TradeSide.BUY)
        .quantity(new BigDecimal("1000"))
        .price(new BigDecimal("150"))
        .build();
    
    mockMvc.perform(post("/api/trades")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.tradeId").exists())
            .andExpect(jsonPath("$.data.symbol").value("AAPL"));
}

private String loginAndGetToken() throws Exception {
    // Login logic to get JWT token
}
```

### Example: Test Validation
```java
@Test
void shouldFailWithEmptyUsername() throws Exception {
    LoginRequest request = new LoginRequest("", "password");
    
    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.data.username").exists());
}
```

---

## Test Structure Best Practices

### 1. Arrange-Act-Assert (AAA) Pattern
```java
@Test
void testExample() {
    // Arrange - Set up test data
    LoginRequest request = new LoginRequest("user", "pass");
    
    // Act - Execute the action
    ResultActions result = mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)));
    
    // Assert - Verify the results
    result.andExpect(status().isOk());
}
```

### 2. Test Method Naming
```java
// Good ✅
@Test
void shouldReturnTokenWhenLoginIsSuccessful()

@Test
void shouldReturn401WhenPasswordIsIncorrect()

@Test
void shouldValidateRequiredFields()

// Avoid ❌
@Test
void testLogin()

@Test
void test1()
```

### 3. Use @BeforeEach for Setup
```java
@BeforeEach
void setUp() {
    // Common setup code
    testUser = createTestUser();
}
```

### 4. Use @AfterEach for Cleanup
```java
@AfterEach
void tearDown() {
    // Cleanup code
    userRepository.deleteAll();
}
```

---

## MockMvc Cheat Sheet

### Making Requests
```java
// GET
mockMvc.perform(get("/api/trades/{id}", tradeId))

// POST
mockMvc.perform(post("/api/trades")
    .contentType(MediaType.APPLICATION_JSON)
    .content(jsonContent))

// PUT
mockMvc.perform(put("/api/trades/{id}", tradeId)
    .contentType(MediaType.APPLICATION_JSON)
    .content(jsonContent))

// DELETE
mockMvc.perform(delete("/api/trades/{id}", tradeId))

// With Headers
mockMvc.perform(get("/api/trades")
    .header("Authorization", "Bearer " + token))

// With Query Parameters
mockMvc.perform(get("/api/trades")
    .param("status", "PENDING"))
```

### Assertions
```java
// Status
.andExpect(status().isOk())              // 200
.andExpect(status().isCreated())         // 201
.andExpect(status().isBadRequest())      // 400
.andExpect(status().isUnauthorized())    // 401
.andExpect(status().isForbidden())       // 403
.andExpect(status().isNotFound())        // 404
.andExpect(status().isInternalServerError()) // 500

// JSON Path
.andExpect(jsonPath("$.token").exists())
.andExpect(jsonPath("$.username").value("trader"))
.andExpect(jsonPath("$.data.tradeId").exists())
.andExpect(jsonPath("$.success").value(true))
.andExpect(jsonPath("$.data[0].symbol").value("AAPL"))

// Content Type
.andExpect(content().contentType(MediaType.APPLICATION_JSON))
```

---

## Integration vs Unit Tests

### Integration Test (Current Example)
```java
@SpringBootTest              // Loads full Spring context
@AutoConfigureMockMvc
class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;
    
    // Tests entire flow: Controller → Service → Repository → Database
}
```

### Unit Test (Alternative)
```java
@WebMvcTest(AuthController.class)  // Only loads web layer
class AuthControllerUnitTest {
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private AuthService authService;  // Mock the service
    
    @Test
    void shouldCallAuthService() {
        // Verify service is called with correct parameters
        when(authService.login(any())).thenReturn(mockResponse);
    }
}
```

---

## Test Coverage Goals

**Recommended Coverage:**
- Controllers: 80%+
- Services: 90%+
- Repositories: 70%+ (Spring Data JPA handles most logic)
- Overall: 80%+

**Priority Testing:**
1. Happy path (successful scenarios)
2. Error cases (validation, not found, unauthorized)
3. Edge cases (null values, empty strings, boundaries)
4. Security (authentication, authorization)

---

## Continuous Integration

### GitHub Actions Example
```yaml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 21
        uses: actions/setup-java@v2
        with:
          java-version: '21'
      - name: Run tests
        run: mvn test
      - name: Generate coverage report
        run: mvn jacoco:report
```

---

## Common Testing Patterns

### 1. Test Authentication Flow
```java
@Test
void shouldAuthenticateUserAndReturnToken() {
    // Test complete auth flow
}
```

### 2. Test Authorization
```java
@Test
void shouldReturn403WhenUserLacksPermission() {
    // Test role-based access
}
```

### 3. Test Data Validation
```java
@Test
void shouldReturn400WhenRequestIsInvalid() {
    // Test validation rules
}
```

### 4. Test Business Logic
```java
@Test
void shouldCalculateCorrectTotalPrice() {
    // Test calculations
}
```

---

## Debugging Tests

### Print Request/Response
```java
mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonContent))
        .andDo(print())  // Print request and response
        .andExpect(status().isOk());
```

### Enable Debug Logging
```properties
# In application-test.properties
logging.level.org.springframework.test=DEBUG
logging.level.org.springframework.web=DEBUG
```

---

## Test Data Management

### Use @Sql for Test Data
```java
@Test
@Sql("/test-data.sql")  // Load test data before test
void testWithPredefinedData() {
    // Test runs with data from test-data.sql
}
```

### Use @Transactional for Cleanup
```java
@Test
@Transactional  // Rolls back after test
void testThatModifiesData() {
    // Changes are rolled back automatically
}
```

---

## ✅ Testing Best Practices

1. **Test one thing per test** - Each test should verify one behavior
2. **Use descriptive names** - Test name should explain what it tests
3. **Follow AAA pattern** - Arrange, Act, Assert
4. **Don't test Spring Boot** - Test your code, not the framework
5. **Use realistic test data** - Use data similar to production
6. **Clean up after tests** - Use @Transactional or @AfterEach
7. **Test error cases** - Don't just test the happy path
8. **Keep tests fast** - Fast tests encourage running them often
9. **Make tests independent** - Tests shouldn't depend on each other
10. **Document complex tests** - Add comments for complex test logic

---

**Last Updated:** December 2024
**Test Framework:** JUnit 5
**Spring Boot Version:** 3.2.1
**Total Test Classes:** 1 (example - add more!)
