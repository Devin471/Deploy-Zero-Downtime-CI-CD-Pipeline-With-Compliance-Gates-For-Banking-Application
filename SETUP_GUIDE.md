# NovaPay Setup Guide

## Prerequisites

Before starting, ensure you have the following installed:

- **Java 21 or higher** - Download from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)
- **PostgreSQL 15+** - Download from [PostgreSQL.org](https://www.postgresql.org/download/)
- **Node.js 18+** - Download from [nodejs.org](https://nodejs.org/)
- **Maven 3.6+** - Download from [maven.apache.org](https://maven.apache.org/)
- **Git** - Download from [git-scm.com](https://git-scm.com/)
- **Docker & Docker Compose** (optional, for containerized setup)

## Step-by-Step Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd "project  1A - Banking application using spring boot"
```

### 2. Database Setup

#### Option A: Using Docker (Recommended)

```bash
# Start PostgreSQL container
docker run --name novapay-postgres \
  -e POSTGRES_DB=novapay_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:15-alpine

# Wait for container to be ready
sleep 10

# Create schema
docker exec novapay-postgres psql -U postgres -d novapay_db -f /docker-entrypoint-initdb.d/01_schema.sql

# Insert sample data
docker exec novapay-postgres psql -U postgres -d novapay_db -f /docker-entrypoint-initdb.d/02_sample_data.sql
```

#### Option B: Manual PostgreSQL Installation

```bash
# Create database
createdb -U postgres novapay_db

# Create schema
psql -U postgres -d novapay_db -f database/01_schema.sql

# Insert sample data
psql -U postgres -d novapay_db -f database/02_sample_data.sql

# Verify connection
psql -U postgres -d novapay_db -c "\dt"
```

### 3. Backend Setup

```bash
# Navigate to backend directory
cd backend/novapay-api

# Update database credentials in src/main/resources/application.yml
# Change:
# spring.datasource.username=postgres
# spring.datasource.password=postgres
# spring.datasource.url=jdbc:postgresql://localhost:5432/novapay_db

# Build the application
./mvnw clean package -DskipTests

# Run the application
./mvnw spring-boot:run

# The backend will start on http://localhost:8080
# Swagger UI: http://localhost:8080/api/swagger-ui.html
```

### 4. Frontend Setup

```bash
# Navigate to frontend directory
cd frontend/novapay-web

# Install dependencies
npm install

# Create .env file
echo "REACT_APP_API_URL=http://localhost:8080/api" > .env

# Start development server
npm start

# The frontend will open at http://localhost:3000
```

## 5. Verify Installation

### Backend Health Check

```bash
curl -X GET http://localhost:8080/api/v1/auth/health
```

### Frontend Loading

- Open http://localhost:3000 in your browser
- You should see the NovaPay login page

### Test Login

Use the demo credentials:
- **Email**: john.doe@novapay.com
- **Password**: Password@123

## Environment Configuration

### Backend - application.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/novapay_db
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate
  jackson:
    default-property-inclusion: non_null

server:
  port: 8080

app:
  jwt:
    secret: your-secret-key-here
    expiration: 86400000
    refresh-expiration: 604800000
```

### Frontend - .env

```env
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_JWT_STORAGE_KEY=novapay_token
```

## Docker Compose Setup (All-in-One)

```bash
# From root directory
docker-compose up --build

# Services will be available at:
# - API: http://localhost:8080
# - Database: localhost:5432
# - Frontend: http://localhost:3000
```

## Troubleshooting

### Issue: Port Already in Use

**Solution**: Kill the process using the port
```bash
# For port 8080
lsof -ti:8080 | xargs kill -9

# For port 5432
lsof -ti:5432 | xargs kill -9

# For port 3000
lsof -ti:3000 | xargs kill -9
```

### Issue: PostgreSQL Connection Failed

**Solution**: 
1. Verify PostgreSQL is running
2. Check credentials in application.yml
3. Ensure database exists:
```bash
psql -U postgres -l | grep novapay_db
```

### Issue: Maven Build Failed

**Solution**:
```bash
# Clean and rebuild
./mvnw clean -DskipTests
./mvnw install -DskipTests
```

### Issue: Node Dependencies Issue

**Solution**:
```bash
# Clear npm cache
npm cache clean --force

# Reinstall dependencies
rm -rf node_modules package-lock.json
npm install --legacy-peer-deps
```

### Issue: JWT Token Expired

**Solution**: Clear localStorage and login again
```javascript
localStorage.clear();
// or in browser console
localStorage.removeItem('accessToken');
localStorage.removeItem('refreshToken');
```

## Development Workflow

### Making Changes to Backend

1. Edit Java files in `backend/novapay-api/src/`
2. The application will auto-reload (if using Spring Boot DevTools)
3. Or rebuild: `./mvnw clean package`

### Making Changes to Frontend

1. Edit React files in `frontend/novapay-web/src/`
2. Frontend auto-reloads on save
3. Check console for any errors

### Database Migrations

1. Update schema in `database/01_schema.sql`
2. Drop and recreate database:
```bash
dropdb novapay_db
createdb novapay_db
psql -U postgres -d novapay_db -f database/01_schema.sql
```

## Security Considerations

1. **Change JWT Secret**: Update `app.jwt.secret` in production
2. **Database Credentials**: Use environment variables in production
3. **CORS Configuration**: Update allowed origins in `SecurityConfig.java`
4. **HTTPS**: Enable HTTPS in production

## Performance Tuning

### Backend
- Increase Java heap: `export JAVA_OPTS=-Xmx1024m`
- Enable connection pooling in application.yml
- Add database indexes (already included in schema)

### Frontend
- Build for production: `npm run build`
- Use CDN for static assets
- Enable gzip compression

## Next Steps

1. Review API documentation: [API.md](./docs/API.md)
2. Check system architecture: [ARCHITECTURE.md](./docs/ARCHITECTURE.md)
3. Read development guidelines: [DEVELOPMENT.md](./docs/DEVELOPMENT.md)
4. Deploy to production: [DEPLOYMENT.md](./docs/DEPLOYMENT.md)

## Support

If you encounter issues:
1. Check the [README.md](./README.md) troubleshooting section
2. Review application logs
3. Check database logs
4. Open an issue on GitHub

## Quick Commands Reference

```bash
# Backend
cd backend/novapay-api
./mvnw clean package           # Build
./mvnw spring-boot:run          # Run
./mvnw test                     # Test

# Frontend
cd frontend/novapay-web
npm install                     # Install
npm start                       # Development
npm run build                   # Production build
npm test                        # Test

# Database
psql -U postgres -d novapay_db  # Connect to database
psql -U postgres -l             # List databases
\dt                             # List tables (in psql)

# Docker
docker-compose up --build       # Start services
docker-compose down             # Stop services
docker-compose logs -f          # View logs
```
