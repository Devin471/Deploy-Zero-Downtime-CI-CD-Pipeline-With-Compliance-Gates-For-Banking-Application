# NovaPay Quick Reference Guide

## 🚀 Quick Start

### Option 1: Docker (Easiest - 2 minutes)
```bash
cd "project  1A - Banking application using spring boot"
docker-compose up --build
```

### Option 2: Local Development
```bash
# Backend
cd backend/novapay-api
./mvnw spring-boot:run

# Frontend (in another terminal)
cd frontend/novapay-web
npm install
npm start
```

## 📱 Access Points

| Service | URL | Purpose |
|---------|-----|---------|
| Frontend | http://localhost:3000 | Web Application |
| API | http://localhost:8080/api | REST API |
| Swagger UI | http://localhost:8080/api/swagger-ui.html | API Documentation |
| PostgreSQL | localhost:5432 | Database |

## 🔐 Demo Credentials

```
Email: john.doe@novapay.com
Password: Password@123
```

## 📝 API Quick Examples

### Register User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "phone": "1234567890",
    "password": "SecurePass123",
    "confirmPassword": "SecurePass123"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "SecurePass123"
  }'
```

### Get Accounts (Replace TOKEN with actual token)
```bash
curl -X GET http://localhost:8080/api/v1/accounts \
  -H "Authorization: Bearer TOKEN"
```

### Transfer Money
```bash
curl -X POST http://localhost:8080/api/v1/transactions/transfer \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccountId": 1,
    "toAccountId": 2,
    "amount": 500.00,
    "description": "Payment to Jane"
  }'
```

### Create Payment
```bash
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": 1,
    "amount": 250.00,
    "payeeName": "Electric Company",
    "paymentMethod": "BANK_TRANSFER",
    "purpose": "Utility Bill"
  }'
```

## 🛠️ Useful Commands

### Docker
```bash
# Start services
docker-compose up -d

# Stop services
docker-compose down

# View logs
docker-compose logs -f

# Rebuild images
docker-compose build --no-cache

# Stop and remove volumes
docker-compose down -v
```

### Backend
```bash
# Build
./mvnw clean package -DskipTests

# Run tests
./mvnw test

# Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# Check dependencies
./mvnw dependency:tree
```

### Frontend
```bash
# Install dependencies
npm install

# Start dev server
npm start

# Build for production
npm run build

# Run tests
npm test

# Lint code
npm run lint

# Clear cache
npm cache clean --force
```

### Database
```bash
# Connect to database
psql -U postgres -d novapay_db

# List databases
psql -U postgres -l

# Backup database
pg_dump -U postgres novapay_db > backup.sql

# Restore database
psql -U postgres novapay_db < backup.sql

# Check tables
psql -U postgres -d novapay_db -c "\dt"

# Check indexes
psql -U postgres -d novapay_db -c "\di"
```

## 📊 Database Schema Quick Reference

### Users Table
- `id` - Primary Key
- `email` - Unique email
- `phone` - Unique phone
- `password` - BCrypt hashed
- `is_active` - Account status
- `created_at` - Creation timestamp

### Accounts Table
- `id` - Primary Key
- `user_id` - Foreign Key to Users
- `account_number` - Unique account number
- `balance` - Current balance
- `account_type` - SAVINGS/CHECKING/BUSINESS
- `is_primary` - Primary account flag

### Transactions Table
- `id` - Primary Key
- `from_account_id` - Source account
- `to_account_id` - Destination account (nullable)
- `amount` - Transaction amount
- `transaction_type` - DEPOSIT/WITHDRAWAL/TRANSFER/PAYMENT
- `transaction_status` - COMPLETED/PENDING/FAILED/CANCELLED

### Payments Table
- `id` - Primary Key
- `account_id` - Foreign Key to Accounts
- `amount` - Payment amount
- `payment_status` - PENDING/COMPLETED/FAILED/CANCELLED
- `scheduled_date` - Scheduled payment date (nullable)

## 🔑 API Endpoints Summary

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/auth/register` | Register new user |
| POST | `/auth/login` | Login user |
| POST | `/auth/refresh-token` | Refresh JWT token |
| GET | `/accounts` | Get all accounts |
| POST | `/accounts` | Create account |
| GET | `/accounts/{id}` | Get account details |
| GET | `/accounts/{id}/balance` | Get account balance |
| POST | `/accounts/{id}/deposit` | Deposit money |
| POST | `/accounts/{id}/withdraw` | Withdraw money |
| POST | `/transactions/transfer` | Transfer money |
| GET | `/transactions/account/{id}` | Get transaction history |
| GET | `/transactions/{id}` | Get transaction details |
| POST | `/payments` | Create payment |
| GET | `/payments/account/{id}` | Get payment history |
| GET | `/payments/{id}` | Get payment details |
| DELETE | `/payments/{id}` | Cancel payment |

## 🐛 Common Issues & Solutions

### "Port already in use"
```bash
# Find and kill process on port
lsof -ti:8080 | xargs kill -9  # Port 8080
lsof -ti:5432 | xargs kill -9  # Port 5432
lsof -ti:3000 | xargs kill -9  # Port 3000
```

### "Database connection refused"
```bash
# Check PostgreSQL is running
psql -U postgres -c "SELECT 1"

# Docker: Check container
docker ps | grep postgres
docker logs novapay-postgres
```

### "npm install fails"
```bash
# Clear cache and reinstall
rm -rf node_modules package-lock.json
npm cache clean --force
npm install --legacy-peer-deps
```

### "JWT token expired"
```javascript
// In browser console
localStorage.clear()
// Then login again
```

### "Application won't start"
```bash
# Check logs
docker-compose logs novapay-api

# Or for local run
./mvnw spring-boot:run -e
```

## 📚 Documentation Files

- `README.md` - Project overview
- `SETUP_GUIDE.md` - Detailed setup
- `docs/API.md` - API documentation
- `docs/ARCHITECTURE.md` - System architecture
- `docs/DEVELOPMENT.md` - Development guidelines

## 🔧 Configuration Files

### Backend
- `application.yml` - Spring Boot configuration
- `pom.xml` - Maven dependencies

### Frontend
- `package.json` - NPM dependencies
- `.env` - Environment variables

### Database
- `database/01_schema.sql` - Schema
- `database/02_sample_data.sql` - Sample data

## 💻 Development Tips

1. **Frontend changes auto-reload** - Just save file
2. **Backend auto-reload** - If using DevTools (included)
3. **Database changes** - Update schema file and recreate DB
4. **API testing** - Use Swagger UI at `/api/swagger-ui.html`
5. **Token debugging** - Check localStorage in browser DevTools

## 📈 Performance Tips

- Use pagination for large result sets
- Add database indexes for frequently queried fields
- Enable gzip compression in production
- Use CDN for static frontend assets
- Implement caching for read-heavy operations

## 🔐 Security Checklist

- [ ] Change JWT secret in production
- [ ] Use HTTPS/TLS
- [ ] Set strong database passwords
- [ ] Enable CORS only for trusted origins
- [ ] Implement rate limiting
- [ ] Add request validation
- [ ] Keep dependencies updated
- [ ] Use environment variables for secrets

## 📞 Support

- Check logs: `docker-compose logs -f`
- Review API docs: `http://localhost:8080/api/swagger-ui.html`
- Check README: `README.md`
- Review Setup Guide: `SETUP_GUIDE.md`

## 🎯 Next Steps

1. ✅ Start with Docker Compose
2. ✅ Login with demo credentials
3. ✅ Explore dashboard
4. ✅ Create an account
5. ✅ Make a transfer
6. ✅ Check transaction history
7. ✅ Create a payment
8. ✅ Read API documentation
9. ✅ Review source code
10. ✅ Deploy to production

---

**Happy Banking! 💳**
