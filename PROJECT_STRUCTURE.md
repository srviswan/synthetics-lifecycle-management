# Equity Swaps Microservices Platform - Project Structure

## 📁 Complete Project Structure

```
equity-swaps-microservices/
├── 📄 README.md                           # Main project documentation
├── 📄 pom.xml                             # Parent POM with dependency management
├── 📄 docker-compose.yml                  # Infrastructure services
├── 📄 PROJECT_STRUCTURE.md                # This file
│
├── 📁 shared/                             # Shared libraries and utilities
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/shared/
│       ├── 📁 cdm/                        # CDM (Common Domain Model) classes
│       │   ├── 📄 CDMEvent.java           # Base CDM event class
│       │   ├── 📄 CDMEventType.java       # CDM event types enum
│       │   └── 📄 ResetEvent.java         # Critical ResetEvent class
│       ├── 📁 config/                     # Shared configurations
│       ├── 📁 dto/                        # Shared DTOs
│       ├── 📁 exception/                  # Shared exceptions
│       ├── 📁 util/                       # Shared utilities
│       └── 📁 validation/                 # Shared validators
│
├── 📁 api-gateway/                        # API Gateway Service (Port: 8080)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/gateway/
│       ├── 📄 ApiGatewayApplication.java
│       ├── 📁 config/                     # Gateway configurations
│       ├── 📁 filter/                     # Request/Response filters
│       ├── 📁 security/                   # Security configurations
│       └── 📁 fallback/                   # Circuit breaker fallbacks
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 trade-capture-service/              # Trade Capture & Enrichment (Port: 8081)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/tradecapture/
│       ├── 📄 TradeCaptureApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 repository/                 # Data access layer
│       ├── 📁 validation/                 # Trade validation rules
│       ├── 📁 enrichment/                 # Trade enrichment rules
│       ├── 📁 transformation/             # Cash to derivative transformation
│       └── 📁 event/                      # Event publishing
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 contract-management-service/        # Contract & Position Management (Port: 8082)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/contractmanagement/
│       ├── 📄 ContractManagementApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 repository/                 # Data access layer
│       ├── 📁 strategy/                   # Lot closing strategies
│       ├── 📁 cache/                      # Position caching
│       └── 📁 event/                      # Event publishing
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 cashflow-service/                   # Cashflow Generation (Port: 8083)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/cashflow/
│       ├── 📄 CashflowApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 repository/                 # Data access layer
│       ├── 📁 calculation/                # Cashflow calculations
│       ├── 📁 schedule/                   # Payment scheduling
│       └── 📁 event/                      # Event publishing
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 settlement-service/                 # Settlement Processing (Port: 8084)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/settlement/
│       ├── 📄 SettlementApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 repository/                 # Data access layer
│       ├── 📁 instruction/                # Settlement instructions
│       ├── 📁 payment/                    # Payment processing
│       └── 📁 event/                      # Event publishing
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 risk-management-service/            # Risk Management (Port: 8085)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/riskmanagement/
│       ├── 📄 RiskManagementApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 repository/                 # Data access layer
│       ├── 📁 calculation/                # Risk calculations
│       ├── 📁 limit/                      # Risk limits
│       ├── 📁 stress/                     # Stress testing
│       └── 📁 event/                      # Event publishing
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 pricing-service/                    # Pricing & Valuation (Port: 8086)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/pricing/
│       ├── 📄 PricingApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 repository/                 # Data access layer
│       ├── 📁 calculation/                # Pricing calculations
│       ├── 📁 model/                      # Pricing models
│       ├── 📁 marketdata/                 # Market data handling
│       └── 📁 event/                      # Event publishing
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 reference-data-service/             # Reference Data Management (Port: 8087)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/referencedata/
│       ├── 📄 ReferenceDataApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 repository/                 # Data access layer
│       ├── 📁 instrument/                 # Instrument data
│       ├── 📁 counterparty/               # Counterparty data
│       ├── 📁 venue/                      # Venue data
│       └── 📁 event/                      # Event publishing
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 event-routing-service/              # Event Routing & Orchestration (Port: 8088)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/eventrouting/
│       ├── 📄 EventRoutingApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 router/                     # Event routing logic
│       ├── 📁 transformer/                # Event transformation
│       ├── 📁 correlation/                # Event correlation
│       └── 📁 event/                      # Event handling
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 execution-management-service/       # Execution Management (Port: 8089)
│   ├── 📄 pom.xml
│   └── 📁 src/main/java/com/synthetics/equityswap/executionmanagement/
│       ├── 📄 ExecutionManagementApplication.java
│       ├── 📁 controller/                 # REST controllers
│       ├── 📁 service/                    # Business logic
│       ├── 📁 model/                      # Domain models
│       ├── 📁 repository/                 # Data access layer
│       ├── 📁 orchestrator/               # Execution orchestration
│       ├── 📁 state/                      # Execution state management
│       ├── 📁 failure/                    # Failure handling
│       └── 📁 event/                      # Event publishing
│   └── 📁 src/main/resources/
│       └── 📄 application.yml
│
├── 📁 infrastructure/                     # Infrastructure configuration
│   ├── 📁 prometheus/                     # Prometheus configuration
│   │   └── 📄 prometheus.yml
│   ├── 📁 grafana/                        # Grafana configuration
│   │   └── 📁 provisioning/
│   ├── 📁 logstash/                       # Logstash configuration
│   │   ├── 📄 logstash.yml
│   │   └── 📁 pipeline/
│   ├── 📁 kibana/                         # Kibana configuration
│   │   └── 📄 kibana.yml
│   └── 📁 init-scripts/                   # Database initialization scripts
│
├── 📁 scripts/                            # Utility scripts
│   ├── 📄 start-all-services.sh          # Start all services
│   ├── 📄 stop-all-services.sh           # Stop all services
│   ├── 📄 view-logs.sh                   # View service logs
│   ├── 📄 run-migrations.sh              # Run database migrations
│   └── 📄 health-check.sh                # Health check script
│
├── 📁 docs/                               # Documentation
│   ├── 📁 api/                           # API documentation
│   ├── 📁 architecture/                  # Architecture diagrams
│   ├── 📁 deployment/                    # Deployment guides
│   └── 📁 postman/                       # Postman collections
│
└── 📁 k8s/                               # Kubernetes manifests
    ├── 📁 api-gateway/
    ├── 📁 trade-capture-service/
    ├── 📁 contract-management-service/
    ├── 📁 cashflow-service/
    ├── 📁 settlement-service/
    ├── 📁 risk-management-service/
    ├── 📁 pricing-service/
    ├── 📁 reference-data-service/
    ├── 📁 event-routing-service/
    ├── 📁 execution-management-service/
    └── 📁 infrastructure/
```

## 🏗️ Service Architecture

### **Service Dependencies**
```
Reference Data Service (8087)
    ↓
Event Routing Service (8088)
    ↓
Trade Capture Service (8081)
    ↓
Contract Management Service (8082)
    ↓
Cashflow Service (8083)
    ↓
Settlement Service (8084)
    ↓
Risk Management Service (8085)
    ↓
Pricing Service (8086)
    ↓
Execution Management Service (8089)
    ↓
API Gateway (8080)
```

### **Database Assignments**
- **PostgreSQL**: Trade Capture, Contract Management, Cashflow, Settlement, Reference Data
- **TimescaleDB**: Position Management (time-series data)
- **ClickHouse**: Risk Management, Analytics
- **Redis**: Caching, Session Management

### **Event Topics**
- `trade-events`: Trade capture and validation events
- `contract-events`: Contract lifecycle events
- `position-events`: Position update events
- `cashflow-events`: Cashflow generation events
- `settlement-events`: Settlement processing events
- `risk-events`: Risk calculation events
- `pricing-events`: Pricing and valuation events
- `reference-events`: Reference data update events

## 🚀 Quick Start Commands

```bash
# Start infrastructure
docker-compose up -d

# Build all services
mvn clean install

# Start all services
./scripts/start-all-services.sh

# Stop all services
./scripts/stop-all-services.sh

# View logs
./scripts/view-logs.sh

# Health check
./scripts/health-check.sh
```

## 📊 Monitoring URLs

- **API Gateway**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Consul UI**: http://localhost:8500
- **Grafana**: http://localhost:3000 (admin/admin)
- **Kibana**: http://localhost:5601
- **Jaeger**: http://localhost:16686
- **Prometheus**: http://localhost:9090

## 🔧 Development

### **Building Individual Services**
```bash
# Build specific service
mvn clean install -pl trade-capture-service

# Run specific service
mvn spring-boot:run -pl trade-capture-service
```

### **Running Tests**
```bash
# Run all tests
mvn test

# Run specific service tests
mvn test -pl contract-management-service
```

### **Database Migrations**
```bash
# Run migrations for all services
./scripts/run-migrations.sh

# Run migrations for specific service
./scripts/run-migrations.sh contract-management-service
```

## 📈 Performance Considerations

### **High-Volume Position Management**
- **Target**: 800K+ positions from 80K+ contracts
- **Database**: TimescaleDB for time-series data
- **Caching**: Redis for hot positions
- **Batch Processing**: Optimized for bulk operations

### **Event Processing**
- **Kafka**: High-throughput event streaming
- **Partitioning**: Event-based partitioning
- **Consumer Groups**: Service-specific consumer groups

### **Caching Strategy**
- **L1 Cache**: In-memory caching for hot data
- **L2 Cache**: Redis for distributed caching
- **Cache Invalidation**: Event-driven cache invalidation

## 🔒 Security

### **Authentication & Authorization**
- **OAuth2/JWT**: Token-based authentication
- **mTLS**: Service-to-service communication
- **RBAC**: Role-based access control

### **Data Protection**
- **Encryption**: Data at rest and in transit
- **Secrets Management**: HashiCorp Vault
- **Audit Logging**: Comprehensive audit trails

## 📋 TODO List

### **Phase 1: Core Services**
- [x] Project structure setup
- [x] Parent POM configuration
- [x] Shared CDM models
- [x] API Gateway setup
- [x] Trade Capture Service setup
- [x] Contract Management Service setup
- [ ] Cashflow Service implementation
- [ ] Settlement Service implementation
- [ ] Reference Data Service implementation
- [ ] Event Routing Service implementation
- [ ] Execution Management Service implementation

### **Phase 2: Business Services**
- [ ] Risk Management Service implementation
- [ ] Pricing Service implementation
- [ ] Complete CDM integration
- [ ] Event flow implementation
- [ ] Database schema design

### **Phase 3: Infrastructure**
- [ ] Monitoring setup
- [ ] Logging setup
- [ ] Security implementation
- [ ] Performance optimization
- [ ] Deployment automation

### **Phase 4: Testing & Documentation**
- [ ] Unit tests
- [ ] Integration tests
- [ ] Performance tests
- [ ] API documentation
- [ ] Deployment guides 