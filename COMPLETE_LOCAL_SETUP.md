# Complete Step-by-Step Guide - Run NovaPay Banking App Locally

## PART 1: Install Prerequisites (Do this FIRST if not already installed)

### Step 1.1: Install Java 21

**Download from:** https://www.oracle.com/java/technologies/downloads/

1. Download Java 21 (JDK)
2. Run the installer and follow the steps
3. During installation, note the installation path (usually `C:\Program Files\Java\jdk-21`)

**Verify Java Installation:**
```powershell
java -version
javac -version
```

Expected output: `java version "21.x.x"`

---

### Step 1.2: Install PostgreSQL 15

**Download from:** https://www.postgresql.org/download/

1. Download PostgreSQL 15 (Windows installer)
2. Run the installer
3. **Important Settings:**
   - Username: `postgres`
   - Password: `postgres` (remember this!)
   - Port: `5432` (default)
4. Finish installation

**Add PostgreSQL to System PATH:**

For Windows:
1. Press `Win + X` → Select "System"
2. Click "Advanced system settings"
3. Click "Environment Variables"
4. Under "System variables", find and edit "Path"
5. Add: `C:\Program Files\PostgreSQL\15\bin`
6. Click OK and restart your terminal

**Verify PostgreSQL Installation:**
```powershell
psql --version
```

Expected output: `psql (PostgreSQL) 15.x`

---

### Step 1.3: Install Node.js 18+

**Download from:** https://nodejs.org/

1. Download Node.js LTS (18.x or higher)
2. Run the installer and follow the steps
3. Make sure "Add to PATH" is checked

**Verify Node.js Installation:**
```powershell
node --version
npm --version
```

Expected output: `v18.x.x` and `9.x.x` (or higher)

---

### Step 1.4: Install Maven 3.6+

**Download from:** https://maven.apache.org/download.cgi

1. Download Binary zip archive (not source)
2. Extract to a folder (e.g., `C:\maven`)
3. Add Maven to System PATH:
   - Press `Win + X` → Select "System"
   - Click "Advanced system settings"
   - Click "Environment Variables"
   - Under "System variables", click "New"
   - Variable name: `MAVEN_HOME`
   - Variable value: `C:\maven` (your extraction path)
   - Edit "Path" and add: `%MAVEN_HOME%\bin`
   - Click OK and restart your terminal

**Verify Maven Installation:**
```powershell
mvn --version
```

Expected output: `Apache Maven 3.6.x`

---

## PART 2: Verify All Prerequisites Are Ready

**Run ALL these commands and verify you get version outputs:**

```powershell
java -version
javac -version
psql --version
node --version
npm --version
mvn --version
```

If all commands work, you're ready to proceed!

---

## PART 3: Database Setup

### Step 3.1: Start PostgreSQL Service

**For Windows:**
```powershell
# PostgreSQL should start automatically after installation
# Verify it's running:
psql -U postgres -c "SELECT 1"
```

If this command works, PostgreSQL is running. If not, restart your computer.

---

### Step 3.2: Create Database

**Open PowerShell and run:**

```powershell
# Connect to PostgreSQL and create database
psql -U postgres -c "CREATE DATABASE novapay_db;"
```

**Verify database was created:**
```powershell
psql -U postgres -l
```

You should see `novapay_db` in the list.

---

### Step 3.3: Load Database Schema

**Navigate to your project directory:**

```powershell
# Change to project root directory
cd "D:\project\Deploy-Zero-Downtime-CI-CD-Pipeline-With-Compliance-Gates-For-Banking-Application"

# Verify you're in the right directory
Get-Location
# Should show: D:\project\Deploy-Zero-Downtime-CI-CD-Pipeline-With-Compliance-Gates-For-Banking-Application
```

**Load the database schema:**

```powershell
# Load schema
psql -U postgres -d novapay_db -f database/01_schema.sql

# Load sample data
psql -U postgres -d novapay_db -f database/02_sample_data.sql
```

**Verify tables were created:**

```powershell
psql -U postgres -d novapay_db -c "\dt"
```

You should see tables like: `accounts`, `transactions`, `users`, `user_roles`, `transfers`, etc.

---

## PART 4: Start Backend (Spring Boot API)

### Step 4.1: Navigate to Backend Directory

```powershell
# From project root
cd backend/novapay-api

# Verify location
Get-Location
# Should show: D:\project\...\backend\novapay-api
```

---

### Step 4.2: Build the Backend

```powershell
# Clean and build
mvnw.cmd clean package -DskipTests
```

**This will take 2-5 minutes on first run.** It downloads all dependencies. Wait for it to complete.

Expected final line: `BUILD SUCCESS`

---

### Step 4.3: Start the Backend Server

```powershell
# Run the backend
mvnw.cmd spring-boot:run
```

**Wait for this output (takes 20-30 seconds):**

```
Started NovapayApiApplication in X.XXX seconds (JVM running for X.XXX)
Tomcat started on port(s): 8080 (http)
```

✅ **Backend is now running at http://localhost:8080**

**Keep this terminal open and running!** Do NOT close it.

---

## PART 5: Start Frontend (React App)

### Step 5.1: Open NEW PowerShell Terminal (Keep backend running)

```powershell
# DO NOT close the backend terminal!
# Open a NEW terminal/tab
```

**Navigate to frontend directory:**

```powershell
# Go to frontend directory
cd "D:\project\Deploy-Zero-Downtime-CI-CD-Pipeline-With-Compliance-Gates-For-Banking-Application\frontend\novapay-web"

# Verify location
Get-Location
# Should show: D:\project\...\frontend\novapay-web
```

---

### Step 5.2: Install Frontend Dependencies

```powershell
# Install all npm packages (takes 1-3 minutes)
npm install
```

Wait for it to complete. You should see `added XXX packages`.

---

### Step 5.3: Create .env Configuration File

```powershell
# Create .env file with API configuration
"REACT_APP_API_URL=http://localhost:8080/api" | Out-File .env -Encoding UTF8

# Verify file was created
Get-Content .env
```

You should see:
```
REACT_APP_API_URL=http://localhost:8080/api
```

---

### Step 5.4: Start Frontend Development Server

```powershell
# Start the React app
npm start
```

**Wait for this output:**

```
On Your Network:  http://192.168.X.X:3000
Local:            http://localhost:3000
```

The browser should automatically open to http://localhost:3000

✅ **Frontend is now running at http://localhost:3000**

---

## PART 6: Verify Everything is Working

### Step 6.1: Check Backend API

Open your browser and go to:

```
http://localhost:8080/api/swagger-ui.html
```

You should see Swagger API documentation.

---

### Step 6.2: Check Frontend Application

Your browser should already be open at:

```
http://localhost:3000
```

You should see the NovaPay login page.

---

### Step 6.3: Verify Connection Between Frontend and Backend

1. Look at the browser console (F12 → Console tab)
2. There should be NO red error messages about API connection
3. If all green/normal, they're connected! ✅

---

## PART 7: Test Login

### Get Sample User Credentials

```powershell
# View sample users in database
psql -U postgres -d novapay_db -c "SELECT email FROM users LIMIT 5;"
```

You'll see sample user emails. Pick one and use it to login.

**Common test accounts (check your database):**
- Email: any from the query above
- Password: check your sample_data.sql file

---

## QUICK REFERENCE - Terminal Commands Summary

### Database Setup (Run ONCE):
```powershell
psql -U postgres -c "CREATE DATABASE novapay_db;"
psql -U postgres -d novapay_db -f database/01_schema.sql
psql -U postgres -d novapay_db -f database/02_sample_data.sql
```

### Backend Startup (Terminal 1):
```powershell
cd backend/novapay-api
mvnw.cmd clean package -DskipTests
mvnw.cmd spring-boot:run
```

### Frontend Startup (Terminal 2):
```powershell
cd frontend/novapay-web
npm install
"REACT_APP_API_URL=http://localhost:8080/api" | Out-File .env -Encoding UTF8
npm start
```

---

## DAILY STARTUP (After First Time Setup)

### Every day, run these 2 commands in separate terminals:

**Terminal 1:**
```powershell
cd backend/novapay-api
mvnw.cmd spring-boot:run
```

**Terminal 2:**
```powershell
cd frontend/novapay-web
npm start
```

(No need to reinstall npm packages or rebuild - only first time)

---

## STOPPING THE APPLICATION

### Stop Backend:
```powershell
# In backend terminal: Press Ctrl+C
```

### Stop Frontend:
```powershell
# In frontend terminal: Press Ctrl+C
```

### Stop PostgreSQL (Windows):
```powershell
# In Windows Services:
# Win + R → services.msc → Find "postgresql-x64-15" → Right-click → Stop
```

---

## COMMON ISSUES & FIXES

### ❌ "psql: command not found"
```powershell
# PostgreSQL PATH not set. 
# Add C:\Program Files\PostgreSQL\15\bin to System PATH
# Restart terminal after adding to PATH
```

### ❌ "Connection refused: localhost:5432"
```powershell
# PostgreSQL not running. Restart computer or:
# Win + R → services.msc → Find postgresql → Right-click → Start
```

### ❌ "Port 8080 already in use"
```powershell
# Find what's using port 8080
netstat -ano | findstr :8080

# Kill that process (replace XXXX with PID from above)
taskkill /PID XXXX /F
```

### ❌ "Port 3000 already in use"
```powershell
# Find what's using port 3000
netstat -ano | findstr :3000

# Kill that process (replace XXXX with PID from above)
taskkill /PID XXXX /F
```

### ❌ "npm install fails"
```powershell
# Clear npm cache
npm cache clean --force
rm -r node_modules
rm package-lock.json
npm install
```

### ❌ "Maven build fails"
```powershell
cd backend/novapay-api
mvnw.cmd clean
mvnw.cmd package -DskipTests
```

### ❌ "Cannot connect to API from frontend"
```powershell
# Check 1: Backend running? (Look at backend terminal)
# Check 2: .env file correct?
Get-Content frontend/novapay-web/.env

# Check 3: Restart frontend
# Press Ctrl+C in frontend terminal
npm start
```

---

## SUCCESS CHECKLIST

- [ ] Java 21 installed and working
- [ ] PostgreSQL 15 installed and running
- [ ] Node.js 18+ installed and working
- [ ] Maven 3.6+ installed and working
- [ ] Database `novapay_db` created
- [ ] Database schema loaded
- [ ] Backend builds successfully
- [ ] Backend runs at http://localhost:8080
- [ ] Frontend dependencies installed
- [ ] .env file created with API URL
- [ ] Frontend runs at http://localhost:3000
- [ ] Can access API docs at http://localhost:8080/api/swagger-ui.html
- [ ] No connection errors in browser console
- [ ] Can see login page on http://localhost:3000
- [ ] Login works with test user

✅ When all items are checked, your application is ready to use!

---

## NEXT STEPS

1. Login with a test user account
2. Explore the application
3. Test different features (accounts, transfers, transactions)
4. Check API documentation at http://localhost:8080/api/swagger-ui.html
5. Review code in `backend/novapay-api/src` and `frontend/novapay-web/src`

Enjoy your banking application! 🏦
