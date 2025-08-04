# Enrichment Rules Data Loading Scripts

This directory contains scripts to load predefined Economic and Non-Economic Enrichment Rules into the database.

## 📁 Files

- `insert_enrichment_rules.sql` - SQL script with predefined rules
- `load_enrichment_rules.sh` - Shell script to execute the SQL script
- `EnrichmentRuleDataLoader.java` - Java-based data loader (alternative approach)
- `README.md` - This documentation

## 🚀 Quick Start

### Option 1: Using Shell Script (Recommended)

```bash
# Make sure PostgreSQL is running and database exists
./scripts/load_enrichment_rules.sh
```

### Option 2: Using SQL Script Directly

```bash
# Execute SQL script directly
psql -h localhost -p 5432 -U postgres -d trade_capture_db -f scripts/insert_enrichment_rules.sql
```

### Option 3: Using Java Data Loader

The `EnrichmentRuleDataLoader.java` is a Spring Boot `CommandLineRunner` that automatically loads rules on application startup if no rules exist in the database.

## 📊 Predefined Rules

### Economic Rules (5)

| Rule ID | Name | Category | Priority | Risk Level | Approval Level |
|---------|------|----------|----------|------------|----------------|
| ECON-SPREAD-001 | Client Spread Calculation Rule | SPREAD | 1 | MEDIUM | SENIOR_TRADER |
| ECON-PRICING-001 | Market Price Validation Rule | PRICING | 2 | HIGH | RISK_MANAGER |
| ECON-MARGIN-001 | Initial Margin Calculation Rule | MARGIN | 3 | CRITICAL | CHIEF_RISK_OFFICER |
| ECON-FEES-001 | Transaction Fee Calculation Rule | FEES | 4 | MEDIUM | SENIOR_TRADER |
| ECON-CURRENCY-001 | FX Rate Application Rule | CURRENCY | 5 | HIGH | RISK_MANAGER |

### Non-Economic Rules (5)

| Rule ID | Name | Category | Priority | Risk Level | Approval Level |
|---------|------|----------|----------|------------|----------------|
| NONECON-SCHEDULE-001 | Payment Schedule Generation Rule | SCHEDULE | 1 | LOW | TRADER |
| NONECON-LEG-001 | Equity Leg Structure Rule | LEG_STRUCTURE | 2 | LOW | TRADER |
| NONECON-COUNTERPARTY-001 | Counterparty Credit Check Rule | COUNTERPARTY | 3 | MEDIUM | RISK_MANAGER |
| NONECON-REFDATA-001 | Reference Data Enrichment Rule | REFERENCE_DATA | 4 | LOW | TRADER |
| NONECON-COMPLIANCE-001 | Regulatory Compliance Check Rule | COMPLIANCE | 5 | HIGH | COMPLIANCE_OFFICER |

## 🔧 Rule Characteristics

### Economic Rules
- **Managed by**: Trading Desk, Risk Management
- **Impact**: Direct financial impact on trades
- **Approval Required**: Yes (except for low-risk rules)
- **Risk Levels**: MEDIUM, HIGH, CRITICAL
- **Categories**: SPREAD, PRICING, MARGIN, FEES, CURRENCY

### Non-Economic Rules
- **Managed by**: Operations, Compliance
- **Impact**: Operational efficiency and compliance
- **Approval Required**: No (except for high-risk rules)
- **Risk Levels**: LOW, MEDIUM, HIGH
- **Categories**: SCHEDULE, LEG_STRUCTURE, COUNTERPARTY, REFERENCE_DATA, COMPLIANCE

## 🎯 Rule Features

Each rule includes:
- **Rule Script**: Actual business logic (Groovy, JavaScript, Expression)
- **Configuration**: JSON configuration parameters
- **Conditions**: When the rule should be applied
- **Parameters**: Rule-specific parameters
- **User Access Control**: Allowed and restricted user groups
- **Metadata**: Business unit, regulatory approval, audit trail

## 🧪 Testing

After loading the rules, you can test them using the API endpoints:

```bash
# Get all economic rules
curl -s http://localhost:8080/api/v1/enrichment-rules/economic | jq .

# Get all non-economic rules
curl -s http://localhost:8080/api/v1/enrichment-rules/non-economic | jq .

# Get rule statistics
curl -s http://localhost:8080/api/v1/enrichment-rules/statistics | jq .

# Get rules by category
curl -s http://localhost:8080/api/v1/enrichment-rules/categories/economic | jq .
curl -s http://localhost:8080/api/v1/enrichment-rules/categories/non-economic | jq .
```

## 🔄 Rule Management

### Rule Lifecycle
1. **DRAFT** - Rule created but not active
2. **PENDING_APPROVAL** - Submitted for approval
3. **APPROVED** - Approved but not yet active
4. **ACTIVE** - Rule is active and being used
5. **INACTIVE** - Rule disabled

### Rule Operations
- **Create**: Add new rules via API
- **Update**: Modify existing rules
- **Enable/Disable**: Toggle rule status
- **Approve**: Approve rules for activation
- **Delete**: Remove rules (with proper authorization)

## 🛡️ Security & Access Control

### User Groups
- **TRADING_DESK**: Can manage economic rules
- **RISK_MANAGEMENT**: Can manage high-risk rules
- **OPERATIONS**: Can manage non-economic rules
- **COMPLIANCE**: Can manage compliance rules
- **SALES**: Can view client-related rules

### Approval Levels
- **TRADER**: Basic rule management
- **SENIOR_TRADER**: Economic rule approval
- **RISK_MANAGER**: High-risk rule approval
- **CHIEF_RISK_OFFICER**: Critical rule approval
- **COMPLIANCE_OFFICER**: Compliance rule approval

## 📈 Monitoring

The system provides comprehensive monitoring:
- Rule execution statistics
- Performance metrics
- Error tracking
- Audit trails
- User access logs

## 🔧 Customization

To add new rules:
1. Create rule definition with appropriate category
2. Set economic/non-economic classification
3. Define user access controls
4. Implement rule script logic
5. Test thoroughly before activation

## 📝 Notes

- Rules are automatically classified as economic/non-economic based on category
- Economic rules require approval before activation
- Non-economic rules can be activated directly by authorized users
- All rule changes are audited and logged
- Rules can be versioned for tracking changes 