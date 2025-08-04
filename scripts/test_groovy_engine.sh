#!/bin/bash

# Test script for Groovy Rule Engine
# This script demonstrates the enrichment functionality with sample trade data

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Groovy Rule Engine Test Script${NC}"
echo -e "${BLUE}========================================${NC}"

# Configuration
API_BASE_URL="http://localhost:8080/api/v1"
TRADE_CAPTURE_URL="http://localhost:8081/api/v1"

# Check if services are running
echo -e "${YELLOW}Checking if services are running...${NC}"

# Check API Gateway
if curl -s "$API_BASE_URL/trades/health" > /dev/null; then
    echo -e "${GREEN}✓ API Gateway is running${NC}"
else
    echo -e "${RED}✗ API Gateway is not running${NC}"
    echo -e "${YELLOW}Please start the services first${NC}"
    exit 1
fi

# Check Trade Capture Service
if curl -s "$TRADE_CAPTURE_URL/trades/health" > /dev/null; then
    echo -e "${GREEN}✓ Trade Capture Service is running${NC}"
else
    echo -e "${RED}✗ Trade Capture Service is not running${NC}"
    echo -e "${YELLOW}Please start the services first${NC}"
    exit 1
fi

echo -e "\n${BLUE}========================================${NC}"
echo -e "${BLUE}  Testing Groovy Rule Engine${NC}"
echo -e "${BLUE}========================================${NC}"

# Test 1: Enrich a simple trade
echo -e "\n${YELLOW}Test 1: Enriching a simple trade...${NC}"

SAMPLE_TRADE='{
    "tradeId": "TRADE-001",
    "symbol": "AAPL",
    "quantity": 1000,
    "price": 150.50,
    "side": "BUY",
    "tradeDate": "2024-01-15",
    "client": "XYZ",
    "counterparty": "BANK-A",
    "market": "US"
}'

echo "Sample trade data:"
echo "$SAMPLE_TRADE" | jq '.'

echo -e "\nEnriching trade..."
ENRICHMENT_RESULT=$(curl -s -X POST "$API_BASE_URL/trades/enrich" \
    -H "Content-Type: application/json" \
    -d "$SAMPLE_TRADE")

echo "Enrichment result:"
echo "$ENRICHMENT_RESULT" | jq '.'

# Test 2: Test specific rule
echo -e "\n${YELLOW}Test 2: Testing specific rule (GROOVY-SPREAD-001)...${NC}"

echo "Testing spread calculation rule..."
RULE_TEST_RESULT=$(curl -s -X POST "$API_BASE_URL/trades/enrich/test-rule/GROOVY-SPREAD-001" \
    -H "Content-Type: application/json" \
    -d "$SAMPLE_TRADE")

echo "Rule test result:"
echo "$RULE_TEST_RESULT" | jq '.'

# Test 3: Enrich trade with different client
echo -e "\n${YELLOW}Test 3: Enriching trade with ABC client...${NC}"

ABC_TRADE='{
    "tradeId": "TRADE-002",
    "symbol": "MSFT",
    "quantity": 500,
    "price": 300.00,
    "side": "SELL",
    "tradeDate": "2024-01-15",
    "client": "ABC",
    "counterparty": "BANK-B",
    "market": "EU"
}'

echo "ABC trade data:"
echo "$ABC_TRADE" | jq '.'

echo -e "\nEnriching ABC trade..."
ABC_ENRICHMENT_RESULT=$(curl -s -X POST "$API_BASE_URL/trades/enrich" \
    -H "Content-Type: application/json" \
    -d "$ABC_TRADE")

echo "ABC enrichment result:"
echo "$ABC_ENRICHMENT_RESULT" | jq '.'

# Test 4: Enrich large trade (high risk)
echo -e "\n${YELLOW}Test 4: Enriching large trade (high risk)...${NC}"

LARGE_TRADE='{
    "tradeId": "TRADE-003",
    "symbol": "GOOGL",
    "quantity": 10000,
    "price": 2500.00,
    "side": "BUY",
    "tradeDate": "2024-01-15",
    "client": "DEF",
    "counterparty": "BANK-C",
    "market": "US"
}'

echo "Large trade data:"
echo "$LARGE_TRADE" | jq '.'

echo -e "\nEnriching large trade..."
LARGE_ENRICHMENT_RESULT=$(curl -s -X POST "$API_BASE_URL/trades/enrich" \
    -H "Content-Type: application/json" \
    -d "$LARGE_TRADE")

echo "Large trade enrichment result:"
echo "$LARGE_ENRICHMENT_RESULT" | jq '.'

# Test 5: Get enrichment statistics
echo -e "\n${YELLOW}Test 5: Getting enrichment statistics...${NC}"

STATS_RESULT=$(curl -s "$API_BASE_URL/trades/enrich/statistics")

echo "Enrichment statistics:"
echo "$STATS_RESULT" | jq '.'

# Test 6: Clear cache
echo -e "\n${YELLOW}Test 6: Clearing rule cache...${NC}"

CACHE_RESULT=$(curl -s -X POST "$API_BASE_URL/trades/enrich/clear-cache")

echo "Cache clear result:"
echo "$CACHE_RESULT" | jq '.'

echo -e "\n${BLUE}========================================${NC}"
echo -e "${BLUE}  Test Summary${NC}"
echo -e "${BLUE}========================================${NC}"

echo -e "${GREEN}✓ Groovy Rule Engine tests completed${NC}"
echo -e "${YELLOW}Check the results above to verify:${NC}"
echo -e "  • Spread calculation based on client/market/side"
echo -e "  • Fee calculation based on notional and client tier"
echo -e "  • Schedule generation for payment and reset dates"
echo -e "  • Risk level assignment based on trade size"
echo -e "  • Currency assignment based on market"
echo -e "  • Rule execution statistics and cache management"

echo -e "\n${BLUE}========================================${NC}"
echo -e "${BLUE}  Next Steps${NC}"
echo -e "${BLUE}========================================${NC}"

echo -e "${YELLOW}To explore further:${NC}"
echo -e "  • Load the example Groovy rules: ./scripts/example_groovy_rules.sql"
echo -e "  • Test different trade scenarios"
echo -e "  • Monitor rule execution performance"
echo -e "  • Add more complex business logic to rules"
echo -e "  • Implement security restrictions for production"

echo -e "\n${GREEN}Groovy Rule Engine implementation complete!${NC}" 