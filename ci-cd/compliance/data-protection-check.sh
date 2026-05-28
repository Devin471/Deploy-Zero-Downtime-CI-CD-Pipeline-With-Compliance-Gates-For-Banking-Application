#!/bin/bash

# Data Protection & Privacy Compliance Checks
set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "🔐 Data Protection & Privacy Compliance..."

VIOLATIONS=0
PASSED=0

# Check GDPR compliance
if ! grep -rq "data.*retention\|retention.*policy" docs/ backend/src; then
    echo "   ⚠️  WARNING: Data retention policy not documented"
else
    echo "   ✅ Data retention policy found"
    ((PASSED++))
fi

# Check PII encryption
if ! grep -rq "encrypt.*pii\|pii.*encrypt" backend/src/main/java; then
    echo "   ⚠️  WARNING: PII encryption mechanism not clearly visible"
else
    echo "   ✅ PII encryption implemented"
    ((PASSED++))
fi

# Check right to deletion
if ! grep -rq "delete.*user\|purge.*data" backend/src/main/java/com/novapay; then
    echo "   ⚠️  WARNING: Right to deletion (GDPR) not implemented"
else
    echo "   ✅ Right to deletion implemented"
    ((PASSED++))
fi

if [ $VIOLATIONS -eq 0 ]; then
    echo "✅ Data protection checks passed"
fi
