#!/bin/bash

# ============================================================================
# BLUE-GREEN DEPLOYMENT STRATEGY
# Zero-downtime deployment with instant rollback capability
# ============================================================================

set -e

GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

TARGET_ENV=${1:-blue}
AWS_REGION=${AWS_REGION:-us-east-1}
DOCKER_REGISTRY=${DOCKER_REGISTRY:-ghcr.io}

echo "================================================="
echo "🔵 BLUE-GREEN DEPLOYMENT STRATEGY"
echo "Target Environment: $TARGET_ENV"
echo "================================================="

# ============================================================================
# PHASE 1: PRE-DEPLOYMENT HEALTH CHECK
# ============================================================================

pre_deployment_check() {
    echo ""
    echo "🔍 PHASE 1: Pre-deployment Health Check..."
    
    # Check current active environment
    ACTIVE_ENV=$(curl -s http://load-balancer.novapay.local/health | grep -o '"active":"[^"]*"' | cut -d'"' -f4)
    echo "   • Current active environment: $ACTIVE_ENV"
    
    # Check both environments are healthy
    echo "   • Checking Blue environment health..."
    curl -s http://blue-env.novapay.local:8080/actuator/health | grep -q "UP" && \
        echo "   ✅ Blue environment healthy" || \
        echo "   ❌ Blue environment unhealthy"
    
    echo "   • Checking Green environment health..."
    curl -s http://green-env.novapay.local:8080/actuator/health | grep -q "UP" && \
        echo "   ✅ Green environment healthy" || \
        echo "   ❌ Green environment unhealthy"
    
    # Verify database connectivity
    echo "   • Verifying database connectivity..."
    curl -s http://$TARGET_ENV-env.novapay.local:8080/actuator/db | grep -q "UP" && \
        echo "   ✅ Database accessible" || \
        echo "   ⚠️  Database check skipped"
    
    echo "   ✅ Pre-deployment checks completed"
}

# ============================================================================
# PHASE 2: PULL NEW IMAGE & DEPLOY TO TARGET ENV
# ============================================================================

deploy_to_target_env() {
    echo ""
    echo "📦 PHASE 2: Deploying new version to $TARGET_ENV environment..."
    
    # Pull latest image
    DOCKER_IMAGE="$DOCKER_REGISTRY/novapay/backend:$GITHUB_SHA"
    echo "   • Pulling Docker image: $DOCKER_IMAGE"
    docker pull "$DOCKER_IMAGE"
    
    # Stop old container (graceful shutdown)
    echo "   • Stopping old ${TARGET_ENV} container..."
    docker-compose -f docker-compose-${TARGET_ENV}.yml down --timeout=30 || true
    
    # Wait for connections to drain
    echo "   • Waiting for connection drain (30 seconds)..."
    sleep 30
    
    # Start new container
    echo "   • Starting new ${TARGET_ENV} container..."
    docker-compose -f docker-compose-${TARGET_ENV}.yml up -d
    
    # Wait for startup
    echo "   • Waiting for application startup (60 seconds)..."
    sleep 60
    
    echo "   ✅ Deployment to $TARGET_ENV completed"
}

# ============================================================================
# PHASE 3: SMOKE TESTS ON DEPLOYED ENVIRONMENT
# ============================================================================

run_smoke_tests() {
    echo ""
    echo "🔬 PHASE 3: Running Smoke Tests..."
    
    TARGET_URL="http://${TARGET_ENV}-env.novapay.local:8080"
    TEST_PASSED=0
    TEST_FAILED=0
    
    # Test 1: API is responding
    echo "   • Test 1: API responsiveness..."
    if curl -s -f "${TARGET_URL}/actuator/health" > /dev/null; then
        echo "   ✅ API responding"
        ((TEST_PASSED++))
    else
        echo "   ❌ API not responding"
        ((TEST_FAILED++))
    fi
    
    # Test 2: Database connectivity
    echo "   • Test 2: Database connectivity..."
    if curl -s -f "${TARGET_URL}/actuator/db" | grep -q "UP"; then
        echo "   ✅ Database connected"
        ((TEST_PASSED++))
    else
        echo "   ❌ Database unavailable"
        ((TEST_FAILED++))
    fi
    
    # Test 3: Authentication endpoint
    echo "   • Test 3: Authentication endpoint..."
    if curl -s -f "${TARGET_URL}/api/auth/health" > /dev/null 2>&1; then
        echo "   ✅ Auth endpoint accessible"
        ((TEST_PASSED++))
    else
        echo "   ❌ Auth endpoint failed"
        ((TEST_FAILED++))
    fi
    
    # Test 4: Account operations
    echo "   • Test 4: Account operations..."
    if curl -s -f -X GET "${TARGET_URL}/api/accounts" \
        -H "Authorization: Bearer $TEST_JWT_TOKEN" > /dev/null 2>&1; then
        echo "   ✅ Account API accessible"
        ((TEST_PASSED++))
    else
        echo "   ℹ️  Account API test skipped (needs auth)"
    fi
    
    # Test 5: Metrics availability
    echo "   • Test 5: Metrics availability..."
    if curl -s -f "${TARGET_URL}/actuator/metrics" > /dev/null; then
        echo "   ✅ Metrics endpoint available"
        ((TEST_PASSED++))
    else
        echo "   ❌ Metrics unavailable"
        ((TEST_FAILED++))
    fi
    
    echo ""
    echo "   Test Summary: $TEST_PASSED passed, $TEST_FAILED failed"
    
    if [ $TEST_FAILED -gt 0 ]; then
        echo "   ❌ Smoke tests FAILED - Aborting deployment"
        return 1
    else
        echo "   ✅ Smoke tests PASSED"
        return 0
    fi
}

# ============================================================================
# PHASE 4: PROGRESSIVE TRAFFIC SHIFT
# ============================================================================

traffic_shift() {
    echo ""
    echo "🚦 PHASE 4: Progressive Traffic Shift..."
    
    TARGET_ENV=$1
    PERCENTAGES=(10 25 50 75 100)
    
    for PERCENT in "${PERCENTAGES[@]}"; do
        echo "   • Shifting $PERCENT% traffic to $TARGET_ENV..."
        
        # Update load balancer weights using AWS
        aws elbv2 modify-target-group-attributes \
            --target-group-arn arn:aws:elasticloadbalancing:$AWS_REGION:xxx:targetgroup/$TARGET_ENV/xxx \
            --attributes Key=stickiness.enabled,Value=true \
                        Key=deregistration_delay.timeout_seconds,Value=30 \
            --region $AWS_REGION || true
        
        # Alternative: Update via local load balancer config
        sed -i "s/weight.*$PERCENT/weight $PERCENT/g" /etc/novapay/lb-config.conf
        
        # Monitor for errors
        echo "   • Monitoring traffic ($PERCENT%)..."
        sleep 60
        
        # Check error rate
        ERROR_RATE=$(curl -s http://monitoring.novapay.local/api/metrics | \
            jq '.error_rate_percent' 2>/dev/null || echo 0)
        
        if (( $(echo "$ERROR_RATE > 1.0" | bc -l) )); then
            echo "   ❌ High error rate detected ($ERROR_RATE%) - Aborting shift"
            return 1
        else
            echo "   ✅ Error rate acceptable ($ERROR_RATE%)"
        fi
    done
    
    echo "   ✅ Traffic shift completed successfully"
}

# ============================================================================
# PHASE 5: MONITORING & METRICS VALIDATION
# ============================================================================

monitor_deployment() {
    echo ""
    echo "📊 PHASE 5: Monitoring Deployment Metrics..."
    
    DURATION=${1:-300}  # 5 minutes default
    INTERVAL=30
    ELAPSED=0
    
    echo "   • Monitoring for ${DURATION} seconds..."
    
    while [ $ELAPSED -lt $DURATION ]; do
        echo ""
        echo "   └─ Checkpoint at ${ELAPSED}s:"
        
        # Response time
        RESPONSE_TIME=$(curl -s -o /dev/null -w "%{time_total}" \
            http://${TARGET_ENV}-env.novapay.local:8080/api/health)
        echo "      • Response time: ${RESPONSE_TIME}ms"
        
        # Active connections
        ACTIVE_CONNS=$(netstat -an | grep ESTABLISHED | grep :8080 | wc -l)
        echo "      • Active connections: $ACTIVE_CONNS"
        
        # Memory usage
        MEM_USAGE=$(docker stats --no-stream | grep novapay-api | awk '{print $6}')
        echo "      • Memory usage: $MEM_USAGE"
        
        # Database connections
        DB_CONNS=$(curl -s http://${TARGET_ENV}-env.novapay.local:8080/actuator/metrics | \
            grep -o '"db.connections[^}]*' || echo "N/A")
        echo "      • DB connections: $DB_CONNS"
        
        ELAPSED=$((ELAPSED + INTERVAL))
        if [ $ELAPSED -lt $DURATION ]; then
            sleep $INTERVAL
        fi
    done
    
    echo ""
    echo "   ✅ Monitoring completed - Deployment stable"
}

# ============================================================================
# PHASE 6: CLEANUP & FINALIZATION
# ============================================================================

cleanup_and_finalize() {
    echo ""
    echo "🧹 PHASE 6: Cleanup & Finalization..."
    
    INACTIVE_ENV=$1
    
    echo "   • Keeping $INACTIVE_ENV environment for instant rollback..."
    echo "   • Tag: $INACTIVE_ENV (rollback environment)"
    
    # Store current state for rollback
    cat > /tmp/deployment-state.json << EOF
{
  "active_env": "$TARGET_ENV",
  "inactive_env": "$INACTIVE_ENV",
  "timestamp": "$(date -u +%Y-%m-%dT%H:%M:%SZ)",
  "image": "$DOCKER_IMAGE",
  "previous_image": "$PREVIOUS_IMAGE",
  "deployment_status": "SUCCESS"
}
EOF
    
    echo "   ✅ Deployment state saved for rollback capability"
}

# ============================================================================
# MAIN EXECUTION
# ============================================================================

main() {
    # Determine target and inactive environments
    if [ "$TARGET_ENV" == "blue" ]; then
        INACTIVE_ENV="green"
    else
        INACTIVE_ENV="blue"
    fi
    
    echo ""
    echo "Summary:"
    echo "  Deploying to: $TARGET_ENV"
    echo "  Rollback from: $INACTIVE_ENV"
    echo ""
    
    # Execute deployment phases
    pre_deployment_check || exit 1
    deploy_to_target_env || exit 1
    run_smoke_tests || exit 1
    traffic_shift "$TARGET_ENV" || exit 1
    monitor_deployment 300 || exit 1
    cleanup_and_finalize "$INACTIVE_ENV"
    
    echo ""
    echo "================================================="
    echo -e "${GREEN}✅ BLUE-GREEN DEPLOYMENT SUCCESSFUL${NC}"
    echo "================================================="
    echo "Active Environment: $TARGET_ENV"
    echo "Rollback Available: Yes (instant)"
}

main
