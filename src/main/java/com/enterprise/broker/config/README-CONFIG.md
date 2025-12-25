# Configuration Files - Block Trade System

## 📁 All 5 Config Files

These files go in: `src/main/java/com/enterprise/blocktrade/config/`

---

## 1️⃣ AuditConfig.java
**Purpose:** Configures JPA auditing to automatically track who created/modified entities

**Key Features:**
- Automatically captures username of current user
- Sets "system" for operations before authentication
- Works with @CreatedBy and @LastModifiedBy annotations

**Usage:**
- Enables audit trail on all entities extending BaseEntity
- Tracks created_by and last_modified_by columns

---

## 2️⃣ SecurityConfig.java
**Purpose:** Complete Spring Security configuration with JWT authentication

**Key Features:**
- JWT-based stateless authentication
- Role-based authorization
- BCrypt password encoding
- CSRF disabled for REST API
- Public endpoints: /api/auth/**, /swagger-ui/**, /v3/api-docs/**
- Protected endpoints: Everything else requires authentication
- Admin-only: /actuator/**

**Security Flow:**
1. User sends credentials to /api/auth/login
2. Server validates and returns JWT token
3. Client includes token in Authorization header: "Bearer <token>"
4. JwtAuthenticationFilter validates token on each request
5. Security context is populated with user details

---

## 3️⃣ OpenApiConfig.java
**Purpose:** Swagger/OpenAPI documentation configuration

**Key Features:**
- API title and description
- Contact information
- Server URLs (local and production)
- JWT Bearer authentication scheme for Swagger UI

**Swagger UI Access:**
- Development: http://localhost:8080/swagger-ui.html
- Click "Authorize" button to add JWT token

---

## 4️⃣ DataLoader.java
**Purpose:** Loads sample data on application startup

**Key Features:**
- Creates 4 default users (admin, trader, compliance, operations)
- Creates 2 sample counterparties (Goldman Sachs, JP Morgan)
- Only runs if database is empty

**Default Users:**
| Username    | Password       | Role               |
|-------------|----------------|---------------------|
| admin       | admin123       | ADMIN              |
| trader      | trader123      | TRADER             |
| compliance  | compliance123  | COMPLIANCE_OFFICER |
| operations  | operations123  | OPERATIONS         |

**Note:** In production, disable this or use environment-specific profiles

---

## 5️⃣ OpenAPIConfig.java
**Purpose:** Duplicate of OpenApiConfig.java (can be removed)

**Note:** This appears to be a duplicate. Keep only OpenApiConfig.java

---

## 🚀 Quick Setup

### 1. Copy all files to config directory
```bash
cp *.java src/main/java/com/enterprise/blocktrade/config/
```

### 2. Dependencies Required (already in pom.xml)
- Spring Security
- Spring Data JPA
- Springdoc OpenAPI
- JWT (JJWT)
- Lombok

### 3. Related Files Needed
- JwtAuthenticationFilter.java (in security package)
- JwtUtil.java (in security package)
- UserDetailsService implementation

---

## 🔧 Configuration Tips

### Customize JWT Secret
In `application.properties`:
```properties
jwt.secret=yourVeryLongSecretKeyHere
jwt.expiration=86400000  # 24 hours
```

### Disable DataLoader in Production
Add to DataLoader.java:
```java
@Profile("!prod")  // Only run in non-production
@Component
public class DataLoader implements CommandLineRunner {
```

### Add CORS Configuration (if needed)
Add to SecurityConfig.java:
```java
.cors(cors -> cors.configurationSource(request -> {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:3000"));
    config.setAllowedMethods(List.of("*"));
    config.setAllowedHeaders(List.of("*"));
    return config;
}))
```

---

## 🔐 Security Best Practices

1. **Change default passwords** in DataLoader or disable it
2. **Use strong JWT secret** (min 256 bits)
3. **Enable HTTPS** in production
4. **Implement password policies** (min length, complexity)
5. **Add rate limiting** to prevent brute force
6. **Enable CORS** only for trusted origins
7. **Use environment variables** for secrets

---

## 📝 Testing Configuration

### Test JWT Authentication
```bash
# 1. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"trader","password":"trader123"}'

# 2. Use returned token
curl -X GET http://localhost:8080/api/trades \
  -H "Authorization: Bearer <your-token>"
```

### Test Role-Based Access
- TRADER can submit trades
- COMPLIANCE_OFFICER can approve compliance checks
- ADMIN can access actuator endpoints

---

## 🐛 Troubleshooting

**Issue:** 401 Unauthorized
- Check JWT token is valid and not expired
- Ensure "Bearer " prefix in Authorization header

**Issue:** 403 Forbidden
- User role doesn't have permission
- Check @PreAuthorize annotations on endpoints

**Issue:** DataLoader errors
- Check database connection
- Ensure entities are properly configured
- Verify password encoder is working

---

## ✅ Verification Checklist

- [ ] All 5 files copied to config directory
- [ ] Security dependencies in pom.xml
- [ ] JWT secret configured in application.properties
- [ ] DataLoader creates users successfully
- [ ] Swagger UI accessible at /swagger-ui.html
- [ ] JWT authentication works for protected endpoints
- [ ] Role-based authorization enforced

---

**Last Updated:** December 2024
**Java Version:** 21
**Spring Boot Version:** 3.2.1
