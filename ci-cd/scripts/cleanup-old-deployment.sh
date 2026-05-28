#!/bin/bash
# Cleanup old deployment
ENV=$1
echo "🧹 Cleaning up $ENV environment..."
docker-compose -f docker-compose-${ENV}.yml down || true
echo "✅ Cleanup complete"
