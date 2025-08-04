#!/bin/bash

# Script to load predefined Economic and Non-Economic Enrichment Rules
# This script executes the SQL script to populate the enrichment_rule_definitions table

# Configuration
DB_NAME="trade_capture_db"
DB_USER="postgres"
DB_HOST="localhost"
DB_PORT="5432"
SQL_FILE="scripts/insert_enrichment_rules.sql"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Enrichment Rules Data Loader${NC}"
echo -e "${BLUE}========================================${NC}"

# Check if PostgreSQL is running
echo -e "${YELLOW}Checking PostgreSQL connection...${NC}"
if ! pg_isready -h $DB_HOST -p $DB_PORT -U $DB_USER > /dev/null 2>&1; then
    echo -e "${RED}Error: PostgreSQL is not running or not accessible${NC}"
    echo -e "${YELLOW}Please ensure PostgreSQL is running on $DB_HOST:$DB_PORT${NC}"
    exit 1
fi

# Check if database exists
echo -e "${YELLOW}Checking if database '$DB_NAME' exists...${NC}"
if ! psql -h $DB_HOST -p $DB_PORT -U $DB_USER -lqt | cut -d \| -f 1 | grep -qw $DB_NAME; then
    echo -e "${RED}Error: Database '$DB_NAME' does not exist${NC}"
    echo -e "${YELLOW}Please create the database first:${NC}"
    echo -e "${YELLOW}  createdb -h $DB_HOST -p $DB_PORT -U $DB_USER $DB_NAME${NC}"
    exit 1
fi

# Check if SQL file exists
if [ ! -f "$SQL_FILE" ]; then
    echo -e "${RED}Error: SQL file '$SQL_FILE' not found${NC}"
    exit 1
fi

# Ask for confirmation
echo -e "${YELLOW}This will insert predefined enrichment rules into the database.${NC}"
echo -e "${YELLOW}Rules to be inserted:${NC}"
echo -e "${BLUE}  Economic Rules (5):${NC}"
echo -e "    - Client Spread Calculation Rule"
echo -e "    - Market Price Validation Rule"
echo -e "    - Initial Margin Calculation Rule"
echo -e "    - Transaction Fee Calculation Rule"
echo -e "    - FX Rate Application Rule"
echo -e "${BLUE}  Non-Economic Rules (5):${NC}"
echo -e "    - Payment Schedule Generation Rule"
echo -e "    - Equity Leg Structure Rule"
echo -e "    - Counterparty Credit Check Rule"
echo -e "    - Reference Data Enrichment Rule"
echo -e "    - Regulatory Compliance Check Rule"

read -p "Do you want to continue? (y/N): " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo -e "${YELLOW}Operation cancelled.${NC}"
    exit 0
fi

# Execute the SQL script
echo -e "${YELLOW}Executing SQL script...${NC}"
if psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME -f "$SQL_FILE"; then
    echo -e "${GREEN}Successfully loaded enrichment rules!${NC}"
    
    # Display summary
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}  Summary${NC}"
    echo -e "${BLUE}========================================${NC}"
    echo -e "${GREEN}✓ Total Rules: 10${NC}"
    echo -e "${GREEN}✓ Economic Rules: 5${NC}"
    echo -e "${GREEN}✓ Non-Economic Rules: 5${NC}"
    echo -e "${GREEN}✓ All rules set to ACTIVE status${NC}"
    echo -e "${GREEN}✓ Risk levels: LOW (3), MEDIUM (4), HIGH (2), CRITICAL (1)${NC}"
    echo -e "${GREEN}✓ Approval levels: TRADER (3), SENIOR_TRADER (2), RISK_MANAGER (3), CHIEF_RISK_OFFICER (1), COMPLIANCE_OFFICER (1)${NC}"
    
    echo -e "${BLUE}========================================${NC}"
    echo -e "${YELLOW}You can now test the rules using the API endpoints:${NC}"
    echo -e "${BLUE}  - GET /api/v1/enrichment-rules/economic${NC}"
    echo -e "${BLUE}  - GET /api/v1/enrichment-rules/non-economic${NC}"
    echo -e "${BLUE}  - GET /api/v1/enrichment-rules/statistics${NC}"
    echo -e "${BLUE}========================================${NC}"
else
    echo -e "${RED}Error: Failed to execute SQL script${NC}"
    exit 1
fi 