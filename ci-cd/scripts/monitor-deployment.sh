#!/bin/bash
# Monitor Deployment
echo "📊 Monitoring deployment..."
DURATION=${1:-300}
INTERVAL=30
ELAPSED=0

while [ $ELAPSED -lt $DURATION ]; do
    echo "Checkpoint at ${ELAPSED}s: $(curl -s -o /dev/null -w '%{time_total}' http://localhost:8080/actuator/health)ms"
    ELAPSED=$((ELAPSED + INTERVAL))
    sleep $INTERVAL
done

echo "✅ Monitoring complete"
