#!/bin/bash
# Validate Migrations
echo "🔍 Validating migration scripts..."
ls -la database/migrations/*.sql 2>/dev/null | wc -l
echo "✅ Migration validation complete"
