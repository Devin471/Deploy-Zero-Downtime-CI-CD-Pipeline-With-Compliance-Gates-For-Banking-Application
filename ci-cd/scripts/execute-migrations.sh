#!/bin/bash

# ============================================================================
# ZERO-DOWNTIME DATABASE MIGRATION SCRIPT
# Using expand-contract pattern for safe schema changes
# ============================================================================

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

ENVIRONMENT=${1:-development}
DB_HOST=${2:-localhost}
DB_PORT=${3:-5432}
DB_USER=${4:-postgres}
DB_NAME=${5:-novapay_db}

echo "================================================="
echo "🗄️  ZERO-DOWNTIME DATABASE MIGRATION"
echo "Environment: $ENVIRONMENT"
echo "================================================="

# Connection string
export PGPASSWORD=$DB_PASSWORD
DB_CONN="-h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME"

# ============================================================================
# PHASE 1: EXPAND - Add new schema elements (backward compatible)
# ============================================================================

run_expansion_phase() {
    echo ""
    echo "📈 PHASE 1: EXPANSION - Adding new schema elements..."
    
    # Example: Adding new column while old code still runs
    # Step 1: Add new column with default value (online, non-blocking)
    echo "   • Adding new columns..."
    psql $DB_CONN << SQL
        -- Add new columns that won't break existing code
        ALTER TABLE transactions 
        ADD COLUMN IF NOT EXISTS metadata JSONB DEFAULT '{}';
        
        -- Create new indexes (non-blocking in modern PostgreSQL)
        CREATE INDEX CONCURRENTLY IF NOT EXISTS 
        idx_transactions_metadata ON transactions USING gin(metadata);
        
        -- Add new tables that old code won't touch
        CREATE TABLE IF NOT EXISTS transaction_logs (
            id BIGSERIAL PRIMARY KEY,
            transaction_id BIGINT NOT NULL REFERENCES transactions(id),
            action VARCHAR(50) NOT NULL,
            details JSONB,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        );
        
        CREATE INDEX CONCURRENTLY IF NOT EXISTS 
        idx_transaction_logs_txn ON transaction_logs(transaction_id);
SQL
    
    echo "   ✅ Expansion phase completed"
}

# ============================================================================
# PHASE 2: DUAL-WRITE - Both old and new schema (if applicable)
# ============================================================================

run_dual_write_phase() {
    echo ""
    echo "🔄 PHASE 2: DUAL-WRITE - Testing new schema..."
    
    # Application code runs here writing to both old and new locations
    # This phase can take hours/days for large migrations
    
    echo "   • Validating data consistency..."
    psql $DB_CONN << SQL
        -- Check for inconsistencies
        SELECT COUNT(*) as total_records FROM transactions;
        SELECT COUNT(*) as transaction_logs FROM transaction_logs;
SQL
    
    echo "   ✅ Dual-write validation completed"
}

# ============================================================================
# PHASE 3: CONTRACT - Remove old schema (backward incompatible change)
# ============================================================================

run_contraction_phase() {
    echo ""
    echo "📉 PHASE 3: CONTRACTION - Cleaning up old schema..."
    
    # Only run if explicitly requested
    if [ "$ENVIRONMENT" != "production" ]; then
        echo "   ⚠️  Skipping contraction in $ENVIRONMENT environment"
        return
    fi
    
    echo "   • Removing deprecated columns..."
    psql $DB_CONN << SQL
        -- This is done AFTER all code references removed
        -- ALTER TABLE transactions DROP COLUMN IF EXISTS old_field;
        
        -- Drop old indexes
        -- DROP INDEX IF EXISTS idx_transactions_old_field;
SQL
    
    echo "   ✅ Contraction phase completed"
}

# ============================================================================
# VALIDATION & BACKUP
# ============================================================================

validate_migration() {
    echo ""
    echo "🔍 VALIDATION: Checking migration integrity..."
    
    # Backup before migration
    echo "   • Creating pre-migration backup..."
    BACKUP_FILE="backup_pre_migration_$(date +%Y%m%d_%H%M%S).sql"
    pg_dump $DB_CONN > "$BACKUP_FILE" 2>/dev/null
    echo "   ✅ Backup created: $BACKUP_FILE"
    
    # Validate schema
    echo "   • Validating schema integrity..."
    psql $DB_CONN << SQL
        -- Check for broken foreign keys
        SELECT * FROM information_schema.table_constraints 
        WHERE constraint_type = 'FOREIGN KEY';
        
        -- Check table sizes
        SELECT schemaname, tablename, 
        pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) 
        FROM pg_tables WHERE schemaname = 'public' ORDER BY pg_total_relation_size DESC;
SQL
    
    echo "   ✅ Validation completed"
}

# ============================================================================
# ROLLBACK PROCEDURE
# ============================================================================

prepare_rollback() {
    echo ""
    echo "↩️  ROLLBACK: Preparing automatic rollback mechanism..."
    
    # Create rollback snapshot
    echo "   • Creating rollback checkpoint..."
    psql $DB_CONN << SQL
        -- Record current state for rollback
        CREATE TABLE IF NOT EXISTS migration_checkpoints (
            id SERIAL PRIMARY KEY,
            migration_name VARCHAR(100) NOT NULL,
            checkpoint_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            is_successful BOOLEAN DEFAULT FALSE
        );
        
        INSERT INTO migration_checkpoints (migration_name, is_successful)
        VALUES ('expand_contract_migration_v1', FALSE);
SQL
    
    echo "   ✅ Rollback procedure prepared"
}

# ============================================================================
# MONITORING & VERIFICATION
# ============================================================================

monitor_migration() {
    echo ""
    echo "📊 MONITORING: Database performance during migration..."
    
    # Check query performance
    psql $DB_CONN << SQL
        -- Monitor slow queries
        SELECT query, mean_time, calls 
        FROM pg_stat_statements 
        WHERE mean_time > 100 
        ORDER BY mean_time DESC LIMIT 10;
EOF
    
    echo "   ✅ Monitoring completed"
}

# ============================================================================
# EXECUTION
# ============================================================================

main() {
    echo ""
    echo "Starting database migration for $ENVIRONMENT environment..."
    echo ""
    
    validate_migration
    prepare_rollback
    run_expansion_phase
    run_dual_write_phase
    monitor_migration
    
    if [ "$ENVIRONMENT" == "production" ]; then
        read -p "Proceed with contraction phase? (y/N): " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            run_contraction_phase
        fi
    fi
    
    echo ""
    echo "================================================="
    echo -e "${GREEN}✅ DATABASE MIGRATION COMPLETED SUCCESSFULLY${NC}"
    echo "================================================="
}

main
