# CI/CD Pipeline Implementation Guide

## 📚 Quick Navigation

- [Deployment](#deployment)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)
- [FAQ](#faq)

---

## 🚀 Deployment

### Prerequisites

```bash
# Verify tools installed
git --version                 # Git 2.25+
docker --version             # Docker 20.10+
docker-compose --version     # 1.29+
java -version                # Java 21
mvn --version                # Maven 3.8+
node --version               # Node 18+
npm --version                # NPM 8+
```

### Quick Start

#### 1. Enable GitHub Actions

```bash
cd d:\project\project\ 1A\ -\ Banking\ application\ using\ spring\ boot
git add .github/workflows/
git commit -m "feat: add production-grade CI/CD pipeline"
git push origin main
```

GitHub Actions will automatically run the pipeline.

#### 2. Create GitHub Secrets

**Settings → Secrets and variables → Actions → New repository secret**

```
SONAR_TOKEN=sqp_xxx...
SNYK_TOKEN=xxx...
AWS_ACCESS_KEY_ID=xxx...
AWS_SECRET_ACCESS_KEY=xxx...
SLACK_WEBHOOK=https://hooks.slack.com/services/xxx...
```

#### 3. Branch Protection Rules

**Settings → Branches → Add rule**

- Branch name: `main`
- Require pull request reviews: 2 minimum
- Require status checks to pass: ✅ Check all pipeline stages
- Require branches to be up to date: ✅
- Require code review from code owners: ✅

#### 4. First Deployment

```bash
# Create feature branch
git checkout -b feature/test-pipeline

# Make a simple change
echo "# Test" >> README.md

# Commit with signing
git commit -S -m "test: validate CI/CD pipeline"

# Push - This triggers the pipeline
git push origin feature/test-pipeline

# Watch pipeline execution
# GitHub Actions → Workflows → 01-main-cicd-pipeline.yml
```

---

## ⚙️ Configuration

### Pipeline Configuration Files

```
.github/
├── workflows/
│   └── 01-main-cicd-pipeline.yml    # Main pipeline definition
│
ci-cd/
├── compliance/
│   ├── rbi-compliance-check.sh      # RBI validation
│   ├── pci-dss-check.sh             # PCI-DSS v4.0 validation
│   ├── segregation-of-duties-check.sh
│   ├── data-protection-check.sh
│   ├── audit-logging-check.sh
│   └── generate-compliance-report.sh
│
├── scripts/
│   ├── deploy-blue-green.sh         # Blue-green deployment
│   ├── deploy-canary.sh             # Canary deployment
│   ├── automated-rollback.sh        # Instant rollback
│   ├── execute-migrations.sh        # Zero-downtime DB migrations
│   ├── smoke-tests.sh               # Post-deploy validation
│   ├── monitor-deployment.sh        # Deployment monitoring
│   ├── run-e2e-tests.sh            # End-to-end tests
│   └── ... (10+ more scripts)
│
└── security/
    └── full-security-audit.sh       # Comprehensive security audit
```

### Environment Variables

#### GitHub Actions Secrets (Settings → Secrets)

```yaml
SONAR_TOKEN: SonarQube authentication
SNYK_TOKEN: Snyk vulnerability scanning
AWS_ACCESS_KEY_ID: AWS deployment access
AWS_SECRET_ACCESS_KEY: AWS deployment secret
SLACK_WEBHOOK: Slack notifications
PAGERDUTY_KEY: Incident management
```

#### docker-compose.yml Configuration

```yaml
environment:
  SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/novapay_db
  SPRING_DATASOURCE_USERNAME: ${DB_USER}
  SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
  APP_JWT_SECRET: ${JWT_SECRET}
  SPRING_PROFILES_ACTIVE: ${ENVIRONMENT}  # development, staging, production
```

### Customize for Your Environment

#### Update AWS Region
```bash
# .github/workflows/01-main-cicd-pipeline.yml
AWS_REGION: us-east-1  # Change to your region
```

#### Update Docker Registry
```bash
# .github/workflows/01-main-cicd-pipeline.yml
REGISTRY: ghcr.io  # Or your private registry (docker.io, ECR, etc)
```

#### Update Compliance Requirements
```bash
# ci-cd/compliance/rbi-compliance-check.sh
# Modify specific RBI checks based on your requirements

# ci-cd/compliance/pci-dss-check.sh
# Modify specific PCI-DSS checks based on your implementation
```

---

## 🔧 Troubleshooting

### Common Issues

#### Issue 1: SonarQube stage fails (timeout)

**Symptom**: "SonarQube scanner timeout after 5 minutes"

**Solution**:
```bash
# Option 1: Self-hosted SonarQube
docker run -d -p 9000:9000 sonarqube

# Option 2: Increase timeout in pipeline
# .github/workflows/01-main-cicd-pipeline.yml
# Change: -Dsonar.qualitygate.wait=true
# To: Skip this line for initial runs
```

#### Issue 2: Docker build fails ("base image not found")

**Symptom**: "pull access denied for openjdk:21"

**Solution**:
```bash
# Use officially supported images
# Update Dockerfile:
FROM eclipse-temurin:21-jdk-alpine  # Instead of openjdk:21
```

#### Issue 3: Database migration fails

**Symptom**: "ERROR: column already exists"

**Solution**:
```bash
# Check migration idempotency
# Ensure all migrations include "IF NOT EXISTS"

ALTER TABLE transactions 
ADD COLUMN IF NOT EXISTS tracking_id UUID DEFAULT gen_random_uuid();

# Or reset test database
psql -U postgres -d novapay_test -c "DROP TABLE IF EXISTS migration_checkpoints;"
```

#### Issue 4: DAST (ZAP) stage times out

**Symptom**: "ZAP scan running >30 minutes"

**Solution**:
```yaml
# .github/workflows/01-main-cicd-pipeline.yml
# Reduce scan depth and scope
- name: Run OWASP ZAP Scan
  uses: zaproxy/action-full-scan@v0.7.0
  with:
    cmd_options: '-a -r'  # Basic scan, not full
    timeout: '900'        # 15 minutes max
```

#### Issue 5: Canary promotion fails (metrics exceeded)

**Symptom**: "Canary at 5% → error rate 1.2% > threshold 0.5%"

**Solution**:
```bash
# Check what's causing the error
docker logs novapay-canary | tail -50

# If application bug:
# - Fix in code
# - Push new commit
# - Pipeline automatically redeploys

# If resource constraint:
# Update canary resource limits in deploy-canary.sh
# -m 1024m  # Increase from 512m
```

---

## ❓ FAQ

### Q: How often does the pipeline run?

**A**: The pipeline runs automatically on every:
- Push to `main` branch
- Push to `develop` branch
- Push to `release/*` branch
- Pull requests to `main`

Manual trigger available via GitHub Actions UI.

### Q: Can I skip the pipeline for emergency hotfixes?

**A**: Not recommended. However, you can:

```bash
# For critical production hotfixes only:
git commit --allow-empty -m "CRITICAL: Bypass compliance for emergency [hotfix-reason]"
git push

# This triggers pipeline with emergency flag
# Compliance gates still enforced - cannot be skipped
```

### Q: How do I rollback a production deployment?

**Automatic rollback** (happens automatically if deployment fails):
```bash
# Automatic within 30 seconds if:
# - Error rate > 0.5%
# - Latency > 500ms
# - CPU > 80%
# - Memory > 85%
```

**Manual rollback** (if needed):
```bash
bash ci-cd/scripts/automated-rollback.sh
```

### Q: How long does the full pipeline take?

**Typical execution time**:
- Source Control check: 5 min
- Build: 10 min
- SAST: 15 min
- Dependency scanning: 15 min
- Integration tests: 20 min
- DAST: 10 min
- Compliance gates: 10 min
- **Total: ~85-95 minutes**
- **Deployment: +45 min (parallel)**
- **TOTAL TIME: ~2 hours**

### Q: Can I use a different deployment strategy?

**A**: Yes, the pipeline supports:
- ✅ Blue-Green (default, zero-downtime)
- ✅ Canary (gradual, metrics-based)
- ✅ Rolling (traditional, with downtime)

To change, modify `ci-cd/scripts/deploy-*.sh`

### Q: What if compliance gates fail?

**A**: Deployment is automatically blocked:
```
❌ SAST critical issues detected
❌ RBI non-conformance found
❌ PCI-DSS violation flagged
❌ SOD conflict detected
```

**Resolution**:
1. Fix the issue in your code
2. Commit and push
3. Pipeline automatically retests
4. Once all gates pass, deployment proceeds

### Q: How do I add a new compliance check?

**A**: Add to `ci-cd/compliance/` directory:

```bash
# Create new check script
cat > ci-cd/compliance/my-custom-check.sh << 'EOF'
#!/bin/bash
echo "Checking custom requirement..."
if [ -f "path/to/config" ]; then
    echo "✅ PASSED"
    exit 0
else
    echo "❌ VIOLATION"
    exit 1
fi
EOF

# Make executable
chmod +x ci-cd/compliance/my-custom-check.sh

# Add to pipeline (01-main-cicd-pipeline.yml)
# Under compliance-gates job:
- name: Custom Check
  run: bash ci-cd/compliance/my-custom-check.sh
```

### Q: How do I monitor a deployment?

**A**: During deployment:
```bash
# Watch GitHub Actions live
# GitHub → Actions → Workflow run → Live view

# Or check status via CLI
git log --oneline -1
# Commit hash will have ✓ (passed) or ✗ (failed)
```

### Q: Can I test the pipeline locally?

**A**: Yes, using `act` (local GitHub Actions runner):

```bash
# Install act
brew install act  # macOS
# or download from https://github.com/nektos/act

# Run locally
act push -j build

# Limitations: Database and AWS access won't work locally
```

### Q: What's the cost impact?

**A**: 

| Component | Cost | Notes |
|---|---|---|
| GitHub Actions | $0-21 | 2000 min/month free |
| SonarQube | $0-100 | Community or cloud |
| AWS (deployment infra) | $100-500/month | Depends on environment |
| Slack integration | $0 | Included if you have Slack |
| **Total** | **$0-600/month** | Much cheaper than manual ops |

### Q: How do I integrate with my existing monitoring?

**A**: Update pipeline to send metrics:

```yaml
# .github/workflows/01-main-cicd-pipeline.yml

- name: Send to Datadog
  run: |
    curl -X POST https://api.datadoghq.com/api/v1/events \
      -H "DD-API-KEY: ${{ secrets.DATADOG_API_KEY }}" \
      -d '{"title":"Deployment", "text":"NovaPay v1.1.0 deployed"}'

- name: Send to New Relic
  run: |
    curl -X POST https://api.newrelic.com/v2/applications/123/deployments.json \
      -H "X-Api-Key: ${{ secrets.NEWRELIC_KEY }}"
```

### Q: Can I deploy to multiple cloud providers?

**A**: Yes, modify deployment scripts:

```bash
# ci-cd/scripts/deploy-blue-green.sh currently targets AWS
# Can be modified for:
# - Azure (az deployment group create)
# - GCP (gcloud compute)
# - Kubernetes (kubectl apply)
# - On-premises (SSH + script)

# Update script to support multiple providers:
CLOUD_PROVIDER=${1:-aws}  # Default to AWS
case $CLOUD_PROVIDER in
    aws) bash ci-cd/scripts/aws-deploy.sh ;;
    azure) bash ci-cd/scripts/azure-deploy.sh ;;
    gcp) bash ci-cd/scripts/gcp-deploy.sh ;;
esac
```

---

## 📞 Support

**Issues & Questions**:
- GitHub Issues: Create issue in repository
- Slack: #novapay-deployments
- Email: devops@novapay.local
- On-Call: PagerDuty integration

---

**Last Updated**: May 28, 2024  
**Version**: 2.0 (Production-Grade)  
**Status**: ✅ Ready for Production
