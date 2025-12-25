# REST Controllers - Block Trade System

## 📁 All 10 Controller Files

These files go in: `src/main/java/com/enterprise/blocktrade/controller/`

---

## 📚 Controller Overview

| Controller | Endpoints | Role Access | Purpose |
|------------|-----------|-------------|---------|
| **AuthController** | 2 | Public | User registration & login |
| **TradeController** | 6 | TRADER, ADMIN | Block trade management |
| **OrderController** | 4 | TRADER, ADMIN | Order lifecycle |
| **QuoteController** | 3 | All authenticated | Quote requests |
| **CounterpartyController** | 4 | OPERATIONS, COMPLIANCE, ADMIN | Trading partner mgmt |
| **PositionController** | 3 | All authenticated | Position tracking |
| **ComplianceController** | 3 | COMPLIANCE_OFFICER, ADMIN | Pre-trade checks |
| **SettlementController** | 4 | OPERATIONS, ADMIN | Trade settlement |
| **NotificationController** | 4 | All authenticated | Alert system |
| **ReportingController** | 2 | RISK_MANAGER, ADMIN | Reports |

**Total: 35 API endpoints**

---

## 1️⃣ AuthController.java

**Endpoints:**
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

**Access:** Public (no authentication required)

**Sample Request:**
```json
POST /api/auth/register
{
  "username": "trader1",
  "password": "password123",
  "email": "trader1@enterprise.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "TRADER"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGc...",
    "type": "Bearer",
    "username": "trader1",
    "email": "trader1@enterprise.com",
    "role": "TRADER"
  }
}
```

---

## 2️⃣ TradeController.java

**Endpoints:**
- `POST /api/trades` - Submit new block trade
- `GET /api/trades/{tradeId}` - Get trade by ID
- `GET /api/trades` - Get all trades
- `GET /api/trades/status/{status}` - Get trades by status
- `PUT /api/trades/{tradeId}/execute` - Execute trade
- `PUT /api/trades/{tradeId}/cancel` - Cancel trade

**Access:** 
- Create/Execute/Cancel: TRADER, ADMIN
- View: All authenticated users

**Sample Request:**
```json
POST /api/trades
{
  "symbol": "AAPL",
  "side": "BUY",
  "quantity": 100000,
  "price": 150.50,
  "counterpartyId": 1,
  "notes": "Large institutional purchase"
}
```

**Trade Lifecycle:**
```
PENDING → SUBMITTED → EXECUTING → EXECUTED → SETTLED
         ↓
      CANCELLED
```

---

## 3️⃣ OrderController.java

**Endpoints:**
- `POST /api/orders` - Create new order
- `GET /api/orders/{orderId}` - Get order by ID
- `GET /api/orders` - Get all orders
- `PUT /api/orders/{orderId}/cancel` - Cancel order

**Access:**
- Create/Cancel: TRADER, ADMIN
- View: All authenticated users

**Sample Request:**
```json
POST /api/orders
{
  "symbol": "MSFT",
  "orderType": "LIMIT",
  "side": "SELL",
  "quantity": 50000,
  "limitPrice": 320.00
}
```

**Order Types:**
- MARKET
- LIMIT
- STOP_LOSS
- ICEBERG
- VWAP
- TWAP

---

## 4️⃣ QuoteController.java

**Endpoints:**
- `POST /api/quotes` - Request quote
- `GET /api/quotes/{quoteId}` - Get quote by ID
- `GET /api/quotes/active` - Get active quotes

**Access:** All authenticated users

**Sample Request:**
```json
POST /api/quotes
{
  "symbol": "GOOGL",
  "side": "BUY",
  "quantity": 75000
}
```

**Response:**
```json
{
  "quoteId": "QT-ABC123",
  "symbol": "GOOGL",
  "bidPrice": 140.25,
  "askPrice": 140.75,
  "midPrice": 140.50,
  "spread": 0.50,
  "validUntil": "2025-01-10T15:30:00"
}
```

---

## 5️⃣ CounterpartyController.java

**Endpoints:**
- `POST /api/counterparties` - Create counterparty
- `GET /api/counterparties/{counterpartyId}` - Get by ID
- `GET /api/counterparties` - Get all
- `PUT /api/counterparties/{counterpartyId}/approve` - Approve

**Access:**
- Create: OPERATIONS, ADMIN
- Approve: COMPLIANCE_OFFICER, ADMIN
- View: All authenticated users

**Sample Request:**
```json
POST /api/counterparties
{
  "name": "Goldman Sachs",
  "legalEntityIdentifier": "XXX-XXX-XXX",
  "country": "USA",
  "contactEmail": "trading@gs.com",
  "contactPhone": "+1-212-555-0100",
  "riskRating": "A"
}
```

---

## 6️⃣ PositionController.java

**Endpoints:**
- `GET /api/positions` - Get all positions
- `GET /api/positions/account/{accountId}` - Get by account
- `GET /api/positions/{symbol}/{accountId}` - Get specific position

**Access:** All authenticated users

**Response Example:**
```json
{
  "symbol": "AAPL",
  "accountId": "ACC-001",
  "quantity": 100000,
  "averagePrice": 150.25,
  "marketValue": 15025000,
  "unrealizedPnL": 25000,
  "exposure": 15025000
}
```

---

## 7️⃣ ComplianceController.java

**Endpoints:**
- `POST /api/compliance/check` - Perform compliance check
- `GET /api/compliance/trade/{tradeId}` - Get checks for trade
- `PUT /api/compliance/{checkId}/approve` - Approve check

**Access:** COMPLIANCE_OFFICER, ADMIN

**Sample Request:**
```bash
POST /api/compliance/check?tradeId=BT-ABC123&checkType=RISK_LIMIT
```

**Check Types:**
- RISK_LIMIT
- COUNTERPARTY
- REGULATORY
- CREDIT
- POSITION_LIMIT

**Workflow:**
1. Trade submitted
2. Compliance check performed
3. Check passes/fails
4. If failed, requires approval
5. Trade can proceed after approval

---

## 8️⃣ SettlementController.java

**Endpoints:**
- `POST /api/settlements` - Create settlement
- `GET /api/settlements/{settlementId}` - Get by ID
- `GET /api/settlements/trade/{tradeId}` - Get by trade
- `PUT /api/settlements/{settlementId}/settle` - Mark settled

**Access:** OPERATIONS, ADMIN

**Sample Request:**
```bash
POST /api/settlements?tradeId=BT-ABC123&settlementDate=2025-01-15&amount=15050000&currency=USD
```

**Settlement Lifecycle:**
```
PENDING → SETTLED
        ↓
      FAILED
```

---

## 9️⃣ NotificationController.java

**Endpoints:**
- `POST /api/notifications` - Create notification
- `GET /api/notifications/recipient/{recipient}` - Get by recipient
- `GET /api/notifications/unread` - Get unread
- `PUT /api/notifications/{id}/read` - Mark as read

**Access:** All authenticated users

**Notification Types:**
- EMAIL
- SMS
- IN_APP

**Use Cases:**
- Trade execution alerts
- Compliance check results
- Settlement confirmations
- System notifications

---

## 🔟 ReportingController.java

**Endpoints:**
- `GET /api/reports/daily?date={date}` - Daily trading report
- `GET /api/reports/volume?symbol={symbol}` - Volume report

**Access:** RISK_MANAGER, ADMIN

**Daily Report Example:**
```bash
GET /api/reports/daily?date=2025-01-10T00:00:00
```

**Response:**
```json
{
  "date": "2025-01-10",
  "totalTrades": 45,
  "totalVolume": 5000000,
  "totalValue": 750000000,
  "trades": [...]
}
```

---

## 🚀 Quick Testing Guide

### 1. Start with Authentication
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"trader1","password":"pass123","email":"t@e.com","role":"TRADER"}'

# Save the token!
TOKEN="eyJhbGc..."
```

### 2. Test Each Controller
```bash
# Trades
curl -X GET http://localhost:8080/api/trades \
  -H "Authorization: Bearer $TOKEN"

# Orders
curl -X GET http://localhost:8080/api/orders \
  -H "Authorization: Bearer $TOKEN"

# Quotes
curl -X POST http://localhost:8080/api/quotes \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"symbol":"AAPL","side":"BUY","quantity":10000}'
```

---

## 🔐 Security Features

### Role-Based Access Control

| Role | Permissions |
|------|------------|
| **TRADER** | Submit/cancel trades & orders, view all data |
| **COMPLIANCE_OFFICER** | Perform checks, approve counterparties |
| **RISK_MANAGER** | View reports, positions |
| **OPERATIONS** | Create settlements, manage counterparties |
| **ADMIN** | Full access to everything |

### JWT Authentication
- All endpoints (except /api/auth/**) require JWT token
- Token format: `Authorization: Bearer <token>`
- Token expires in 24 hours (configurable)

### Method-Level Security
- `@PreAuthorize("hasAnyRole('TRADER', 'ADMIN')")`
- Automatically checks user role before method execution
- Returns 403 Forbidden if role doesn't match

---

## 📝 Common Response Patterns

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2025-01-10T10:30:00"
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error description",
  "timestamp": "2025-01-10T10:30:00"
}
```

### Validation Error
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "symbol": "Symbol is required",
    "quantity": "Quantity must be positive"
  }
}
```

---

## 🐛 Troubleshooting

**401 Unauthorized**
- Missing or invalid JWT token
- Token expired (24 hours)
- Solution: Login again to get new token

**403 Forbidden**
- User doesn't have required role
- Check @PreAuthorize annotations
- Solution: Use account with correct role

**400 Bad Request**
- Validation errors
- Missing required fields
- Invalid data format
- Check request body against DTO requirements

**404 Not Found**
- Resource doesn't exist
- Check IDs are correct
- Verify data was created successfully

---

## ✅ Testing Checklist

- [ ] AuthController: Register & Login work
- [ ] TradeController: Submit, execute, cancel trades
- [ ] OrderController: Create and cancel orders
- [ ] QuoteController: Request quotes successfully
- [ ] CounterpartyController: Create and approve counterparties
- [ ] PositionController: View positions
- [ ] ComplianceController: Perform checks (use COMPLIANCE role)
- [ ] SettlementController: Create settlements (use OPERATIONS role)
- [ ] NotificationController: Create and read notifications
- [ ] ReportingController: Generate reports (use RISK_MANAGER role)

---

## 📦 Required Dependencies

All controllers need these DTOs, Entities, and Services:

**DTOs:**
- LoginRequest, RegisterRequest
- BlockTradeRequest, OrderRequest, QuoteRequest
- ApiResponse, AuthResponse

**Entities:**
- User, BlockTrade, Order, Quote
- Counterparty, Position, ComplianceCheck
- Settlement, Notification

**Services:**
- AuthService, TradeService, OrderService
- QuoteService, CounterpartyService, PositionService
- ComplianceService, SettlementService
- NotificationService, ReportingService

---

**Last Updated:** December 2024
**Total Endpoints:** 35
**Authentication:** JWT Bearer Token
**Authorization:** Role-Based Access Control (RBAC)
