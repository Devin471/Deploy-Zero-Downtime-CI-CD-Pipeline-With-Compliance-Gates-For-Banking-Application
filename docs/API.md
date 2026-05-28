# NovaPay API Documentation

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication

All endpoints (except `/auth/register` and `/auth/login`) require JWT authentication.

### Header
```
Authorization: Bearer <access_token>
```

### Token Storage
Tokens are stored in localStorage:
- `accessToken` - Short-lived token (24 hours)
- `refreshToken` - Long-lived token (7 days)

---

## Authentication Endpoints

### 1. Register User
**POST** `/auth/register`

Register a new user account.

#### Request Body
```json
{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "phone": "1234567890",
    "password": "SecurePassword123",
    "confirmPassword": "SecurePassword123",
    "dateOfBirth": "1990-01-15",
    "address": "123 Main St",
    "city": "New York",
    "state": "NY",
    "postalCode": "10001",
    "country": "USA"
}
```

#### Response (201 Created)
```json
{
    "success": true,
    "message": "User registered successfully",
    "data": {
        "id": 1,
        "firstName": "John",
        "lastName": "Doe",
        "email": "john@example.com",
        "phone": "1234567890",
        "isActive": true,
        "roles": ["ROLE_USER"],
        "createdAt": "2024-01-01T10:00:00"
    },
    "timestamp": "2024-01-01T10:00:00"
}
```

#### Error Response (409 Conflict)
```json
{
    "success": false,
    "message": "User with this email already exists",
    "errorCode": "DUPLICATE_RESOURCE",
    "timestamp": "2024-01-01T10:00:00"
}
```

---

### 2. Login User
**POST** `/auth/login`

Authenticate user and receive JWT tokens.

#### Request Body
```json
{
    "email": "john@example.com",
    "password": "SecurePassword123"
}
```

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Login successful",
    "data": {
        "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
        "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
        "tokenType": "Bearer",
        "expiresIn": 86400000,
        "user": {
            "id": 1,
            "firstName": "John",
            "lastName": "Doe",
            "email": "john@example.com",
            "roles": ["ROLE_USER"]
        }
    },
    "timestamp": "2024-01-01T10:00:00"
}
```

#### Error Response (401 Unauthorized)
```json
{
    "success": false,
    "message": "Invalid email or password",
    "errorCode": "BAD_CREDENTIALS",
    "timestamp": "2024-01-01T10:00:00"
}
```

---

### 3. Refresh Token
**POST** `/auth/refresh-token`

Get a new access token using refresh token.

#### Request Header
```
Authorization: Bearer <refresh_token>
```

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Token refreshed successfully",
    "data": {
        "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
        "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
        "tokenType": "Bearer",
        "expiresIn": 86400000
    },
    "timestamp": "2024-01-01T10:00:00"
}
```

---

## Account Endpoints

### 4. Get All User Accounts
**GET** `/accounts`

Retrieve all accounts for authenticated user.

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Accounts retrieved successfully",
    "data": [
        {
            "id": 1,
            "accountNumber": "ACC1234567890",
            "accountType": "SAVINGS",
            "balance": 5000.00,
            "availableBalance": 5000.00,
            "currency": "USD",
            "isActive": true,
            "isPrimary": true,
            "accountStatus": "ACTIVE",
            "createdAt": "2024-01-01T10:00:00"
        }
    ],
    "timestamp": "2024-01-01T10:00:00"
}
```

---

### 5. Create Account
**POST** `/accounts`

Create a new bank account.

#### Request Body
```json
{
    "accountType": "CHECKING",
    "currency": "USD",
    "isPrimary": false
}
```

#### Response (201 Created)
```json
{
    "success": true,
    "message": "Account created successfully",
    "data": {
        "id": 2,
        "accountNumber": "ACC9876543210",
        "accountType": "CHECKING",
        "balance": 0.00,
        "availableBalance": 0.00,
        "currency": "USD",
        "isActive": true,
        "isPrimary": false,
        "accountStatus": "ACTIVE",
        "createdAt": "2024-01-01T11:00:00"
    },
    "timestamp": "2024-01-01T11:00:00"
}
```

---

### 6. Get Account Details
**GET** `/accounts/{accountId}`

Get detailed information about a specific account.

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Account retrieved successfully",
    "data": {
        "id": 1,
        "accountNumber": "ACC1234567890",
        "accountType": "SAVINGS",
        "balance": 5000.00,
        "availableBalance": 5000.00,
        "currency": "USD",
        "isActive": true,
        "isPrimary": true,
        "accountStatus": "ACTIVE",
        "createdAt": "2024-01-01T10:00:00",
        "lastTransactionDate": "2024-01-15T14:30:00"
    },
    "timestamp": "2024-01-01T11:00:00"
}
```

---

### 7. Get Account Balance
**GET** `/accounts/{accountId}/balance`

Get current balance of an account.

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Balance retrieved successfully",
    "data": 5000.00,
    "timestamp": "2024-01-01T11:00:00"
}
```

---

### 8. Deposit Money
**POST** `/accounts/{accountId}/deposit`

Deposit money into an account.

#### Request Body
```json
{
    "amount": 500.00,
    "description": "Salary Deposit",
    "notes": "Monthly salary"
}
```

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Deposit successful",
    "data": {
        "id": 1,
        "accountNumber": "ACC1234567890",
        "accountType": "SAVINGS",
        "balance": 5500.00,
        "availableBalance": 5500.00,
        "currency": "USD",
        "isActive": true,
        "lastTransactionDate": "2024-01-16T10:00:00"
    },
    "timestamp": "2024-01-16T10:00:00"
}
```

---

### 9. Withdraw Money
**POST** `/accounts/{accountId}/withdraw`

Withdraw money from an account.

#### Request Body
```json
{
    "amount": 200.00,
    "description": "ATM Withdrawal",
    "notes": "Cash withdrawal"
}
```

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Withdrawal successful",
    "data": {
        "id": 1,
        "balance": 5300.00,
        "availableBalance": 5300.00,
        "lastTransactionDate": "2024-01-16T11:00:00"
    },
    "timestamp": "2024-01-16T11:00:00"
}
```

#### Error Response (400 Bad Request - Insufficient Funds)
```json
{
    "success": false,
    "message": "Insufficient funds. Available balance: 5300.00",
    "errorCode": "INVALID_OPERATION",
    "timestamp": "2024-01-16T11:00:00"
}
```

---

## Transaction Endpoints

### 10. Transfer Money
**POST** `/transactions/transfer`

Transfer money between accounts.

#### Request Body
```json
{
    "fromAccountId": 1,
    "toAccountId": 3,
    "amount": 1000.00,
    "description": "Payment to Jane",
    "notes": "Personal transfer"
}
```

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Transfer completed successfully",
    "data": {
        "id": 1,
        "transactionId": "TXN1704067200000ABC001",
        "fromAccountId": 1,
        "toAccountId": 3,
        "amount": 1000.00,
        "description": "Payment to Jane",
        "transactionType": "TRANSFER",
        "transactionStatus": "COMPLETED",
        "referenceNumber": "REFABC001DEF",
        "createdAt": "2024-01-16T12:00:00"
    },
    "timestamp": "2024-01-16T12:00:00"
}
```

---

### 11. Get Transaction History
**GET** `/transactions/account/{accountId}`

Retrieve transaction history for an account with pagination.

#### Query Parameters
- `page` (optional, default: 0) - Page number
- `size` (optional, default: 10) - Records per page

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Transaction history retrieved successfully",
    "data": {
        "content": [
            {
                "id": 1,
                "transactionId": "TXN1704067200000ABC001",
                "fromAccountId": 1,
                "toAccountId": 3,
                "amount": 1000.00,
                "transactionType": "TRANSFER",
                "transactionStatus": "COMPLETED",
                "createdAt": "2024-01-16T12:00:00"
            }
        ],
        "pageable": {
            "pageNumber": 0,
            "pageSize": 10,
            "totalElements": 5,
            "totalPages": 1
        }
    },
    "timestamp": "2024-01-16T12:00:00"
}
```

---

### 12. Get Transaction Details
**GET** `/transactions/{transactionId}`

Get details of a specific transaction.

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Transaction retrieved successfully",
    "data": {
        "id": 1,
        "transactionId": "TXN1704067200000ABC001",
        "fromAccountId": 1,
        "toAccountId": 3,
        "amount": 1000.00,
        "description": "Payment to Jane",
        "transactionType": "TRANSFER",
        "transactionStatus": "COMPLETED",
        "referenceNumber": "REFABC001DEF",
        "notes": "Personal transfer",
        "createdAt": "2024-01-16T12:00:00",
        "updatedAt": "2024-01-16T12:00:00"
    },
    "timestamp": "2024-01-16T12:00:00"
}
```

---

## Payment Endpoints

### 13. Create Payment
**POST** `/payments`

Create a payment (immediate or scheduled).

#### Request Body
```json
{
    "accountId": 1,
    "amount": 250.00,
    "payeeName": "Electric Company",
    "payeeAccount": "ELEC-ACC-123",
    "paymentMethod": "BANK_TRANSFER",
    "purpose": "Utility Bill",
    "scheduledDate": null
}
```

#### Response (201 Created)
```json
{
    "success": true,
    "message": "Payment created successfully",
    "data": {
        "id": 1,
        "paymentId": "PAY1704067200000XYZ001",
        "accountId": 1,
        "amount": 250.00,
        "payeeName": "Electric Company",
        "paymentMethod": "BANK_TRANSFER",
        "paymentStatus": "COMPLETED",
        "processedDate": "2024-01-16T12:00:00",
        "createdAt": "2024-01-16T12:00:00"
    },
    "timestamp": "2024-01-16T12:00:00"
}
```

---

### 14. Get Payment History
**GET** `/payments/account/{accountId}`

Retrieve payment history for an account.

#### Query Parameters
- `page` (optional, default: 0) - Page number
- `size` (optional, default: 10) - Records per page

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Payment history retrieved successfully",
    "data": {
        "content": [
            {
                "id": 1,
                "paymentId": "PAY1704067200000XYZ001",
                "amount": 250.00,
                "payeeName": "Electric Company",
                "paymentStatus": "COMPLETED",
                "createdAt": "2024-01-16T12:00:00"
            }
        ],
        "pageable": {
            "pageNumber": 0,
            "pageSize": 10,
            "totalElements": 4,
            "totalPages": 1
        }
    },
    "timestamp": "2024-01-16T12:00:00"
}
```

---

### 15. Get Payment Details
**GET** `/payments/{paymentId}`

Get details of a specific payment.

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Payment retrieved successfully",
    "data": {
        "id": 1,
        "paymentId": "PAY1704067200000XYZ001",
        "accountId": 1,
        "amount": 250.00,
        "payeeName": "Electric Company",
        "payeeAccount": "ELEC-ACC-123",
        "paymentMethod": "BANK_TRANSFER",
        "purpose": "Utility Bill",
        "paymentStatus": "COMPLETED",
        "processedDate": "2024-01-16T12:00:00",
        "createdAt": "2024-01-16T12:00:00"
    },
    "timestamp": "2024-01-16T12:00:00"
}
```

---

### 16. Cancel Payment
**DELETE** `/payments/{paymentId}`

Cancel a pending payment.

#### Response (200 OK)
```json
{
    "success": true,
    "message": "Payment cancelled successfully",
    "data": {
        "id": 4,
        "paymentId": "PAY1704067500000XYZ004",
        "amount": 100.00,
        "payeeName": "Water Company",
        "paymentStatus": "CANCELLED",
        "createdAt": "2024-01-16T12:00:00"
    },
    "timestamp": "2024-01-16T12:00:00"
}
```

---

## Error Codes

| Code | Status | Message | Cause |
|------|--------|---------|-------|
| `RESOURCE_NOT_FOUND` | 404 | Resource not found | Entity doesn't exist |
| `DUPLICATE_RESOURCE` | 409 | Resource already exists | Email/Phone in use |
| `INVALID_OPERATION` | 400 | Invalid operation | Business logic violation |
| `BAD_CREDENTIALS` | 401 | Invalid credentials | Wrong email/password |
| `UNAUTHORIZED_ACCESS` | 403 | Unauthorized access | No permission |
| `VALIDATION_ERROR` | 400 | Validation failed | Invalid input |
| `INTERNAL_SERVER_ERROR` | 500 | Server error | Unexpected error |

---

## Testing API Endpoints

### Using cURL

```bash
# Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john@test.com","phone":"1234567890","password":"Test@123","confirmPassword":"Test@123"}'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@test.com","password":"Test@123"}'

# Get Accounts (requires token)
curl -X GET http://localhost:8080/api/v1/accounts \
  -H "Authorization: Bearer <token>"
```

### Using Swagger UI

Open `http://localhost:8080/api/swagger-ui.html` in your browser to test all endpoints interactively.

---

## Rate Limiting

Currently, rate limiting is not implemented. It's recommended to add rate limiting in production.

## Pagination

For paginated endpoints, use:
- `page` - Page number (0-indexed)
- `size` - Records per page (default: 10)

Example: `GET /transactions/account/1?page=0&size=20`

## Sorting

Sorting can be added by implementing `Sort` parameter.

## API Versioning

Current API version: `v1`
Future versions: `/api/v2`, `/api/v3`, etc.
