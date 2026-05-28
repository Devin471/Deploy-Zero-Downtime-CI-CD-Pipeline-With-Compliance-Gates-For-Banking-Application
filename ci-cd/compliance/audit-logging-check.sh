#!/bin/bash

# Audit Logging Compliance Checks
set -e

GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

echo "📋 Audit Logging Compliance..."

PASSED=0
VIOLATIONS=0

# Check audit table exists
if grep -q "audit_log\|audit_logs" database/01_schema.sql; then
    echo "   ✅ Audit table configured"
    ((PASSED++))
else
    echo "   ❌ VIOLATION: No audit logging table"
    ((VIOLATIONS++))
fi

# Check transaction logging
if grep -rq "audit.*transaction\|transaction.*audit" database/ backend/src; then
    echo "   ✅ Transaction audit logging configured"
    ((PASSED++))
else
    echo "   ⚠️  WARNING: Transaction audit logging not clearly visible"
fi

# Check user action logging
if grep -rq "@Audit\|auditLog\|recordAudit" backend/src/main/java; then
    echo "   ✅ User action logging configured"
    ((PASSED++))
else
    echo "   ⚠️  WARNING: User action logging mechanism not found"
fi

# Check log retention
if grep -rq "retention\|days.*30\|archive" docs/ ci-cd/; then
    echo "   ✅ Log retention policy documented"
    ((PASSED++))
else
    echo "   ⚠️  WARNING: Log retention policy not documented"
fi

if [ $VIOLATIONS -eq 0 ]; then
    echo "✅ Audit logging checks passed"
    exit 0
else
    echo "❌ Audit logging checks failed"
    exit 1
fi
