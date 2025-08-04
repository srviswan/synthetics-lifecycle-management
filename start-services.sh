#!/bin/bash

# Equity Swaps Microservices Startup Script

echo "🚀 Starting Equity Swaps Microservices..."

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

# Start Trade Capture Service
print_status "Starting Trade Capture Service on port 8081..."
java -jar trade-capture-service/target/trade-capture-service-1.0.0.jar --server.port=8081 > trade-capture.log 2>&1 &
TRADE_CAPTURE_PID=$!
echo $TRADE_CAPTURE_PID > .trade-capture.pid

# Wait for Trade Capture Service to start
sleep 10

# Start Contract Management Service
print_status "Starting Contract Management Service on port 8082..."
java -jar contract-management-service/target/contract-management-service-1.0.0.jar --server.port=8082 > contract-management.log 2>&1 &
CONTRACT_MANAGEMENT_PID=$!
echo $CONTRACT_MANAGEMENT_PID > .contract-management.pid

# Wait for Contract Management Service to start
sleep 10

# Start API Gateway
print_status "Starting API Gateway on port 8080..."
java -jar api-gateway/target/api-gateway-1.0.0.jar --server.port=8080 > api-gateway.log 2>&1 &
API_GATEWAY_PID=$!
echo $API_GATEWAY_PID > .api-gateway.pid

# Wait for API Gateway to start
sleep 15

# Check if services are running
print_status "Checking service health..."

# Check Trade Capture Service
if curl -s http://localhost:8081/api/v1/trades/health > /dev/null 2>&1; then
    print_success "Trade Capture Service is running on port 8081"
else
    echo "❌ Trade Capture Service is not responding"
fi

# Check Contract Management Service
if curl -s http://localhost:8082/api/v1/contracts/health > /dev/null 2>&1; then
    print_success "Contract Management Service is running on port 8082"
else
    echo "❌ Contract Management Service is not responding"
fi

# Check API Gateway
if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
    print_success "API Gateway is running on port 8080"
else
    echo "❌ API Gateway is not responding"
fi

echo ""
echo "📊 Service URLs:"
echo "  Trade Capture Service: http://localhost:8081"
echo "  Contract Management Service: http://localhost:8082"
echo "  API Gateway: http://localhost:8080"
echo ""
echo "🛑 To stop all services, run: ./stop-services.sh"
echo "📝 To view logs, check the .log files in the current directory" 