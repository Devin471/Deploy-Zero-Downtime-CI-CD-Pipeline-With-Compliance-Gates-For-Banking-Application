#!/bin/bash
# Update Audit Trail
COMMIT_MSG=$1
echo "📋 Updating RBI audit trail..."
echo "Deployment: $COMMIT_MSG at $(date)" >> audit-trail.log
echo "✅ Audit trail updated"
