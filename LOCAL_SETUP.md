# Local Setup Guide - NovaPay Banking Application (Without Docker)

This guide walks you through running the NovaPay Banking Application locally on your machine without Docker.

## Prerequisites

Before starting, ensure you have the following installed:

### 1. Java Development Kit (JDK)
- **Version:** Java 21 or higher
- **Download:** [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)
- **Verify:** Open terminal and run:
  ```bash
  java -version
  ```

### 2. PostgreSQL Database
- **Version:** PostgreSQL 15 or higher
- **Download:** [PostgreSQL.org](https://www.postgresql.org/download/)
- **During Installation:**
  - Create a superuser with username: `postgres`
  - Set password: `postgres` (or change it in application.yml later)
  - Remember the port (default: 5432)
- **Verify:** Open terminal and run:
  ```bash
  psql --version
  ```

### 3. Node.js & npm
- **Version:** Node.js 18+ (includes npm)
- **Download:** [nodejs.org](https://nodejs.org/)
- **Verify:** Open terminal and run:
  ```bash
  node --version
  npm --version
  ```

### 4. Maven
- **Version:** Maven 3.6+
- **Download:** [maven.apache.org](https://maven.apache.org/)
- **Verify:** Open terminal and run:
  ```bash
  mvn --version
  ```

---

## Step 1: Database Setup

### Create Database and Schema

Open PowerShell or Command Prompt and run:

```bash
# Connect to PostgreSQL
psql -U postgres

# Inside psql, create the database
CREATE DATABASE novapay_db;

# Connect to the new database
\c novapay_db

# Exit psql
\q
```

### Load Database Schema

From the project root directory:

```bash
# Load schema
psql -U postgres -d novapay_db -f database/01_schema.sql

# Load sample data
psql -U postgres -d novapay_db -f database/02_sample_data.sql

# Verify tables were created
psql -U postgres -d novapay_db -c "\dt"
```

Expected output should show tables like: `accounts`, `transactions`, `users`, `user_roles`, etc.

### Verify Database Connection

```bash
psql -U postgres -d novapay_db -c "SELECT COUNT(*) FROM users;"
```

---

## Step 2: Backend Setup

### Navigate to Backend Directory

```bash
cd backend/novapay-api
```

### Configure Database Connection (Optional)

If you used different PostgreSQL credentials, update [application.yml](backend/novapay-api/src/main/resources/application.yml):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/novapay_db
    username: postgres      # Change if needed
    password: postgres      # Change if needed
```

### Build the Application

```bash
# For Windows:
mvnw.cmd clean package -DskipTests

# For Mac/Linux:
./mvnw clean package -DskipTests
```

This may take 2-5 minutes on first run (downloading dependencies).

### Run the Backend Server

```bash
# For Windows:
mvnw.cmd spring-boot:run

# For Mac/Linux:
./mvnw spring-boot:run
```

**Expected Output:**
```
Started NovapayApiApplication in X.XXX seconds (JVM running for X.XXX)
Tomcat started on port(s): 8080 (http)
```

### Verify Backend is Running

Open your browser and navigate to:
- **API Documentation:** http://localhost:8080/api/swagger-ui.html
- **API Endpoint:** http://localhost:8080/api/health (if available)

Keep this terminal running. Open a new terminal for the next steps.

---

## Step 3: Frontend Setup

### Navigate to Frontend Directory

From the project root:

```bash
cd frontend/novapay-web
```

### Install Dependencies

```bash
npm install
```

This will install all required packages (may take 1-3 minutes).

### Configure API URL

Create a `.env` file in the `frontend/novapay-web` directory:

```bash
# Create .env file (Windows PowerShell)
"REACT_APP_API_URL=http://localhost:8080/api" | Out-File .env -Encoding UTF8

# Or manually create the file with this content:
# REACT_APP_API_URL=http://localhost:8080/api
```

### Start the Development Server

```bash
npm start
```

**Expected Output:**
```
On Your Network:  http://192.168.X.X:3000
Local:            http://localhost:3000
```

The browser should automatically open to http://localhost:3000.

---

## Step 4: Access the Application

Once both backend and frontend are running:

1. **Frontend:** http://localhost:3000
2. **Backend API Docs:** http://localhost:8080/api/swagger-ui.html
3. **Verify API Connection:** The frontend should communicate with the backend

### Test Login

Use any account from the sample data. Check [database/02_sample_data.sql](database/02_sample_data.sql) for sample credentials.

---

## Directory Structure Reference

```
project/
├── backend/novapay-api/           # Spring Boot Backend (Java)
│   ├── src/
│   ├── pom.xml                    # Maven dependencies
│   └── mvnw                       # Maven wrapper
├── frontend/novapay-web/          # React Frontend
│   ├── src/
│   ├── package.json               # npm dependencies
│   └── .env                       # API configuration
└── database/
    ├── 01_schema.sql              # Database schema
    └── 02_sample_data.sql         # Sample data
```

---

## Running Both Services Simultaneously

You need **two terminal windows/tabs**:

**Terminal 1 - Backend:**
```bash
cd backend/novapay-api
./mvnw spring-boot:run
```

**Terminal 2 - Frontend:**
```bash
cd frontend/novapay-web
npm start
```

---

## Stopping the Application

- **Backend:** Press `Ctrl+C` in the terminal running the backend
- **Frontend:** Press `Ctrl+C` in the terminal running the frontend
- **Stop PostgreSQL:** 
  - **Windows:** Use Services app or pgAdmin
  - **Mac:** `brew services stop postgresql`
  - **Linux:** `sudo systemctl stop postgresql`

---

## Troubleshooting

### Issue: "psql: command not found"
**Solution:** PostgreSQL is not in your PATH
- Windows: Add PostgreSQL bin folder to PATH (usually `C:\Program Files\PostgreSQL\15\bin`)
- Mac/Linux: Reinstall PostgreSQL or add to PATH

### Issue: "Connection refused: localhost:5432"
**Solution:** PostgreSQL is not running
- Windows: Start PostgreSQL from Services app
- Mac: Run `brew services start postgresql`
- Linux: Run `sudo systemctl start postgresql`

### Issue: Backend fails to start - "Database error"
**Solution:** Database doesn't exist or credentials are wrong
- Verify database exists: `psql -U postgres -l`
- Verify credentials in [application.yml](backend/novapay-api/src/main/resources/application.yml)
- Check PostgreSQL is running

### Issue: Frontend shows "API Connection Error"
**Solution:** Backend is not running or .env file is wrong
- Verify backend is running at http://localhost:8080/api/swagger-ui.html
- Check `.env` file has correct `REACT_APP_API_URL=http://localhost:8080/api`
- Restart frontend after changing .env: `npm start`

### Issue: "Port 8080 already in use"
**Solution:** Another service is using the port
```bash
# Windows: Find and kill process
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Mac/Linux:
lsof -i :8080
kill -9 <PID>
```

### Issue: "Port 3000 already in use"
**Solution:** Another service is using the port
```bash
# Windows: Find and kill process
netstat -ano | findstr :3000
taskkill /PID <PID> /F

# Mac/Linux:
lsof -i :3000
kill -9 <PID>
```

### Issue: npm install fails
**Solution:** Clear cache and reinstall
```bash
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
```

### Issue: Maven build fails
**Solution:** Clean and rebuild
```bash
cd backend/novapay-api
./mvnw clean
./mvnw package -DskipTests
```

---

## Development Tips

### View Database with pgAdmin or Command Line
```bash
# Connect to database
psql -U postgres -d novapay_db

# List all tables
\dt

# View specific table
SELECT * FROM users;

# Exit
\q
```

### Backend Logs
- Logs are displayed in the terminal where backend is running
- Set log level in [application.yml](backend/novapay-api/src/main/resources/application.yml):
  ```yaml
  logging:
    level:
      com.novapay: DEBUG  # Change to DEBUG for more details
  ```

### Frontend Debugging
- Open browser DevTools: `F12` or `Ctrl+Shift+I`
- Check Console tab for JavaScript errors
- Use React DevTools browser extension

### Hot Reload Development
- **Backend:** Use `mvnw spring-boot:run` with IDE for hot reload
- **Frontend:** Changes automatically refresh in browser

---

## Next Steps

1. Explore the [API Documentation](docs/API.md)
2. Review [Architecture Documentation](docs/ARCHITECTURE.md)
3. Check [CI/CD Implementation Guide](docs/CICD_IMPLEMENTATION.md)
4. Look at the [README](README.md) for more information

---

## Support

If you encounter issues:
1. Check the **Troubleshooting** section above
2. Verify all prerequisites are installed: `java -version`, `node --version`, `psql --version`, `mvn --version`
3. Check that PostgreSQL is running: `psql -U postgres -c "SELECT 1"`
4. Review application logs in the terminal windows

Happy banking! 🏦
