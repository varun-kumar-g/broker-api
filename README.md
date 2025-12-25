# Broker API - Internal Brokers Application

Enterprise-level Spring Boot application for internal broker operations with complete trading functionality.

## Features

✅ **Authentication & Authorization** - JWT-based security with role management  
✅ **Account Management** - Create and manage trading accounts  
✅ **Trading Engine** - Execute buy/sell orders (Market, Limit, Stop orders)  
✅ **Order Management** - Track, manage, and cancel orders  
✅ **Portfolio Management** - Real-time portfolio tracking with P&L  
✅ **Market Data** - Mock market data service  
✅ **Risk Management** - Balance checks and order validation  
✅ **Audit Logging** - Complete activity tracking  
✅ **API Documentation** - Swagger/OpenAPI integration  

## Tech Stack

- Java 21
- Spring Boot 3.2.0
- Spring Security with JWT
- Spring Data JPA
- H2 Database (in-memory)
- Lombok
- Swagger/OpenAPI
- Maven

## Quick Start

### Prerequisites
- Java 21 or higher
- Maven 3.6+

### Build & Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

Application starts on `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

### Accounts
- `POST /api/accounts` - Create new account
- `GET /api/accounts/{accountNumber}` - Get account details
- `GET /api/accounts/my-accounts` - Get user's accounts

### Orders
- `POST /api/orders` - Place new order
- `GET /api/orders/{orderNumber}` - Get order details
- `GET /api/orders/account/{accountNumber}` - Get account orders
- `DELETE /api/orders/{orderNumber}` - Cancel order

### Portfolio
- `GET /api/portfolio/account/{accountNumber}` - Get portfolio

### Market Data
- `GET /api/market/{symbol}` - Get market data for symbol

## Swagger UI

Access API documentation: `http://localhost:8080/swagger-ui.html`

## H2 Console

Access database console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:brokerdb`
- Username: `sa`
- Password: `password`

## Example Usage

### 1. Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "trader1",
    "password": "password123",
    "email": "trader1@example.com",
    "roles": ["USER"]
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "trader1",
    "password": "password123"
  }'
```

### 3. Create Account (use token from login)
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "trader1",
    "accountType": "CASH",
    "initialBalance": 100000
  }'
```

### 4. Place Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "ACC-XXXXXXXX",
    "symbol": "AAPL",
    "orderType": "MARKET",
    "side": "BUY",
    "quantity": 10,
    "price": 150.00
  }'
```

## Project Structure

```
broker-api/
├── src/main/java/com/enterprise/broker/
│   ├── config/              # Security & app configuration
│   ├── controller/          # REST controllers
│   ├── dto/                 # Data Transfer Objects
│   ├── exception/           # Exception handlers
│   ├── model/               # JPA entities
│   ├── repository/          # Data repositories
│   ├── security/            # JWT & security components
│   └── service/             # Business logic
│       ├── AuthService
│       ├── AccountService
│       ├── OrderService
│       ├── TradingEngineService
│       ├── RiskManagementService
│       ├── PortfolioService
│       ├── MarketDataService
│       └── AuditService
└── src/main/resources/
    └── application.yml
```

## Security

- JWT token expiration: 24 hours
- Password encryption: BCrypt
- Role-based access control
- Stateless authentication

## Production Considerations

For production deployment, update:
1. Use PostgreSQL/MySQL instead of H2
2. Implement real market data integration
3. Add circuit breakers for external services
4. Configure proper CORS policies
5. Enable SSL/TLS
6. Set up proper logging (ELK stack)
7. Add monitoring (Prometheus/Grafana)
8. Implement caching (Redis)
9. Add rate limiting
10. Configure proper backup strategies

## License

Enterprise Internal Use Only
