#!/bin/bash
# Smoke Tests
set -e

TARGET_URL=${1:-http://localhost:8080}
echo "🔬 Running smoke tests on $TARGET_URL"

# Test 1: Health check
curl -s -f "$TARGET_URL/actuator/health" | jq . && echo "✅ Health check passed"

# Test 2: API readiness
curl -s -f "$TARGET_URL/api/auth/health" && echo "✅ API ready"

# Test 3: Database
curl -s -f "$TARGET_URL/actuator/db" | jq . && echo "✅ Database connected"

echo "✅ All smoke tests passed"
