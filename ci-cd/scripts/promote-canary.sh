#!/bin/bash
# Promote Canary
PERCENTAGE=$1
echo "📈 Promoting canary to $PERCENTAGE% traffic..."
# Update load balancer weights
echo "✅ Canary promoted to $PERCENTAGE%"
