# Synthetics Lifecycle Management System

A comprehensive microservices-based system for managing equity swaps lifecycle with dynamic rule engine and autocomplete functionality.

## 🏗️ Architecture

The system consists of multiple microservices:

- **API Gateway** (Port 8080): Central routing and load balancing
- **Trade Capture Service** (Port 8081): Raw trade ingestion and enrichment
- **Contract Management Service** (Port 8082): Contract lifecycle management
        - **Frontend UI** (Port 3001): React-based rule builder with Monaco Editor

## 🚀 Quick Start

### 1. Start Infrastructure Services

```bash
# Start PostgreSQL (if not running)
brew services start postgresql

# Start Kafka (if not running)
brew services start kafka
```

### 2. Start Backend Services

```bash
# Start Trade Capture Service
cd trade-capture-service
mvn spring-boot:run

# Start API Gateway (in another terminal)
cd api-gateway
mvn spring-boot:run
```

### 3. Start Frontend UI

```bash
# Install dependencies
cd frontend
npm install

        # Start React application (runs on port 3001)
        npm start
```

## 🎯 Features

### Dynamic Autocomplete in Rule Builder

The system provides a sophisticated rule builder with dynamic autocomplete functionality:

#### **Reference Data Integration**
- **Symbols**: AAPL, GOOGL, MSFT, AMZN, TSLA, META, NVDA, NFLX, ADBE, CRM
- **Clients**: XYZ, ABC, DEF, GHI, JKL, MNO, PQR, STU, VWX, YZA
- **Markets**: US, EU, UK, JP, AU, CA, CH, SG, HK, IN
- **Currencies**: USD, EUR, GBP, JPY, AUD, CAD, CHF, SGD, HKD, INR
- **Risk Levels**: LOW, MEDIUM, HIGH, CRITICAL
- **Trade Sides**: BUY, SELL

#### **Autocomplete Triggers**
Type the following to see dynamic autocomplete:

- `rawTrade.symbol == "` - Available symbols
- `rawTrade.client == "` - Available clients
- `currentBlotter.currency = "` - Available currencies
- `currentBlotter.riskLevel = "` - Risk levels
- `rawTrade.side == "` - Trade sides

#### **Code Snippets**
The editor provides helpful code snippets:

- `if-client` - If statement for client condition
- `if-symbol` - If statement for symbol condition
- `set-spread` - Set spread value
- `set-fee` - Set fee value
- `log-info` - Log info message
- `return-result` - Return result map

### API Endpoints

#### Reference Data APIs
```bash
# Get all reference data
curl http://localhost:8080/api/v1/reference-data/all

# Get specific reference data
curl http://localhost:8080/api/v1/reference-data/symbols
curl http://localhost:8080/api/v1/reference-data/clients
curl http://localhost:8080/api/v1/reference-data/markets
curl http://localhost:8080/api/v1/reference-data/currencies
curl http://localhost:8080/api/v1/reference-data/risk-levels
curl http://localhost:8080/api/v1/reference-data/trade-sides
```

#### Trade Enrichment APIs
```bash
# Test rule execution
curl -X POST http://localhost:8080/api/v1/trades/enrich/test-rule/DEBUG-TEST-001 \
  -H "Content-Type: application/json" \
  -d '{
    "tradeId": "TEST-001",
    "symbol": "AAPL",
    "quantity": 100,
    "price": 150.50,
    "side": "BUY",
    "tradeDate": "2024-01-15",
    "client": "XYZ",
    "counterparty": "CP001",
    "market": "US"
  }'
```

## 🛠️ Development

### Project Structure
```
synthetics-lifecycle-management/
├── api-gateway/                 # Spring Cloud Gateway
├── trade-capture-service/       # Trade processing and enrichment
├── contract-management-service/ # Contract lifecycle
├── frontend/                   # React UI with Monaco Editor
├── shared/                     # Shared domain models
└── infrastructure/             # Docker and deployment configs
```

### Key Components

#### **ReferenceDataController**
Handles API requests for reference data with fallback to static data when database tables don't exist.

#### **ReferenceDataService**
Provides reference data with search functionality and graceful fallback to static data.

#### **GroovyRuleEditor**
React component with Monaco Editor integration providing:
- Dynamic autocomplete based on reference data
- Context-aware suggestions
- Code snippets for common patterns
- Syntax highlighting for Groovy

#### **RuleBuilder**
Main React component providing:
- Monaco Editor integration
- Reference data display
- Rule testing functionality
- Save/load capabilities

## 🔧 Configuration

### Database
The system uses PostgreSQL with automatic table creation. Reference data tables are optional and the system falls back to static data if they don't exist.

### Kafka
Used for asynchronous trade processing. Topics:
- `raw-trades`: Incoming raw trade messages

### API Gateway
Routes requests to appropriate services:
- `/api/v1/trades/**` → Trade Capture Service
- `/api/v1/reference-data/**` → Trade Capture Service
- `/api/v1/enrichment-rules/**` → Trade Capture Service

## 🎨 UI Features

### Monaco Editor Integration
- **Syntax Highlighting**: Groovy language support
- **IntelliSense**: Context-aware autocomplete
- **Code Snippets**: Predefined templates
- **Error Detection**: Real-time syntax checking

### Material-UI Components
- **Responsive Design**: Works on desktop and mobile
- **Theme Support**: Dark/light mode
- **Loading States**: Progress indicators
- **Error Handling**: User-friendly error messages

## 🚀 Deployment

### Production Build
```bash
# Build frontend
cd frontend
npm run build

# Build backend services
cd ../trade-capture-service
mvn clean package -DskipTests

cd ../api-gateway
mvn clean package -DskipTests
```

### Docker Deployment
```bash
# Build and run with Docker Compose
docker-compose up -d
```

## 📊 Monitoring

### Health Checks
- API Gateway: `http://localhost:8080/actuator/health`
- Trade Capture: `http://localhost:8081/actuator/health`

### Metrics
- Prometheus metrics available at `/actuator/prometheus`
- Circuit breaker metrics for resilience

## 🔒 Security

- CORS enabled for development
- Circuit breakers for fault tolerance
- Input validation on all endpoints
- Secure parameter binding

## 🐛 Troubleshooting

### Common Issues

1. **Port Conflicts**: Ensure ports 8080, 8081, 8082, 3000 are available
2. **Database Connection**: Verify PostgreSQL is running
3. **Kafka Connection**: Ensure Kafka is running on localhost:9092
4. **React App**: Check browser console for JavaScript errors

### Logs
- Trade Capture Service: Check application logs for enrichment rule execution
- API Gateway: Monitor routing and circuit breaker logs
- Frontend: Check browser developer tools for network requests

## 📈 Future Enhancements

- [ ] Real-time rule validation
- [ ] Advanced rule templates
- [ ] Rule versioning and approval workflow
- [ ] Performance optimization for large reference datasets
- [ ] Integration with external reference data providers
- [ ] Advanced security features (authentication, authorization)
- [ ] Real-time collaboration features
- [ ] Advanced analytics and reporting 