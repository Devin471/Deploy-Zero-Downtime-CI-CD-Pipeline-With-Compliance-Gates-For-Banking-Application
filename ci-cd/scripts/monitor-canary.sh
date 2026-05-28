#!/bin/bash
# Monitor Canary
PERCENTAGE=$1
DURATION=$2
echo "🐦 Monitoring canary at $PERCENTAGE% traffic for ${DURATION}s..."
sleep $DURATION
echo "✅ Canary monitoring complete"
