# Docker Containerization Implementation Guide
## Complete Step-by-Step Instructions to Apply All Fixes

This guide walks through implementing all the recommended production-ready Docker fixes.

---

## 📋 Prerequisites

- Docker 20.10+
- Docker Compose 2.0+
- Git

---

## Phase 1: Immediate Critical Fixes (TODAY)

### Step 1.1: Update Backend Dockerfile with Non-Root User

**Current File:** `backend/novapay-api/Dockerfile`

**Action:** Replace with the production version

```bash
# Backup current version
cp backend/novapay-api/Dockerfile backend/novapay-api/Dockerfile.bak

# Copy production version
cp backend/novapay-api/Dockerfile.production backend/novapay-api/Dockerfile
```

**Or manually add non-root user to existing Dockerfile:**

In the runtime stage, add after `WORKDIR /app`:

```dockerfile
# Create non-root user
RUN useradd -m -u 1000 -s /sbin/nologin appuser && \
    chown -R appuser:appuser /app

# Copy JAR and set ownership
COPY --from=builder /app/target/*.jar app.jar
RUN chown appuser:appuser app.jar

# Switch to non-root user
USER appuser
```

---

### Step 1.2: Update Frontend Dockerfile with Non-Root User

**Current File:** `frontend/novapay-web/Dockerfile`

**Action:** Replace with production version

```bash
# Backup current version
cp frontend/novapay-web/Dockerfile frontend/novapay-web/Dockerfile.bak

# Use NGINX version (optional, for better performance)
cp frontend/novapay-web/Dockerfile.production frontend/novapay-web/Dockerfile
```

**Or keep Node+Serve but add non-root user:**

Add in runtime stage before `CMD`:

```dockerfile
# Create non-root user
RUN addgroup -g 1000 appuser && \
    adduser -D -u 1000 -G appuser appuser && \
    chown -R appuser:appuser /app

USER appuser
```

---

### Step 1.3: Create .env File for Secrets

```bash
# Create from template
cp .env.example docker-compose.env

# Edit with secure values
nano docker-compose.env  # or use your editor
# or
code docker-compose.env  # VS Code
```

**Generate secure JWT secret:**

```bash
# On Linux/Mac:
openssl rand -base64 32

# On Windows PowerShell:
[Convert]::ToBase64String([System.Security.Cryptography.RNGCryptoServiceProvider]::new().GetBytes(32))
```

**Update docker-compose.env with:**
```env
POSTGRES_PASSWORD=your_secure_password_here
SPRING_DATASOURCE_PASSWORD=your_secure_password_here
APP_JWT_SECRET=your_generated_base64_secret_here
```

---

### Step 1.4: Update .gitignore to Exclude .env

Add to `.gitignore`:

```bash
# Append to .gitignore
echo "docker-compose.env" >> .gitignore
echo ".env" >> .gitignore
echo ".env.local" >> .env.gitignore
```

---

### Step 1.5: Update docker-compose.yml

**Add env_file reference and restart policies:**

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: novapay-postgres
    env_file:
      - docker-compose.env
    environment:
      POSTGRES_DB: ${POSTGRES_DB}
      POSTGRES_USER: ${POSTGRES_USER}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    # ... rest of config
    restart_policy:
      condition: on-failure
      max_attempts: 5
      delay: 5s

  novapay-api:
    # ... build config
    env_file:
      - docker-compose.env
    environment:
      SPRING_DATASOURCE_URL: ${SPRING_DATASOURCE_URL}
      SPRING_DATASOURCE_USERNAME: ${SPRING_DATASOURCE_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${SPRING_DATASOURCE_PASSWORD}
      # ... other vars from .env
    restart_policy:
      condition: on-failure
      max_attempts: 5
      delay: 5s
    # ... rest of config

  novapay-frontend:
    # Uncomment if not already
    build:
      context: ./frontend/novapay-web
      dockerfile: Dockerfile
    container_name: novapay-frontend
    depends_on:
      novapay-api:
        condition: service_healthy
    ports:
      - "3000:3000"
    environment:
      REACT_APP_API_URL: http://novapay-api:8080/api
    networks:
      - novapay-network
    restart_policy:
      condition: on-failure
      max_attempts: 5
      delay: 5s
    # ... rest of config
```

---

## Phase 2: Testing (TODAY)

### Step 2.1: Build and Test Locally

```bash
# Build images
docker-compose build --no-cache

# Verify user is non-root
docker run --rm novapay-api-novapay-api id  # Should show uid=1000
docker run --rm novapay-api-novapay-frontend id  # Should show uid=1000 or similar

# Start services
docker-compose up

# In another terminal, verify services
docker-compose ps
docker-compose logs

# Test backend
curl http://localhost:8080/api/swagger-ui.html

# Test frontend
curl http://localhost:3000

# Check health endpoints
docker-compose exec novapay-api curl http://localhost:8080/api/health
```

### Step 2.2: Verify All Services are Healthy

```bash
# All should show "healthy" or "running"
docker-compose ps

# Check specific service
docker-compose logs novapay-api
docker-compose logs postgres
docker-compose logs novapay-frontend
```

---

## Phase 3: Verification (THIS WEEK)

### Step 3.1: Verify Non-Root User

```bash
# Backend should run as uid=1000
docker-compose exec novapay-api id
# Output: uid=1000(appuser) gid=1000(appuser) groups=1000(appuser)

# Frontend should not run as root
docker-compose exec novapay-frontend id
# Output should NOT show uid=0

# Database should run as postgres (non-root)
docker-compose exec postgres id
# Output: uid=999(postgres) gid=999(postgres) groups=999(postgres)
```

### Step 3.2: Verify No Hardcoded Secrets

```bash
# Check docker-compose.yml for hardcoded passwords
grep -n "password:" docker-compose.yml
# Should show empty or only references to ${VARIABLE}

# Verify .env is gitignored
git check-ignore docker-compose.env
# Should output: docker-compose.env
```

### Step 3.3: Verify Health Checks Work

```bash
# Stop backend to trigger health check failure
docker-compose exec novapay-api curl http://localhost:8080/api/health

# Wait a few seconds and check if it restarts
sleep 10
docker-compose ps novapay-api
# Should show container is still running (restarted)
```

---

## Phase 4: Advanced Optimization (OPTIONAL - NEXT WEEK)

### Step 4.1: Use Production-Optimized Dockerfiles

```bash
# For better performance, use NGINX version of frontend
cp frontend/novapay-web/Dockerfile.production frontend/novapay-web/Dockerfile

# Rebuild
docker-compose build frontend --no-cache

# Test
docker-compose up
curl http://localhost:3000
```

### Step 4.2: Use Production docker-compose

```bash
# Start with production config
docker-compose -f docker-compose.prod.yml up -d

# Verify
docker-compose -f docker-compose.prod.yml ps

# Check resource usage
docker stats
```

### Step 4.3: Add Resource Limits

```yaml
# In docker-compose.yml
services:
  novapay-api:
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 1024M
        reservations:
          cpus: '0.5'
          memory: 512M

  postgres:
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 512M

  novapay-frontend:
    deploy:
      resources:
        limits:
          cpus: '0.5'
          memory: 256M
```

---

## Phase 5: CI/CD Integration (OPTIONAL - NEXT WEEK)

### Step 5.1: Push Updated Files to GitHub

```bash
git add backend/novapay-api/Dockerfile
git add frontend/novapay-web/Dockerfile
git add .env.example
git add docker-compose.yml
git add docker-compose.prod.yml
git add .github/workflows/docker-build.yml
git commit -m "feat: Docker security hardening and production optimization"
git push origin main
```

### Step 5.2: Configure GitHub Actions

No additional setup needed if using Personal Access Token. Workflow will:
- Build images on every push
- Push to GitHub Container Registry
- Run security scans
- Test docker-compose

---

## Troubleshooting

### Issue: "Connection refused" after adding non-root user

**Solution:** Ensure volume permissions are correct

```bash
# Fix volume permissions
sudo chown -R 1000:1000 ./data

# Rebuild
docker-compose down
docker-compose build --no-cache
docker-compose up
```

### Issue: "Health check failing"

**Solution:** Verify health check endpoint exists

```bash
# Check what endpoints are available
docker-compose exec novapay-api curl http://localhost:8080/api/swagger-ui.html

# Update health check URL in docker-compose.yml if needed
```

### Issue: Frontend can't reach backend

**Solution:** Use service name instead of localhost in frontend config

```yaml
# Correct:
REACT_APP_API_URL: http://novapay-api:8080/api

# Incorrect:
REACT_APP_API_URL: http://localhost:8080/api
```

---

## Summary of Changes

| File | Change | Why |
|------|--------|-----|
| `backend/novapay-api/Dockerfile` | Add non-root user | Security |
| `frontend/novapay-web/Dockerfile` | Add non-root user | Security |
| `docker-compose.yml` | Add env_file, restart policies | Security, Stability |
| `.env.example` | Create | Secrets management |
| `docker-compose.env` | Create (gitignored) | Runtime secrets |
| `docker-compose.prod.yml` | Create | Production config |
| `.github/workflows/docker-build.yml` | Create | CI/CD automation |

---

## Next Steps

After applying all fixes:

1. ✅ Test locally: `docker-compose up`
2. ✅ Verify non-root users: `docker-compose exec novapay-api id`
3. ✅ Push to GitHub
4. ✅ Verify GitHub Actions runs
5. ✅ Review security scan results
6. ✅ Deploy to Kubernetes (if needed)

---

## Support

For questions or issues:
1. Check Docker logs: `docker-compose logs -f`
2. Review Dockerfile: `cat backend/novapay-api/Dockerfile`
3. Check healthcheck: `docker-compose ps`

---

**Last Updated:** May 28, 2026  
**Status:** Ready for Production ✅
