-- Sample Data for NovaPay Digital Bank Application
-- Insert test data for development and testing

-- Insert sample users
-- Password: Password@123 (hashed with BCrypt in production)
INSERT INTO users (first_name, last_name, email, phone, password, date_of_birth, address, city, state, postal_code, country, is_active, is_email_verified)
VALUES 
    ('John', 'Doe', 'john.doe@novapay.com', '1234567890', '$2a$10$slYQmyNdGzin7olVN3p5be7DkH0dOWj2w.V3p2S.4L1X8q.lSr5jG', '1990-01-15', '123 Main St', 'New York', 'NY', '10001', 'USA', true, true),
    ('Jane', 'Smith', 'jane.smith@novapay.com', '0987654321', '$2a$10$slYQmyNdGzin7olVN3p5be7DkH0dOWj2w.V3p2S.4L1X8q.lSr5jG', '1992-05-20', '456 Oak Ave', 'Los Angeles', 'CA', '90001', 'USA', true, true),
    ('Mike', 'Johnson', 'mike.johnson@novapay.com', '5555555555', '$2a$10$slYQmyNdGzin7olVN3p5be7DkH0dOWj2w.V3p2S.4L1X8q.lSr5jG', '1988-03-10', '789 Pine Rd', 'Chicago', 'IL', '60601', 'USA', true, true),
    ('Admin', 'User', 'admin@novapay.com', '1111111111', '$2a$10$slYQmyNdGzin7olVN3p5be7DkH0dOWj2w.V3p2S.4L1X8q.lSr5jG', '1985-12-25', '999 Admin Way', 'San Francisco', 'CA', '94102', 'USA', true, true);

-- Insert user roles
INSERT INTO user_roles (user_id, role) VALUES
    (1, 'ROLE_USER'),
    (2, 'ROLE_USER'),
    (3, 'ROLE_USER'),
    (4, 'ROLE_ADMIN'),
    (4, 'ROLE_USER');

-- Insert sample accounts
INSERT INTO accounts (account_number, account_type, balance, available_balance, currency, user_id, is_active, is_primary, account_status)
VALUES
    ('ACCABC1234567890123', 'SAVINGS', 5000.00, 5000.00, 'USD', 1, true, true, 'ACTIVE'),
    ('ACCDEF9876543210456', 'CHECKING', 2500.00, 2500.00, 'USD', 1, true, false, 'ACTIVE'),
    ('ACCGHI5555555555789', 'SAVINGS', 10000.00, 10000.00, 'USD', 2, true, true, 'ACTIVE'),
    ('ACCJKL1111111111012', 'CHECKING', 3500.00, 3500.00, 'USD', 2, true, false, 'ACTIVE'),
    ('ACCMNO2222222222345', 'BUSINESS', 50000.00, 50000.00, 'USD', 3, true, true, 'ACTIVE');

-- Insert sample transactions
INSERT INTO transactions (transaction_id, from_account_id, to_account_id, amount, description, transaction_type, transaction_status, reference_number, notes, created_by)
VALUES
    ('TXN1704067200000ABC001', 1, 3, 1000.00, 'Payment to Jane', 'TRANSFER', 'COMPLETED', 'REFABC001DEF', 'Personal transfer', '1'),
    ('TXN1704067300000ABC002', 1, NULL, 500.00, 'ATM Withdrawal', 'WITHDRAWAL', 'COMPLETED', 'REFABC002DEF', 'Cash withdrawal', '1'),
    ('TXN1704067400000ABC003', 3, 1, 250.00, 'Refund payment', 'TRANSFER', 'COMPLETED', 'REFABC003DEF', 'Partial refund', '2'),
    ('TXN1704067500000ABC004', 2, 4, 750.00, 'Payment to Mike', 'TRANSFER', 'COMPLETED', 'REFABC004DEF', 'Business payment', '2'),
    ('TXN1704067600000ABC005', 1, NULL, 100.00, 'Bank Deposit', 'DEPOSIT', 'COMPLETED', 'REFABC005DEF', 'Cash deposit', '1');

-- Insert sample payments
INSERT INTO payments (payment_id, account_id, amount, payee_name, payee_account, payment_method, purpose, payment_status, created_by)
VALUES
    ('PAY1704067200000XYZ001', 1, 250.00, 'Electric Company', 'ELEC-ACC-123', 'BANK_TRANSFER', 'Utility Bill', 'COMPLETED', '1'),
    ('PAY1704067300000XYZ002', 1, 150.00, 'Internet Provider', 'ISP-ACC-456', 'BANK_TRANSFER', 'Internet Bill', 'COMPLETED', '1'),
    ('PAY1704067400000XYZ003', 3, 500.00, 'Mortgage Lender', 'MORT-ACC-789', 'BANK_TRANSFER', 'Mortgage Payment', 'COMPLETED', '2'),
    ('PAY1704067500000XYZ004', 2, 100.00, 'Water Company', 'WATER-ACC-012', 'BANK_TRANSFER', 'Water Bill', 'PENDING', '2');

-- Update timestamp for "updated_at" columns
UPDATE users SET updated_at = CURRENT_TIMESTAMP;
UPDATE accounts SET updated_at = CURRENT_TIMESTAMP;
UPDATE transactions SET updated_at = CURRENT_TIMESTAMP;
UPDATE payments SET updated_at = CURRENT_TIMESTAMP;

-- Display inserted data for verification
SELECT 'Users' as table_name, COUNT(*) as row_count FROM users
UNION ALL
SELECT 'Accounts', COUNT(*) FROM accounts
UNION ALL
SELECT 'Transactions', COUNT(*) FROM transactions
UNION ALL
SELECT 'Payments', COUNT(*) FROM payments;
