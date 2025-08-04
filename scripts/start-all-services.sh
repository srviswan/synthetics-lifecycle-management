#!/bin/bash

# Equity Swaps Microservices Platform Startup Script
# This script starts all microservices in the correct order

set -e

echo "🚀 Starting Equity Swaps Microservices Platform..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    print_error "Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    print_error "Maven is not installed. Please install Maven and try again."
    exit 1
fi

# Check if Java 21 is available
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" != "21" ]; then
    print_warning "Java 21 is recommended. Current version: $JAVA_VERSION"
fi

# Start infrastructure services
print_status "Starting infrastructure services..."
docker-compose up -d

# Wait for infrastructure to be ready
print_status "Waiting for infrastructure services to be ready..."
sleep 30

# Check if infrastructure services are running
print_status "Checking infrastructure services..."

# Check PostgreSQL
if docker exec equity-swaps-postgres pg_isready -U postgres > /dev/null 2>&1; then
    print_success "PostgreSQL is ready"
else
    print_error "PostgreSQL is not ready"
    exit 1
fi

# Check Kafka
if docker exec equity-swaps-kafka kafka-topics --bootstrap-server localhost:9092 --list > /dev/null 2>&1; then
    print_success "Kafka is ready"
else
    print_error "Kafka is not ready"
    exit 1
fi

# Check Consul
if curl -s http://localhost:8500/v1/status/leader > /dev/null; then
    print_success "Consul is ready"
else
    print_error "Consul is not ready"
    exit 1
fi

# Build all services
print_status "Building all microservices..."
mvn clean install -DskipTests

# Start services in order
print_status "Starting microservices..."

# 1. Start Reference Data Service first (other services depend on it)
print_status "Starting Reference Data Service..."
mvn spring-boot:run -pl reference-data-service -Dspring-boot.run.jvmArguments="-Dserver.port=8087" &
REFERENCE_DATA_PID=$!
sleep 10

# 2. Start Event Routing Service
print_status "Starting Event Routing Service..."
mvn spring-boot:run -pl event-routing-service -Dspring-boot.run.jvmArguments="-Dserver.port=8088" &
EVENT_ROUTING_PID=$!
sleep 10

# 3. Start Trade Capture Service
print_status "Starting Trade Capture Service..."
mvn spring-boot:run -pl trade-capture-service -Dspring-boot.run.jvmArguments="-Dserver.port=8081" &
TRADE_CAPTURE_PID=$!
sleep 10

# 4. Start Contract Management Service
print_status "Starting Contract Management Service..."
mvn spring-boot:run -pl contract-management-service -Dspring-boot.run.jvmArguments="-Dserver.port=8082" &
CONTRACT_MANAGEMENT_PID=$!
sleep 10

# 5. Start Cashflow Service
print_status "Starting Cashflow Service..."
mvn spring-boot:run -pl cashflow-service -Dspring-boot.run.jvmArguments="-Dserver.port=8083" &
CASHFLOW_PID=$!
sleep 10

# 6. Start Settlement Service
print_status "Starting Settlement Service..."
mvn spring-boot:run -pl settlement-service -Dspring-boot.run.jvmArguments="-Dserver.port=8084" &
SETTLEMENT_PID=$!
sleep 10

# 7. Start Risk Management Service
print_status "Starting Risk Management Service..."
mvn spring-boot:run -pl risk-management-service -Dspring-boot.run.jvmArguments="-Dserver.port=8085" &
RISK_MANAGEMENT_PID=$!
sleep 10

# 8. Start Pricing Service
print_status "Starting Pricing Service..."
mvn spring-boot:run -pl pricing-service -Dspring-boot.run.jvmArguments="-Dserver.port=8086" &
PRICING_PID=$!
sleep 10

# 9. Start Execution Management Service
print_status "Starting Execution Management Service..."
mvn spring-boot:run -pl execution-management-service -Dspring-boot.run.jvmArguments="-Dserver.port=8089" &
EXECUTION_MANAGEMENT_PID=$!
sleep 10

# 10. Start API Gateway last
print_status "Starting API Gateway..."
mvn spring-boot:run -pl api-gateway -Dspring-boot.run.jvmArguments="-Dserver.port=8080" &
API_GATEWAY_PID=$!
sleep 10

# Wait for all services to be ready
print_status "Waiting for all services to be ready..."
sleep 30

# Check service health
print_status "Checking service health..."

SERVICES=(
    "http://localhost:8080/actuator/health"
    "http://localhost:8081/actuator/health"
    "http://localhost:8082/actuator/health"
    "http://localhost:8083/actuator/health"
    "http://localhost:8084/actuator/health"
    "http://localhost:8085/actuator/health"
    "http://localhost:8086/actuator/health"
    "http://localhost:8087/actuator/health"
    "http://localhost:8088/actuator/health"
    "http://localhost:8089/actuator/health"
)

for service in "${SERVICES[@]}"; do
    if curl -s "$service" | grep -q "UP"; then
        print_success "Service is healthy: $service"
    else
        print_warning "Service may not be ready: $service"
    fi
done

# Save PIDs to file for later cleanup
echo "$REFERENCE_DATA_PID $EVENT_ROUTING_PID $TRADE_CAPTURE_PID $CONTRACT_MANAGEMENT_PID $CASHFLOW_PID $SETTLEMENT_PID $RISK_MANAGEMENT_PID $PRICING_PID $EXECUTION_MANAGEMENT_PID $API_GATEWAY_PID" > .service-pids

print_success "🎉 Equity Swaps Microservices Platform is now running!"
echo ""
echo "📊 Service URLs:"
echo "  API Gateway: http://localhost:8080"
echo "  Swagger UI: http://localhost:8080/swagger-ui.html"
echo "  Consul UI: http://localhost:8500"
echo "  Grafana: http://localhost:3000 (admin/admin)"
echo "  Kibana: http://localhost:5601"
echo "  Jaeger: http://localhost:16686"
echo "  Prometheus: http://localhost:9090"
echo ""
echo "🛑 To stop all services, run: ./scripts/stop-all-services.sh"
echo "📝 To view logs, run: ./scripts/view-logs.sh" 