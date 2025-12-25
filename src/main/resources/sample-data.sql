-- Sample data for Block Trade System

-- Note: Passwords are BCrypt hashed version of "password123"
-- In real application, users would be created via the registration endpoint

-- This file can be loaded manually or used as reference
-- The application uses create-drop strategy, so data is reset on each restart

-- Sample Counterparties
INSERT INTO counterparties (id, counterparty_id, name, legal_entity_identifier, country, contact_email, is_active, is_approved, risk_rating, created_at, updated_at, version) 
VALUES 
(1, 'CP-ABC12345', 'Goldman Sachs', 'XXXX-XXXX-XXXX', 'USA', 'contact@gs.com', true, true, 'A', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, 'CP-DEF67890', 'JP Morgan', 'YYYY-YYYY-YYYY', 'USA', 'contact@jpm.com', true, true, 'A', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(3, 'CP-GHI11111', 'Barclays', 'ZZZZ-ZZZZ-ZZZZ', 'UK', 'contact@barclays.com', true, false, 'B', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Sample Positions
INSERT INTO positions (id, symbol, account_id, quantity, average_price, market_value, unrealized_pnl, realized_pnl, exposure, created_at, updated_at, version)
VALUES
(1, 'AAPL', 'ACC-001', 50000, 150.00, 7500000, 25000, 0, 7500000, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, 'MSFT', 'ACC-001', 30000, 320.00, 9600000, 15000, 0, 9600000, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(3, 'GOOGL', 'ACC-002', 20000, 140.00, 2800000, -5000, 0, 2800000, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Sample usage notes:
-- 1. Start the application
-- 2. Register users via API: /api/auth/register
-- 3. Login to get JWT token: /api/auth/login
-- 4. Use token to access protected endpoints
-- 5. Create trades, orders, quotes via API
