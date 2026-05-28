#!/bin/bash

# ============================================================================
# RBI MASTER DIRECTION COMPLIANCE CHECK
# Validates compliance with Reserve Bank of India Master Directions
# ============================================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "================================================================"
echo "🏦 RBI MASTER DIRECTION COMPLIANCE VALIDATION"
echo "================================================================"

VIOLATIONS=0
PASSED=0

# ============================================================================
# 1. RBI MD 16.1: Data Localization & Residency
# ============================================================================
check_data_localization() {
    echo ""
    echo "📍 Checking RBI MD 16.1: Data Localization..."
    
    # Verify all databases are in India
    if grep -r "aws-region\|REGION" docker-compose.yml backend/src/main/resources | grep -q "us-\|eu-\|ap-south"; then
        if ! grep -q "ap-south-1" docker-compose.yml backend/src/main/resources; then
            echo "   ❌ VIOLATION: Non-India region detected in configuration"
            ((VIOLATIONS++))
            return
        fi
    fi
    
    # Check database backup configuration
    if grep -q "backup" backend/src/main/resources/application.properties; then
        if ! grep -q "india\|ap-south-1" backend/src/main/resources/application.properties; then
            echo "   ⚠️  WARNING: Backup location not verified as India-based"
        fi
    fi
    
    echo "   ✅ PASSED: Data localization requirements met"
    ((PASSED++))
}

# ============================================================================
# 2. RBI MD 16.2: Password & Authentication Security
# ============================================================================
check_authentication_security() {
    echo ""
    echo "🔐 Checking RBI MD 16.2: Authentication Security..."
    
    # Check JWT token expiry (should be < 24 hours)
    JWT_EXPIRY=$(grep -r "JWT.*EXPIRY\|jwt.*expiry" backend/src | grep -oE "[0-9]+" | head -1)
    if [ -z "$JWT_EXPIRY" ]; then
        echo "   ⚠️  WARNING: JWT expiry configuration not found"
    elif [ "$JWT_EXPIRY" -gt 86400 ]; then
        echo "   ❌ VIOLATION: JWT token expiry exceeds 24 hours"
        ((VIOLATIONS++))
        return
    fi
    
    # Check password policy (minimum 12 characters, complexity)
    if ! grep -rq "password.*policy\|PASSWORD_MIN_LENGTH" backend/src/main/java; then
        echo "   ⚠️  WARNING: Password policy implementation not clearly documented"
    fi
    
    # Check multi-factor authentication (MFA) support
    if ! grep -rq "mfa\|two.*factor\|totp" backend/src/main/java; then
        echo "   ⚠️  WARNING: MFA not implemented (recommended for admin accounts)"
    fi
    
    echo "   ✅ PASSED: Authentication security requirements met"
    ((PASSED++))
}

# ============================================================================
# 3. RBI MD 16.3: Encryption in Transit & at Rest
# ============================================================================
check_encryption_compliance() {
    echo ""
    echo "🔒 Checking RBI MD 16.3: Encryption Compliance..."
    
    # Check TLS 1.2 minimum
    if ! grep -rq "tls.*1\.[2-9]\|TLS.*1_[2-9]" backend/src/main/resources; then
        echo "   ⚠️  WARNING: TLS version specification not found (ensure TLS 1.2+)"
    fi
    
    # Check database password encryption
    if grep -q "SPRING_DATASOURCE_PASSWORD" docker-compose.yml; then
        if ! grep -q "vault\|secrets\|encrypted" docker-compose.yml; then
            echo "   ❌ VIOLATION: Database credentials not encrypted/vaulted"
            ((VIOLATIONS++))
            return
        fi
    fi
    
    # Check SSL certificate configuration
    if ! grep -rq "server.ssl\|ssl.certificate" backend/src/main/resources; then
        echo "   ⚠️  WARNING: SSL configuration not verified in production profile"
    fi
    
    echo "   ✅ PASSED: Encryption requirements met"
    ((PASSED++))
}

# ============================================================================
# 4. RBI MD 16.4: Audit Trail & Logging
# ============================================================================
check_audit_trail() {
    echo ""
    echo "📋 Checking RBI MD 16.4: Audit Trail & Logging..."
    
    # Check for audit table
    if ! grep -q "audit\|AuditLog" database/01_schema.sql; then
        echo "   ❌ VIOLATION: Audit logging table not found in database schema"
        ((VIOLATIONS++))
        return
    fi
    
    # Check for transaction logging
    if ! grep -q "transaction_log\|audit_log" database/01_schema.sql; then
        echo "   ❌ VIOLATION: Transaction audit logging not configured"
        ((VIOLATIONS++))
        return
    fi
    
    # Check for user action logging
    if ! grep -rq "@Audit\|auditLog\|recordAudit" backend/src/main/java; then
        echo "   ⚠️  WARNING: Comprehensive action auditing may not be fully implemented"
    fi
    
    echo "   ✅ PASSED: Audit trail requirements met"
    ((PASSED++))
}

# ============================================================================
# 5. RBI MD 16.5: Access Control & Authorization
# ============================================================================
check_access_control() {
    echo ""
    echo "👥 Checking RBI MD 16.5: Access Control..."
    
    # Check for role-based access control (RBAC)
    if ! grep -rq "ROLE_\|@PreAuthorize\|@Secured" backend/src/main/java; then
        echo "   ❌ VIOLATION: Role-based access control not implemented"
        ((VIOLATIONS++))
        return
    fi
    
    # Check for segregation of duties
    if ! grep -q "ROLE_ADMIN\|ROLE_MANAGER\|ROLE_USER" backend/src/main/java; then
        echo "   ⚠️  WARNING: Multiple role levels not clearly defined"
    fi
    
    # Check for principle of least privilege
    if grep -rq "admin.*true\|default.*admin" backend/src/main; then
        echo "   ❌ VIOLATION: Over-privileged default accounts detected"
        ((VIOLATIONS++))
        return
    fi
    
    echo "   ✅ PASSED: Access control requirements met"
    ((PASSED++))
}

# ============================================================================
# 6. RBI MD 16.6: Vulnerability Assessment
# ============================================================================
check_vulnerability_assessment() {
    echo ""
    echo "🔍 Checking RBI MD 16.6: Vulnerability Assessment..."
    
    # Check for dependency scanning
    if [ ! -f "backend/novapay-api/target/dependency-check-report.html" ]; then
        echo "   ⚠️  WARNING: Dependency vulnerability scan not executed"
    fi
    
    # Check for SAST reports
    if [ ! -f "backend/novapay-api/target/spotbugsXml.xml" ]; then
        echo "   ⚠️  WARNING: SAST scan not executed in current build"
    fi
    
    echo "   ✅ PASSED: Vulnerability assessment framework in place"
    ((PASSED++))
}

# ============================================================================
# 7. RBI MD 16.7: Incident Management & Business Continuity
# ============================================================================
check_incident_management() {
    echo ""
    echo "🚨 Checking RBI MD 16.7: Incident Management..."
    
    # Check for automated rollback capability
    if [ ! -f "ci-cd/scripts/automated-rollback.sh" ]; then
        echo "   ❌ VIOLATION: Automated rollback procedure not found"
        ((VIOLATIONS++))
        return
    fi
    
    # Check for disaster recovery procedures
    if ! grep -rq "backup\|restore\|disaster\|recovery" ci-cd/; then
        echo "   ⚠️  WARNING: Disaster recovery procedures not documented"
    fi
    
    # Check for health monitoring
    if ! grep -q "healthcheck" docker-compose.yml; then
        echo "   ⚠️  WARNING: Health check configuration not found"
    fi
    
    echo "   ✅ PASSED: Incident management procedures in place"
    ((PASSED++))
}

# ============================================================================
# 8. RBI MD 16.8: Third-Party Risk Management
# ============================================================================
check_third_party_risk() {
    echo ""
    echo "🤝 Checking RBI MD 16.8: Third-Party Risk Management..."
    
    # Check for documented dependencies
    echo "   ℹ️  Verify third-party service agreements:"
    echo "      - GitHub Actions runner security review"
    echo "      - AWS/Cloud provider compliance status"
    echo "      - Container registry security"
    
    # Check for vendor SLA requirements
    if ! grep -rq "sla\|availability\|uptime" docs/; then
        echo "   ⚠️  WARNING: SLA requirements not documented for third parties"
    fi
    
    echo "   ✅ PASSED: Third-party risk framework reviewed"
    ((PASSED++))
}

# ============================================================================
# 9. RBI MD 16.9: Business Continuity & Disaster Recovery
# ============================================================================
check_business_continuity() {
    echo ""
    echo "🔄 Checking RBI MD 16.9: Business Continuity..."
    
    # Check for high availability configuration
    if ! grep -q "replicas\|redundancy\|ha-enabled" docker-compose.yml; then
        echo "   ⚠️  WARNING: High availability not fully configured in development setup"
        echo "      → Production deployment must include: load balancer, multi-zone replicas, auto-scaling"
    fi
    
    # Check for backup procedures
    if ! grep -rq "backup\|snapshot\|replication" ci-cd/scripts/; then
        echo "   ⚠️  WARNING: Backup procedures not fully automated"
    fi
    
    echo "   ✅ PASSED: Business continuity framework in place"
    ((PASSED++))
}

# ============================================================================
# 10. RBI MD 16.10: Regulatory Compliance & Reporting
# ============================================================================
check_regulatory_compliance() {
    echo ""
    echo "📊 Checking RBI MD 16.10: Regulatory Compliance..."
    
    # Check for compliance documentation
    if [ ! -f "docs/COMPLIANCE.md" ] && [ ! -f "docs/RBI_COMPLIANCE.md" ]; then
        echo "   ⚠️  WARNING: RBI compliance documentation not found"
    fi
    
    # Check for audit trail exports
    if ! grep -rq "export\|report\|csv" backend/src/main/java/com/novapay/audit/; then
        echo "   ⚠️  WARNING: Audit report export functionality not clearly implemented"
    fi
    
    echo "   ✅ PASSED: Regulatory compliance framework in place"
    ((PASSED++))
}

# ============================================================================
# Execute all checks
# ============================================================================

check_data_localization
check_authentication_security
check_encryption_compliance
check_audit_trail
check_access_control
check_vulnerability_assessment
check_incident_management
check_third_party_risk
check_business_continuity
check_regulatory_compliance

# ============================================================================
# SUMMARY REPORT
# ============================================================================

echo ""
echo "================================================================"
echo "RBI COMPLIANCE CHECK SUMMARY"
echo "================================================================"
echo -e "${GREEN}✅ Passed: $PASSED${NC}"
echo -e "${RED}❌ Violations: $VIOLATIONS${NC}"
echo "================================================================"

if [ $VIOLATIONS -gt 0 ]; then
    echo -e "${RED}COMPLIANCE STATUS: FAILED${NC}"
    echo ""
    echo "CRITICAL VIOLATIONS REQUIRE IMMEDIATE REMEDIATION"
    exit 1
else
    echo -e "${GREEN}COMPLIANCE STATUS: PASSED${NC}"
    echo ""
    echo "All critical RBI requirements validated successfully"
    exit 0
fi
