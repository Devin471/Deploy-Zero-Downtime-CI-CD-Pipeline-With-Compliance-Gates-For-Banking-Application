# NovaPay System Architecture

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Client Tier (React)                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────────┐   │
│  │ Login Page   │  │ Dashboard    │  │ Account Management       │   │
│  └──────────────┘  └──────────────┘  └──────────────────────────┘   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────────┐   │
│  │ Register     │  │ Transactions │  │ Payments & Transfers     │   │
│  └──────────────┘  └──────────────┘  └──────────────────────────┘   │
└──────────────────────────────────────────────────────────────────────┘
                                 │
                          Axios HTTP Client
                                 │
┌──────────────────────────────────────────────────────────────────────┐
│                    API Gateway & Security                             │
│                   (JWT Authentication, CORS)                          │
└──────────────────────────────────────────────────────────────────────┘
                                 │
┌──────────────────────────────────────────────────────────────────────┐
│                    Spring Boot REST API Tier                          │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │                      Controllers                             │   │
│  │  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐   │   │
│  │  │ Auth        │ │ Account     │ │ Transaction/Payment │   │   │
│  │  │ Controller  │ │ Controller  │ │ Controllers         │   │   │
│  │  └─────────────┘ └─────────────┘ └─────────────────────┘   │   │
│  └──────────────────────────────────────────────────────────────┘   │
│                                 │                                     │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │                      Services Layer                          │   │
│  │  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐   │   │
│  │  │ User        │ │ Account     │ │ Transaction/Payment │   │   │
│  │  │ Service     │ │ Service     │ │ Services            │   │   │
│  │  └─────────────┘ └─────────────┘ └─────────────────────┘   │   │
│  └──────────────────────────────────────────────────────────────┘   │
│                                 │                                     │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │                   Repository Layer (JPA)                    │   │
│  │  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐   │   │
│  │  │ User        │ │ Account     │ │ Transaction/Payment │   │   │
│  │  │ Repository  │ │ Repository  │ │ Repositories        │   │   │
│  │  └─────────────┘ └─────────────┘ └─────────────────────┘   │   │
│  └──────────────────────────────────────────────────────────────┘   │
└──────────────────────────────────────────────────────────────────────┘
                                 │
┌──────────────────────────────────────────────────────────────────────┐
│                      Database Tier (PostgreSQL)                       │
│  ┌──────────┐ ┌──────────┐ ┌──────────────┐ ┌──────────────┐        │
│  │ Users    │ │ Accounts │ │ Transactions │ │ Payments     │        │
│  └──────────┘ └──────────┘ └──────────────┘ └──────────────┘        │
│  ┌──────────┐ ┌────────────────────────────────────────────┐        │
│  │ Roles    │ │ Audit Logs                                 │        │
│  └──────────┘ └────────────────────────────────────────────┘        │
└──────────────────────────────────────────────────────────────────────┘
```

## Component Architecture

### 1. Frontend Layer (React 18)

#### Structure
```
src/
├── api/
│   ├── client.js          # Axios configuration & interceptors
│   └── index.js           # API service methods
├── pages/
│   ├── LoginPage.js       # User login
│   ├── RegisterPage.js    # User registration
│   ├── DashboardPage.js   # Main dashboard
│   ├── AccountsPage.js    # Manage accounts
│   ├── TransferPage.js    # Money transfer
│   └── TransactionHistoryPage.js  # Transaction history
├── components/
│   ├── ProtectedRoute.js  # Route protection
│   └── TopNavigation.js   # Navigation bar
├── context/
│   └── AuthContext.js     # Authentication context
├── hooks/
│   └── (custom hooks)
├── utils/
│   └── (utility functions)
└── App.js                 # Root component
```

#### Key Features
- React Router v6 for routing
- Ant Design for UI components
- Axios for HTTP requests
- Context API for state management
- JWT token management
- Protected routes

### 2. Backend Layer (Spring Boot 3)

#### Architecture Pattern: MVC with Layered Architecture

```
Controller Layer
      ↓
Service Layer
      ↓
Repository Layer
      ↓
Entity/Database
```

#### Structure
```
src/main/java/com/novapay/
├── controller/
│   ├── AuthenticationController.js
│   ├── AccountController.js
│   ├── TransactionController.js
│   └── PaymentController.js
├── service/
│   ├── AuthenticationService.java
│   ├── UserService.java
│   ├── AccountService.java
│   ├── TransactionService.java
│   └── PaymentService.java
├── repository/
│   ├── UserRepository.java
│   ├── AccountRepository.java
│   ├── TransactionRepository.java
│   └── PaymentRepository.java
├── entity/
│   ├── User.java
│   ├── Account.java
│   ├── Transaction.java
│   └── Payment.java
├── dto/
│   ├── LoginDto.java
│   ├── UserDto.java
│   ├── AccountDto.java
│   ├── TransactionDto.java
│   ├── PaymentDto.java
│   └── ApiResponseDto.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   ├── InvalidOperationException.java
│   └── GlobalExceptionHandler.java
└── config/
    └── SecurityConfig.java
```

### 3. Database Layer (PostgreSQL)

#### Entity-Relationship Diagram

```
┌─────────────────┐
│     Users       │
├─────────────────┤
│ id (PK)         │
│ firstName       │
│ lastName        │
│ email (UNIQUE)  │
│ password        │
│ is_active       │
└─────────────────┘
        │ 1:M
        │
        ├────→ ┌──────────────────┐
        │      │  Accounts        │
        │      ├──────────────────┤
        │      │ id (PK)          │
        │      │ user_id (FK)     │
        │      │ accountNumber    │
        │      │ accountType      │
        │      │ balance          │
        │      │ is_active        │
        │      └──────────────────┘
        │            │ 1:M
        │            │
        │            ├────→ ┌────────────────────┐
        │            │      │ Transactions       │
        │            │      ├────────────────────┤
        │            │      │ id (PK)            │
        │            │      │ from_account_id    │
        │            │      │ to_account_id      │
        │            │      │ amount             │
        │            │      │ transaction_type   │
        │            │      │ status             │
        │            │      └────────────────────┘
        │            │
        │            └────→ ┌────────────────────┐
        │                   │ Payments           │
        │                   ├────────────────────┤
        │                   │ id (PK)            │
        │                   │ account_id (FK)    │
        │                   │ amount             │
        │                   │ payment_method     │
        │                   │ payment_status     │
        │                   └────────────────────┘
        │
        └────→ ┌──────────────────┐
               │  User Roles      │
               ├──────────────────┤
               │ user_id (FK)     │
               │ role             │
               └──────────────────┘
```

## Request-Response Flow

### Example: Transfer Money

1. **Frontend** → sends transfer request with JWT token
2. **Security Filter** → validates JWT token
3. **Controller** → receives request, validates input
4. **Service** → implements business logic
   - Validates accounts exist
   - Checks balance
   - Creates transaction
   - Updates account balances
5. **Repository** → persists data to database
6. **Response** → returns success/error with transaction details
7. **Frontend** → displays result to user

## Security Architecture

### Authentication Flow

```
1. User Login (email, password)
         ↓
2. Spring Security validates credentials against database
         ↓
3. JwtTokenProvider generates JWT tokens
   - Access Token (24 hours)
   - Refresh Token (7 days)
         ↓
4. Frontend stores tokens in localStorage
         ↓
5. For each request, JwtAuthenticationFilter:
   - Extracts token from header
   - Validates token
   - Loads user details
   - Sets security context
         ↓
6. Controller receives authenticated request
         ↓
7. Service processes business logic with user context
```

### Authorization Flow

```
1. Request includes JWT token
         ↓
2. JwtAuthenticationFilter validates token
         ↓
3. SecurityConfig defines access rules:
   - Anonymous: /auth/register, /auth/login
   - ROLE_USER: /accounts, /transactions
   - ROLE_ADMIN: /admin/**
         ↓
4. If user has required role → Allow
   If user lacks role → Return 403 Forbidden
```

## Technology Decisions

### Why Java 21?
- Latest LTS version (as of 2024)
- Better performance
- Enhanced security features
- Modern language features (records, sealed classes, etc.)

### Why Spring Boot 3?
- Native compilation with GraalVM
- Improved performance
- Latest Spring ecosystem integration
- Virtual threads support (preview)

### Why PostgreSQL?
- ACID compliance
- Complex query support
- Scalability
- Strong data integrity
- Advanced indexing

### Why React?
- Component-based architecture
- Virtual DOM performance
- Large ecosystem
- Unidirectional data flow
- Easy state management

## Design Patterns Used

### 1. MVC Pattern
- Controllers handle HTTP requests
- Services contain business logic
- Repositories handle data access

### 2. DTO Pattern
- Separate API contracts from entities
- Flexible response formatting
- Hide internal structure

### 3. Repository Pattern
- Abstraction over data access
- Easy to test with mocks
- Switch databases without changing code

### 4. Service Layer Pattern
- Centralized business logic
- Reusable across endpoints
- Consistent error handling

### 5. Factory Pattern
- JWT token creation
- Account number generation

### 6. Singleton Pattern
- Spring beans (default)
- Security components

## Error Handling Strategy

```
Exception occurs
      ↓
Specific Exception Handlers (ResourceNotFoundException, etc.)
      ↓
Global Exception Handler (GlobalExceptionHandler)
      ↓
Format standardized error response
      ↓
Return appropriate HTTP status
      ↓
Frontend displays user-friendly message
```

## Performance Considerations

### Database
- Indexes on frequently queried columns
- Connection pooling
- Query optimization

### Backend
- Service layer caching (can be added)
- Pagination for large result sets
- Lazy loading of relationships

### Frontend
- Code splitting
- Lazy loading of pages
- Memoization of components

## Scalability

### Horizontal Scaling
- Stateless REST API
- Load balancer can distribute requests
- Database as single point of write (with replication)

### Vertical Scaling
- Increase Java heap size
- Database connection pool optimization
- Caching strategies

## Monitoring & Logging

### Current Implementation
- SLF4J for logging
- Log levels: INFO, DEBUG, ERROR

### Production Recommendations
- ELK Stack (Elasticsearch, Logstash, Kibana)
- Prometheus for metrics
- Grafana for dashboards
- Application Performance Monitoring (APM)

## Deployment Architecture

### Docker
- Frontend: Node.js container
- Backend: Java container
- Database: PostgreSQL container
- Orchestration: Docker Compose

### Kubernetes (Future)
- Separate pods for each service
- Service for internal communication
- Ingress for external access
- ConfigMaps for configuration
- Secrets for sensitive data

## Future Enhancements

1. **Microservices Architecture**
   - Separate Auth, Account, Transaction services
   - Message queue (RabbitMQ/Kafka)

2. **Caching**
   - Redis for session management
   - Cache frequently accessed data

3. **Real-time Features**
   - WebSocket for live notifications
   - Server-sent events (SSE)

4. **Analytics**
   - User behavior tracking
   - Transaction analytics
   - Fraud detection

5. **Mobile App**
   - React Native mobile application
   - Push notifications

6. **Internationalization**
   - Multi-language support
   - Multi-currency support

## Development Workflow

### Local Development
1. Clone repository
2. Setup database
3. Run backend and frontend separately
4. Changes auto-reload

### Testing
1. Unit tests for services
2. Integration tests for controllers
3. E2E tests for critical flows

### Deployment
1. Build Docker images
2. Push to registry
3. Deploy to Kubernetes/VM
4. Verify with smoke tests
