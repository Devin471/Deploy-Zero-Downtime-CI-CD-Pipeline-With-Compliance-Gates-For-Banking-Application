# NovaPay Digital Bank - Modern Banking Web Application

<div align="center">

💳 **NovaPay Digital Bank** 💳

A full-stack banking application built with Spring Boot 3, React.js, and PostgreSQL.

[Features](#features) • [Tech Stack](#tech-stack) • [Quick Start](#quick-start) • [Documentation](#documentation) • [API](#api) • [Contributing](#contributing)

</div>

---

## 🎯 Overview

NovaPay Digital Bank is a modern, full-stack banking application designed for portfolio projects and DevOps integration. It provides a complete banking system with user authentication, account management, transaction processing, and payment operations.

## ✨ Features

### User Management
- ✅ User Registration and Login
- ✅ JWT Authentication with token refresh
- ✅ Role-based access control (Admin/User)
- ✅ Secure password encryption with BCrypt
- ✅ User profile management

### Account Management
- ✅ Create multiple bank accounts
- ✅ View account details
- ✅ Check account balance
- ✅ Set primary account
- ✅ Support for multiple account types (Savings, Checking, Business)

### Transaction Processing
- ✅ Deposit money
- ✅ Withdraw money
- ✅ Transfer money between accounts
- ✅ Transaction history with pagination
- ✅ Transaction status tracking

### Payment Operations
- ✅ Create payments (immediate or scheduled)
- ✅ Cancel pending payments
- ✅ Payment history
- ✅ Payment status tracking

### Security & Quality
- ✅ Global exception handling
- ✅ Input validation
- ✅ JWT-based security
- ✅ CORS configuration
- ✅ Swagger/OpenAPI documentation
- ✅ Clean architecture (Controller-Service-Repository pattern)

## 🛠️ Tech Stack

### Backend
- **Java 21** - Latest Java version
- **Spring Boot 3.2.0** - Modern Spring framework
- **Spring Security 6** - Authentication & Authorization
- **Spring Data JPA** - Database access
- **PostgreSQL 15** - Relational database
- **JWT (jjwt)** - Token-based authentication
- **ModelMapper** - DTO conversion
- **Lombok** - Reduce boilerplate code
- **Springdoc OpenAPI** - Swagger documentation

### Frontend
- **React 18** - UI framework
- **React Router v6** - Client-side routing
- **Axios** - HTTP client
- **Ant Design** - UI component library
- **Recharts** - Data visualization

### DevOps & Deployment
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration
- **Maven** - Build tool

## 🚀 Quick Start

### Prerequisites
- Java 21 or higher
- Node.js 18+ (for frontend)
- PostgreSQL 15+ (or use Docker)
- Maven 3.6+
- Git

### Option 1: Docker Compose (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd "project  1A - Banking application using spring boot"

# Build and start services
docker-compose up --build

# Database will be initialized automatically
# API will be available at http://localhost:8080/api
# Swagger UI at http://localhost:8080/api/swagger-ui.html
```

### Option 2: Local Development

#### Setup Backend

```bash
# Navigate to backend directory
cd backend/novapay-api

# Create database
createdb novapay_db

# Run migrations
psql -U postgres -d novapay_db < ../../database/01_schema.sql
psql -U postgres -d novapay_db < ../../database/02_sample_data.sql

# Build backend
./mvnw clean package -DskipTests

# Run backend
./mvnw spring-boot:run
```

#### Setup Frontend

```bash
# Navigate to frontend directory
cd frontend/novapay-web

# Install dependencies
npm install

# Start development server
npm start

# Application available at http://localhost:3000
```

## 📚 Documentation

- [SETUP_GUIDE.md](./SETUP_GUIDE.md) - Detailed setup instructions
- [API.md](./docs/API.md) - Complete API documentation
- [ARCHITECTURE.md](./docs/ARCHITECTURE.md) - System architecture
- [DEVELOPMENT.md](./docs/DEVELOPMENT.md) - Development guidelines

## 🔌 API Endpoints

### Authentication
- `POST /api/v1/auth/register` - Register new user
- `POST /api/v1/auth/login` - Login user
- `POST /api/v1/auth/refresh-token` - Refresh JWT token

### Accounts
- `GET /api/v1/accounts` - Get all user accounts
- `GET /api/v1/accounts/{id}` - Get account details
- `POST /api/v1/accounts` - Create new account
- `GET /api/v1/accounts/{id}/balance` - Get account balance
- `POST /api/v1/accounts/{id}/deposit` - Deposit money
- `POST /api/v1/accounts/{id}/withdraw` - Withdraw money

### Transactions
- `POST /api/v1/transactions/transfer` - Transfer money
- `GET /api/v1/transactions/account/{accountId}` - Get transaction history
- `GET /api/v1/transactions/{id}` - Get transaction details

### Payments
- `POST /api/v1/payments` - Create payment
- `GET /api/v1/payments/account/{accountId}` - Get payment history
- `GET /api/v1/payments/{id}` - Get payment details
- `DELETE /api/v1/payments/{id}` - Cancel payment

## 📊 Database Schema

### Tables
- **users** - User accounts
- **accounts** - Bank accounts
- **transactions** - Financial transactions
- **payments** - Payment records
- **user_roles** - User role assignments
- **audit_logs** - Activity audit logs

See [database/01_schema.sql](./database/01_schema.sql) for complete schema.

## 🔐 Security

### Features
- JWT-based authentication
- BCrypt password hashing
- Role-based access control (RBAC)
- CORS configuration
- Input validation
- Global exception handling
- Secure password reset mechanism

### Environment Variables

Create `.env` file:
```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/novapay_db
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
APP_JWT_SECRET=your-secret-key-here
APP_JWT_EXPIRATION=86400000
```

## 👥 Demo Credentials

```
Email: john.doe@novapay.com
Password: Password@123
```

## 📱 Project Structure

```
project  1A - Banking application using spring boot/
├── backend/
│   └── novapay-api/           # Spring Boot backend
│       ├── src/main/java/com/novapay/
│       │   ├── controller/     # REST controllers
│       │   ├── service/        # Business logic
│       │   ├── entity/         # JPA entities
│       │   ├── repository/     # Data access layer
│       │   ├── dto/            # Data transfer objects
│       │   ├── security/       # Security configuration
│       │   ├── exception/      # Exception handling
│       │   └── config/         # Configuration classes
│       ├── pom.xml             # Maven dependencies
│       └── Dockerfile
├── frontend/
│   └── novapay-web/            # React frontend
│       ├── src/
│       │   ├── api/            # API services
│       │   ├── pages/          # React pages
│       │   ├── components/     # Reusable components
│       │   ├── context/        # Context API
│       │   └── utils/          # Utilities
│       └── package.json
├── database/
│   ├── 01_schema.sql           # Database schema
│   └── 02_sample_data.sql      # Sample data
├── docker-compose.yml          # Docker composition
└── README.md                   # This file
```

## 🧪 Testing

### Run Backend Tests
```bash
cd backend/novapay-api
./mvnw test
```

### Run Frontend Tests
```bash
cd frontend/novapay-web
npm test
```

## 📈 API Response Format

All API responses follow a standard format:

```json
{
    "success": true,
    "message": "Operation successful",
    "data": {
        // Response data
    },
    "errorCode": null,
    "timestamp": "2024-01-01T10:00:00"
}
```

## 🐛 Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running
- Check database credentials in `application.yml`
- Verify database exists: `psql -l`

### Port Already in Use
- Change ports in `application.yml` (backend) or `.env` (frontend)
- Kill process: `lsof -ti:8080 | xargs kill -9`

### Frontend Build Issues
- Clear node_modules: `rm -rf node_modules && npm install`
- Clear npm cache: `npm cache clean --force`

## 📦 Deployment

### Docker Deployment
```bash
docker-compose -f docker-compose.yml up -d
```

### Kubernetes Deployment
See [DEPLOYMENT.md](./docs/DEPLOYMENT.md)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open Pull Request

## 📝 License

This project is licensed under the MIT License - see [LICENSE](./LICENSE) file.

## 👨‍💻 Author

**NovaPay Development Team**

## 📧 Support

For support, email support@novapay.com or open an issue in the repository.

## 🙏 Acknowledgments

- Spring Boot community
- React community
- PostgreSQL
- All contributors

---

<div align="center">

**Built with ❤️ by NovaPay Development Team**

[⬆ Back to top](#novapay-digital-bank---modern-banking-web-application)

</div>
