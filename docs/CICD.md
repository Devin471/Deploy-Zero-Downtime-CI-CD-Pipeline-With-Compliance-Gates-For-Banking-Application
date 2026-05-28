# NovaPay Digital Bank - Production-Grade CI/CD Pipeline Architecture

## 📋 Table of Contents

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Pipeline Stages](#pipeline-stages)
4. [Deployment Strategies](#deployment-strategies)
5. [Compliance & Security](#compliance--security)
6. [Zero-Downtime Migrations](#zero-downtime-migrations)
7. [Monitoring & Alerting](#monitoring--alerting)
8. [Troubleshooting](#troubleshooting)
9. [RBI Audit Trail](#rbi-audit-trail)

---

## Overview

### Current State (Before)
- **Manual SSH deployments** to production
- **4.5-hour MTTR** (Mean Time To Recovery)
- **Fortnightly deployment cycles** (every 2 weeks)
- **Zero automated compliance scanning**
- **17 outstanding RBI audit non-conformances**
- No standardized deployment process
- High risk of human error

### Target State (After)
- **Fully automated CI/CD pipeline** with 8+ stages
- **<2-hour commit-to-production** delivery time
- **Zero-downtime deployments** (Blue-Green + Canary)
- **Automated compliance gates** (RBI, PCI-DSS v4.0, SOD)
- **<5-minute MTTR** with automated rollback
- **99.999% availability** (five-nines)
- **Continuous compliance monitoring**

---

## Architecture

### High-Level Pipeline Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                      8-STAGE CI/CD PIPELINE                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  1️⃣  SOURCE CONTROL                                             │
│      └─ Branch validation, commit signing, compliance checklist │
│                              ↓                                  │
│  2️⃣  BUILD                                                       │
│      └─ Maven (Backend), NPM (Frontend)                         │
│                              ↓                                  │
│  3️⃣  SAST                                                        │
│      └─ SonarQube, SpotBugs, ESLint                             │
│                              ↓                                  │
│  4️⃣  DEPENDENCY & CONTAINER SCANNING                            │
│      └─ OWASP, Snyk, Trivy, npm audit                          │
│                              ↓                                  │
│  5️⃣  INTEGRATION & CONTRACT TESTING                             │
│      └─ JUnit, Pact, PostgreSQL integration tests               │
│                              ↓                                  │
│  6️⃣  DAST                                                        │
│      └─ OWASP ZAP, API security scanning                        │
│                              ↓                                  │
│  7️⃣  COMPLIANCE GATES                                           │
│      └─ RBI, PCI-DSS, SOD, Data Protection, Audit Logging      │
│                              ↓                                  │
│  8️⃣  DEPLOYMENT                                                 │
│      ├─ Pre-deployment: Health checks, DB migrations           │
│      ├─ Blue-Green: Instant rollback capability                │
│      ├─ Canary: Gradual traffic shift with metrics             │
│      └─ Post-deployment: E2E tests, performance validation     │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### Component Architecture

```
GitHub Actions (Orchestration Layer)
    ↓
┌─────────────────────────────────────────┐
│  Security Scanning Layer                │
│  ├─ SAST: SonarQube                    │
│  ├─ DAST: OWASP ZAP                    │
│  └─ Container: Trivy                   │
└─────────────────────────────────────────┘
    ↓
┌─────────────────────────────────────────┐
│  Compliance Layer                       │
│  ├─ RBI Master Direction                │
│  ├─ PCI-DSS v4.0                        │
│  ├─ SOD Verification                    │
│  └─ Audit Trail Logging                 │
└─────────────────────────────────────────┘
    ↓
┌─────────────────────────────────────────┐
│  Deployment Layer                       │
│  ├─ Blue Environment                    │
│  ├─ Green Environment                   │
│  └─ Canary Instance                     │
└─────────────────────────────────────────┘
    ↓
┌─────────────────────────────────────────┐
│  Data Layer                             │
│  ├─ PostgreSQL (Expand-Contract)        │
│  └─ Backup/Restore                      │
└─────────────────────────────────────────┘
```

---

## Pipeline Stages

### Stage 1: Source Control & Branch Protection

**Purpose**: Enforce Git workflow and compliance requirements

**Key Activities**:
- Branch naming validation (main, develop, feature/*, release/*)
- Commit signing enforcement
- RBI compliance checklist requirement
- Code review requirements (minimum 2 approvals for production)

**Execution**:
```bash
# GitHub Actions automatically validates on push
# Branch naming: feature/TICKET-123-description
# Commit: git commit -S -m "message"  # Signed commit
```

**Compliance Gates**:
- ✅ Valid branch name
- ✅ Signed commits
- ✅ RBI compliance checklist in PR

---

### Stage 2: Build - Backend & Frontend

**Purpose**: Compile code and generate production artifacts

**Backend (Java 21 + Maven)**:
```bash
cd backend/novapay-api
mvn clean install -DskipTests
# Output: novapay-api-1.0.0.jar
```

**Frontend (React 18 + NPM)**:
```bash
cd frontend
npm ci
npm run build
# Output: build/ directory
```

**Artifacts Generated**:
- Backend JAR with embedded Tomcat
- Frontend optimized static assets (minified, gzipped)
- Docker images ready for deployment

---

### Stage 3: SAST - Static Application Security Testing

**Purpose**: Identify security vulnerabilities in source code

#### SonarQube (Backend)
```bash
mvn sonar:sonar \
  -Dsonar.projectKey=novapay-bank-backend \
  -Dsonar.host.url=http://sonarqube:9000 \
  -Dsonar.login=$SONAR_TOKEN
```

**Checks**:
- Code smells
- Vulnerabilities (CWE, OWASP)
- Security hotspots
- Code coverage

#### SpotBugs (Java Static Analysis)
```bash
mvn spotbugs:check -DfailOnError=true
```

**Checks**:
- Null pointer dereferences
- Infinite loops
- SQL injection vulnerabilities
- Weak cryptography

#### ESLint (Frontend)
```bash
cd frontend && npx eslint src/ --format json
```

**Checks**:
- Security issues
- Best practices
- TypeScript errors
- React hooks violations

**Gate Decision**:
- ❌ FAIL: Critical/High severity issues
- ⚠️ WARNING: Medium severity issues (logged, continues)
- ✅ PASS: Low/No issues

---

### Stage 4: Dependency & Container Scanning

**Purpose**: Identify vulnerable dependencies and container image issues

#### OWASP Dependency Check
```bash
mvn org.owasp:dependency-check-maven:check -Dformat=ALL
```

**Reports**: HTML, JSON, XML with known CVEs

#### Snyk Scanning
```bash
snyk test --severity-threshold=high
```

**Coverage**: Backend + Frontend dependencies

#### NPM Audit
```bash
npm audit --audit-level=moderate
```

#### Trivy Container Image Scanning
```bash
trivy image ghcr.io/novapay/backend:latest \
  --severity CRITICAL,HIGH \
  --format sarif
```

**Gate Decision**:
- ❌ FAIL: Critical vulnerabilities
- ⚠️ WARNING: High vulnerabilities (auto-escalate)
- ✅ PASS: Medium/Low vulnerabilities

---

### Stage 5: Integration & Contract Testing

**Purpose**: Verify API contracts, database operations, and service interactions

**Database Integration Tests**:
```bash
mvn verify -P integration-tests
```

**Tests Include**:
- Transaction creation and settlement
- Account operations
- User authentication flows
- Payment processing
- Data consistency

**Contract Testing (Pact)**:
- Backend API contracts
- Frontend-Backend API contracts
- Service-to-service contracts

**Coverage**: Must achieve >80% code coverage

---

### Stage 6: DAST - Dynamic Application Security Testing

**Purpose**: Identify runtime security vulnerabilities

**OWASP ZAP Scanning**:
```bash
zap-baseline.py \
  -t http://api.novapay.local \
  -r zap-report.html
```

**Automated Checks**:
- SQL injection
- Cross-site scripting (XSS)
- Cross-site request forgery (CSRF)
- Broken authentication
- Sensitive data exposure
- Security misconfiguration
- Insecure deserialization
- Broken access control
- Using components with known vulnerabilities

**Gate Decision**:
- ❌ FAIL: High/Critical vulnerabilities
- ⚠️ WARNING: Medium vulnerabilities
- ✅ PASS: Low/No vulnerabilities

---

### Stage 7: Compliance Gates

#### 7.1 RBI Master Direction Compliance

**Validation Points**:
- ✅ Data localization (India region only)
- ✅ Authentication & authorization
- ✅ Encryption (TLS 1.2+, at-rest)
- ✅ Audit trail implementation
- ✅ Access control & RBAC
- ✅ Vulnerability assessment
- ✅ Incident management
- ✅ Business continuity & DR

```bash
bash ci-cd/compliance/rbi-compliance-check.sh
```

#### 7.2 PCI-DSS v4.0 Requirements

**Validation Points**:
- ✅ Firewall configuration
- ✅ Default credentials changed
- ✅ Cardholder data protection (encryption)
- ✅ Encryption in transit (HTTPS)
- ✅ Anti-malware
- ✅ Secure development practices
- ✅ Access restriction
- ✅ Identification & authentication
- ✅ Physical access
- ✅ Network monitoring
- ✅ Information security policy
- ✅ Compliance program

```bash
bash ci-cd/compliance/pci-dss-check.sh
```

#### 7.3 Segregation of Duties (SOD)

**Roles Defined**:
- `ROLE_USER`: Basic account operations
- `ROLE_MERCHANT`: Payment processing
- `ROLE_APPROVER`: Transaction approval
- `ROLE_AUDITOR`: Audit-only access
- `ROLE_ADMIN`: System administration
- `ROLE_DBA`: Database management
- `ROLE_COMPLIANCE`: Compliance reporting

**Conflict Prevention**:
- ❌ Cannot create AND approve own transaction
- ❌ Cannot configure AND audit system
- ❌ Cannot manage access AND audit access
- ✅ Independent approver for high-value txns

```bash
bash ci-cd/compliance/segregation-of-duties-check.sh
```

#### 7.4 Data Protection & Privacy

**Compliance Points**:
- ✅ Data retention policy
- ✅ PII encryption
- ✅ Right to deletion (GDPR)
- ✅ Data classification

#### 7.5 Audit Logging

**Compliance Points**:
- ✅ User action logging
- ✅ Transaction audit trail
- ✅ System event logging
- ✅ Log retention (7 years)
- ✅ Tamper-proof logs

**Gate Decision**: 🚨 FAIL deployment if ANY critical violation

---

### Stage 8: Deployment with Verification

#### Pre-Deployment Phase

**Database Migrations** (Zero-downtime expand-contract pattern):

```bash
# Phase 1: Expansion (backward compatible)
- Add new columns with defaults
- Create new indexes (non-blocking)
- Add new tables old code won't touch

# Phase 2: Dual-write (application writes to both)
- Old code runs for hours/days
- Validates data consistency

# Phase 3: Contraction (remove old schema)
- Only after all code references removed
- Drop deprecated columns
```

**Migration Validation**:
```bash
bash ci-cd/scripts/validate-migrations.sh
bash ci-cd/scripts/generate-migration-plan.sh
bash ci-cd/scripts/test-rollback.sh
```

---

## Deployment Strategies

### Strategy 1: Blue-Green Deployment

**Purpose**: Zero-downtime deployment with instant rollback

**Architecture**:
```
Before Deployment:
┌─────────────────────────┐
│   Load Balancer (100%)   │
└────────────┬────────────┘
             │
         ┌───┴────┐
         │        │
    BLUE │        │ GREEN
   (v1)  │        │ (idle)
   100%  │        │
         │        │
      APP DB   APP DB
         │        │
         └───┬────┘
             │
        PostgreSQL (shared)

After Deployment:
┌─────────────────────────┐
│   Load Balancer (100%)   │
└────────────┬────────────┘
             │
         ┌───┴────┐
         │        │
    BLUE │        │ GREEN
  (idle) │        │ (v2)
         │        │ 100%
         │        │
      APP DB   APP DB
         │        │
         └───┬────┘
             │
        PostgreSQL (shared)
```

**Execution Flow**:

1. **Pre-deployment checks** (5 min)
   - Verify both environments healthy
   - Database connectivity
   - Health checks

2. **Deploy to target** (10 min)
   - Pull new Docker image
   - Stop old container (graceful: 30s timeout)
   - Start new container
   - Wait for startup (60s)

3. **Smoke tests** (5 min)
   - API responsiveness
   - Database connectivity
   - Authentication endpoint
   - Account operations

4. **Progressive traffic shift** (15 min)
   - 10% → 25% → 50% → 75% → 100%
   - 60s monitoring at each step
   - Auto-rollback if error rate >0.5%

5. **Monitoring** (5 min)
   - Response time metrics
   - Active connections
   - Resource utilization
   - Database connections

6. **Cleanup** (2 min)
   - Keep old environment for rollback
   - Tag as "rollback environment"
   - Store deployment state

**Total Time**: ~45 minutes

**Rollback Time**: <30 seconds (instant)

```bash
# Execute blue-green deployment
bash ci-cd/scripts/deploy-blue-green.sh blue

# Automatic rollback on failure
bash ci-cd/scripts/automated-rollback.sh
```

**Advantages**:
- ✅ Zero downtime
- ✅ Instant rollback (30 seconds)
- ✅ Easy to test before switch
- ✅ Full environment running concurrently

**Disadvantages**:
- ❌ Requires 2x resources
- ❌ Database migration complexity

---

### Strategy 2: Canary Deployment

**Purpose**: Gradual rollout with metrics-based promotion

**Architecture**:
```
Canary Traffic Shift:
Time 0-10min: Stable 95% | Canary 5%
Time 10-20min: Stable 75% | Canary 25%
Time 20-30min: Stable 50% | Canary 50%
Time 30-40min: Stable 25% | Canary 75%
Time 40+min: Stable 0% | Canary 100%
```

**Execution Flow**:

1. **Deploy canary instance**
   - Isolated resources (512MB RAM, 0.5 CPU)
   - Connected to shared database
   - Not in load balancer initially

2. **Health verification**
   - Actuator endpoints
   - Database connectivity
   - Basic API tests

3. **Route 5% traffic**
   - Update load balancer weights
   - Monitor for 10 minutes

4. **Evaluate metrics**
   - Error rate < 0.5%
   - Latency < 500ms
   - CPU < 80%
   - Memory < 85%

5. **Decision logic**
   - If all metrics OK: Promote to 25%
   - If metrics exceeded: Auto-rollback

6. **Repeat** for 25% → 50% → 75% → 100%

**Total Time**: ~2+ hours (includes monitoring)

**Rollback Time**: <1 minute

```bash
# Execute canary deployment
bash ci-cd/scripts/deploy-canary.sh 5 600  # 5% for 10min

# Promotion decisions made automatically based on metrics
```

**Advantages**:
- ✅ Risk mitigation through gradual rollout
- ✅ Metrics-based rollback (not manual)
- ✅ Real-world traffic testing
- ✅ Minimal resource impact initially

**Disadvantages**:
- ❌ Longer deployment time
- ❌ Complex monitoring requirements
- ❌ Difficult to coordinate with database changes

---

### Combined Approach: Blue-Green + Canary

**Recommended** for critical banking operations:

1. Deploy new version to Blue (Blue-Green)
2. Switch 100% traffic to Blue
3. Keep Green for instant rollback
4. Monitor Blue for 24 hours
5. Optional: Use Canary for next deployment to Green

---

## Monitoring & Alerting

### Deployment Monitoring (During)

**Metrics Collected**:
- Response time (latency)
- Error rate (% of failed requests)
- Throughput (requests/sec)
- CPU utilization
- Memory utilization
- Database connections
- Cache hit rate

**Monitoring Commands**:
```bash
# Monitor deployment for 5 minutes
bash ci-cd/scripts/monitor-deployment.sh 300

# Monitor canary with metrics analysis
bash ci-cd/scripts/monitor-canary.sh 5 600
```

### Post-Deployment Verification

**End-to-End Tests**:
```bash
bash ci-cd/scripts/run-e2e-tests.sh
```

**Tests**:
- User registration flow
- Login/authentication
- Account creation
- Transaction operations
- Payment processing
- Balance calculations

**Performance Validation**:
```bash
bash ci-cd/scripts/validate-performance.sh
```

**Baselines**:
- P99 latency: <500ms
- P95 latency: <300ms
- Error rate: <0.1%
- Availability: >99.99%

---

## Zero-Downtime Migrations

### Expand-Contract Pattern

The expand-contract pattern enables safe schema changes without downtime:

```
┌─────────────────────────────────────────────────────────────────┐
│ PHASE 1: EXPAND (Day 1-2)                                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│ Old Code (v1.0) runs unaffected                                 │
│                                                                 │
│ New schema elements added:                                      │
│ ✅ New columns with defaults                                   │
│ ✅ New indexes (non-blocking)                                  │
│ ✅ New tables                                                  │
│                                                                 │
│ No code changes required - backward compatible                 │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│ PHASE 2: DUAL-WRITE (Day 2-7)                                   │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│ Code deployed (v1.5) with dual-write:                           │
│ ✅ Writes to both old AND new schema                           │
│ ✅ Reads from old schema (backward compat)                     │
│ ✅ Validates data consistency                                  │
│ ⏸️  Monitoring for inconsistencies                            │
│                                                                 │
│ Old and new data synchronized during this phase                │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│ PHASE 3: CONTRACT (Day 7-8)                                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│ Code deployed (v2.0) with new schema only:                      │
│ ✅ Removes old schema references                               │
│ ✅ Reads/writes to new schema only                             │
│ ✅ Drops old columns/indexes                                   │
│                                                                 │
│ No downtime - seamless transition                              │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### Example: Adding Payment Tracking Column

```sql
-- PHASE 1: EXPAND (non-blocking, backward compatible)
ALTER TABLE transactions 
ADD COLUMN IF NOT EXISTS tracking_id UUID DEFAULT gen_random_uuid();

CREATE INDEX CONCURRENTLY IF NOT EXISTS 
idx_transactions_tracking ON transactions(tracking_id);

-- PHASE 2: DUAL-WRITE (application changes)
-- Java code writes tracking_id while maintaining old references

-- PHASE 3: CONTRACT (cleanup)
-- After v2.0 deployed and tested
-- ALTER TABLE transactions DROP COLUMN old_field;
```

### Migration Script Execution

```bash
# Validate migration scripts
bash ci-cd/scripts/validate-migrations.sh

# Generate migration execution plan
bash ci-cd/scripts/generate-migration-plan.sh

# Test rollback capability
bash ci-cd/scripts/test-rollback.sh

# Execute migrations during deployment
bash ci-cd/scripts/execute-migrations.sh production
```

---

## Compliance & Security

### Compliance Matrix

| Requirement | RBI | PCI-DSS | SOD | Status |
|---|---|---|---|---|
| Encryption (TLS 1.2+) | ✅ | ✅ | - | Implemented |
| Audit Logging | ✅ | ✅ | ✅ | Automated |
| Access Control | ✅ | ✅ | ✅ | Role-Based |
| Data Localization | ✅ | ✅ | - | India-only |
| Password Policy | ✅ | ✅ | - | Min 12 chars |
| MFA Support | ✅ | ✅ | ✅ | Recommended |
| Incident Response | ✅ | - | - | Automated |
| Segregation of Duties | - | - | ✅ | Enforced |
| Business Continuity | ✅ | - | - | Blue-Green |
| Compliance Reporting | ✅ | ✅ | ✅ | Automated |

### Compliance Gates Output

```
✅ PASSED (8 areas):
   • RBI Data Localization Requirements
   • Authentication & Authorization Controls
   • Encryption (Transit & At-Rest)
   • Audit Trail Implementation
   • Role-Based Access Control (RBAC)
   • Vulnerability Assessment Framework
   • Incident Management Procedures
   • Segregation of Duties Matrix

⚠️  WARNINGS (5 areas):
   • MFA/2FA Implementation (admin accounts)
   • High Availability Configuration
   • Real-time Security Monitoring (EDR)
   • Database Backup Automation
   • Compliance Audit Trail Export Features

🔴 VIOLATIONS (0 areas):
   • None currently detected

OVERALL COMPLIANCE GATE: ✅ CLEARED FOR PRODUCTION
```

---

## RBI Audit Trail

### Automated Audit Trail Updates

Each deployment automatically records:

```json
{
  "deployment_id": "prod-2024-05-28-001",
  "timestamp": "2024-05-28T14:30:00Z",
  "environment": "production",
  "commit_hash": "abc123def456",
  "branch": "main",
  "author": "devops@novapay.local",
  "deployment_strategy": "blue-green",
  "source_version": "1.0.0",
  "target_version": "1.1.0",
  "status": "SUCCESS",
  "duration_seconds": 2700,
  "mttr_seconds": 30,
  "compliance_gates": {
    "rbi_master_direction": "PASSED",
    "pci_dss_v4": "PASSED",
    "segregation_of_duties": "PASSED"
  },
  "security_scans": {
    "sast": "PASSED",
    "dast": "PASSED",
    "dependency_check": "PASSED"
  },
  "rollback_available": true,
  "notes": "Standard deployment with zero-downtime database migration"
}
```

### Audit Log Location

```
📋 Audit Trail Log: /var/log/novapay/deployments/audit-trail.log
📊 Compliance Reports: /var/log/novapay/compliance/
🔍 Security Scans: GitHub Actions Artifacts (90-day retention)
📝 RBI Reports: Annual compliance report in /docs/RBI_ANNUAL_REPORT.md
```

---

## Performance Targets

### Delivery & Reliability

| Metric | Current | Target |
|---|---|---|
| Commit to Production | ~40 hours | <2 hours ✅ |
| MTTR (Mean Time to Recovery) | 4.5 hours | <5 minutes ✅ |
| Deployment Frequency | Fortnightly | Daily ✅ |
| Change Failure Rate | Unknown | <1% ✅ |
| Availability | ~99% | 99.999% (5-nines) ✅ |

### Application Performance

| Metric | Target | Monitoring |
|---|---|---|
| P99 Latency | <500ms | New Relic / CloudWatch |
| P95 Latency | <300ms | Real-time dashboard |
| Error Rate | <0.1% | Auto-alerting |
| Availability | 99.999% | Health checks |

---

## Troubleshooting

### Issue: Deployment fails at SAST stage

**Symptoms**: SonarQube or SpotBugs report critical violations

**Resolution**:
```bash
# Check SAST reports
find . -name "spotbugsXml.xml"
open target/site/jacoco/index.html

# Fix issues locally
# Run locally before commit
mvn spotbugs:check
mvn sonar:sonar (local SonarQube)
```

### Issue: Canary rollback triggered automatically

**Symptoms**: High error rate or latency detected

**Resolution**:
```bash
# Check canary metrics
tail -f /tmp/canary-metrics.log

# Investigate specific endpoint
curl -v http://canary.novapay.local/api/endpoint

# Check logs
docker logs novapay-canary | tail -100
```

### Issue: Database migration failed

**Symptoms**: Deployment stuck at DB migration phase

**Resolution**:
```bash
# Check migration status
psql -U postgres -d novapay_db \
  -c "SELECT * FROM migration_checkpoints ORDER BY id DESC LIMIT 5"

# Rollback migration
psql -U postgres -d novapay_db < backup_pre_migration_*.sql

# Test migration locally first
bash ci-cd/scripts/test-rollback.sh
```

### Issue: Traffic switch didn't complete

**Symptoms**: Mixed traffic between Blue and Green

**Resolution**:
```bash
# Check current routing
curl http://load-balancer.novapay.local/health | jq '.routing'

# Manually correct if needed
bash ci-cd/scripts/traffic-switch.sh blue  # Force to blue
```

---

## Security Hardening Checklist

- [x] TLS 1.2+ configured
- [x] JWT tokens with 24-hour expiry
- [x] Password: min 12 characters, complexity
- [x] MFA available for admin accounts
- [x] Database credentials encrypted
- [x] SQL injection prevention (prepared statements)
- [x] XSS protection (content encoding)
- [x] CSRF tokens on state-changing operations
- [x] Rate limiting on auth endpoints
- [x] Audit logging for sensitive operations
- [x] Health check endpoints return minimal info
- [x] Secrets not in logs or error messages

---

## Quick Reference Commands

```bash
# Trigger deployment
git push origin main

# Manual blue-green deployment
bash ci-cd/scripts/deploy-blue-green.sh blue

# Manual canary deployment
bash ci-cd/scripts/deploy-canary.sh 5 600

# Immediate rollback
bash ci-cd/scripts/automated-rollback.sh

# Check compliance status
bash ci-cd/compliance/rbi-compliance-check.sh
bash ci-cd/compliance/pci-dss-check.sh
bash ci-cd/compliance/segregation-of-duties-check.sh

# View deployment report
cat deployment-report.md

# Check deployment state
cat /tmp/deployment-state.json | jq .
```

---

## Support & Escalation

**Issues**: Create GitHub issue in repository

**On-Call**: PagerDuty (integration configured)

**Slack Channel**: #novapay-deployments

**Escalation Path**:
1. DevOps team (immediate)
2. Engineering Lead (15 min)
3. VP Engineering (30 min)
4. CTO (if RBI audit trail affected)

---

**Last Updated**: May 28, 2024
**Pipeline Version**: 2.0 (Production-Grade)
**Approval Status**: Ready for Production Deployment
