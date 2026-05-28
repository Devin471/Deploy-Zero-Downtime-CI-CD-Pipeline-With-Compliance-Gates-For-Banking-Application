#!/bin/bash

# Automated Rollback Script
set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
NC='\033[0m'

echo "================================================="
echo "↩️  AUTOMATED ROLLBACK INITIATED"
echo "================================================="

# Read deployment state
if [ -f /tmp/deployment-state.json ]; then
    ACTIVE_ENV=$(jq -r '.active_env' /tmp/deployment-state.json)
    INACTIVE_ENV=$(jq -r '.inactive_env' /tmp/deployment-state.json)
    PREVIOUS_IMAGE=$(jq -r '.previous_image' /tmp/deployment-state.json)
else
    echo "No deployment state found. Unable to rollback."
    exit 1
fi

echo "Rolling back from: $ACTIVE_ENV to: $INACTIVE_ENV"

# Switch traffic back
echo ""
echo "🔄 Switching traffic back to $INACTIVE_ENV..."
sed -i "s/weight.*100/weight 0/g" /etc/novapay/lb-config.conf
sed -i "s/weight.*0/weight 100/g" /etc/novapay/lb-config.conf
sleep 10

# Verify rollback
if curl -s -f http://${INACTIVE_ENV}-env.novapay.local:8080/actuator/health > /dev/null; then
    echo -e "${GREEN}✅ ROLLBACK SUCCESSFUL${NC}"
    echo "Traffic restored to $INACTIVE_ENV"
else
    echo "⚠️  Rollback verification failed"
fi

# Update state
jq '.deployment_status = "ROLLED_BACK"' /tmp/deployment-state.json > /tmp/deployment-state-backup.json
mv /tmp/deployment-state-backup.json /tmp/deployment-state.json
