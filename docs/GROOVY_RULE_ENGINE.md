# Groovy Rule Engine Implementation

## Overview

The Groovy Rule Engine is a powerful, flexible system for executing enrichment rules in the equity swaps lifecycle management system. It allows business users to define complex business logic using Groovy scripts that can transform raw trade data into fully enriched swap blotters.

## Architecture

### Core Components

1. **GroovyRuleEngine** - Main engine for executing Groovy scripts
2. **RuleExecutionContext** - Contains all data needed for rule execution
3. **RuleExecutionResult** - Captures execution results and metadata
4. **EnrichmentService** - Orchestrates the enrichment process
5. **EnrichedSwapBlotter** - Target data structure for enriched trades

### Key Features

- **Script Caching** - Compiled scripts are cached for performance
- **Security Controls** - Restricted access to Java classes and operations
- **Timeout Protection** - Prevents infinite loops and long-running scripts
- **Error Handling** - Comprehensive error tracking and recovery
- **Performance Monitoring** - Execution time and success rate tracking

## How It Works

### 1. Rule Execution Flow

```
Raw Trade → EnrichmentService → Applicable Rules → GroovyRuleEngine → Enriched Blotter
```

### 2. Script Execution Process

1. **Rule Selection** - Find applicable rules based on trade attributes
2. **Script Compilation** - Compile Groovy script (cached for performance)
3. **Context Creation** - Prepare execution context with trade data
4. **Script Execution** - Run script with timeout protection
5. **Result Processing** - Update blotter with script results
6. **Error Handling** - Handle failures gracefully

### 3. Execution Context

The script has access to:

```groovy
// Trade data
rawTrade          // RawTradeMessage object
currentBlotter    // EnrichedSwapBlotter object

// Rule configuration
config            // Rule configuration (JSON)
parameters        // Rule parameters (JSON)
conditions        // Rule conditions (JSON)

// Execution metadata
executionTime     // LocalDateTime
rulePriority      // Integer
ruleCategory      // EnrichmentCategory

// Utility functions
log               // SLF4J Logger
Math              // Math class
BigDecimal        // BigDecimal class
```

## Usage Examples

### 1. Spread Calculation Rule

```groovy
// Calculate spread based on client, direction, and market
def spread = 0.001 // default spread

if (rawTrade.client == "XYZ" && rawTrade.side == "BUY" && rawTrade.market == "US") {
    spread = 0.003
    log.info("Applied XYZ US BUY spread: {}", spread)
} else if (rawTrade.client == "ABC" && rawTrade.side == "SELL" && rawTrade.market == "EU") {
    spread = 0.002
    log.info("Applied ABC EU SELL spread: {}", spread)
}

// Update the blotter
currentBlotter.spread = new BigDecimal(spread)

// Return result map
return [
    spread: spread,
    appliedRule: "GROOVY-SPREAD-001",
    client: rawTrade.client,
    market: rawTrade.market,
    side: rawTrade.side
]
```

### 2. Fee Calculation Rule

```groovy
// Calculate fee based on notional and client tier
def notional = rawTrade.quantity * rawTrade.price
def fee = 0.0

if (notional > 1000000) { // > 1M
    if (rawTrade.client == "XYZ") {
        fee = notional * 0.0001 // 1bp
    } else if (rawTrade.client == "ABC") {
        fee = notional * 0.0002 // 2bp
    } else {
        fee = notional * 0.0003 // 3bp
    }
} else {
    fee = notional * 0.0005 // 5bp for smaller trades
}

// Update the blotter
currentBlotter.fee = new BigDecimal(fee)
currentBlotter.notional = new BigDecimal(notional)

return [
    fee: fee,
    notional: notional,
    appliedRule: "GROOVY-FEE-001",
    client: rawTrade.client,
    tradeSize: notional > 1000000 ? "LARGE" : "SMALL"
]
```

### 3. Schedule Generation Rule

```groovy
// Generate payment and reset schedules
import java.time.LocalDate
import java.time.format.DateTimeFormatter

def formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
def tradeDate = LocalDate.parse(rawTrade.tradeDate, formatter)

// Generate 4 quarterly payments
def paymentDates = []
def resetDates = []

for (int i = 1; i <= 4; i++) {
    def paymentDate = tradeDate.plusMonths(i * 3)
    paymentDates.add(paymentDate.format(formatter))
    
    // Reset date is 2 business days before payment
    def resetDate = paymentDate.minusDays(2)
    resetDates.add(resetDate.format(formatter))
}

// Create schedules
def equitySchedule = [
    type: "EQUITY_LEG",
    frequency: "QUARTERLY",
    paymentDates: paymentDates,
    resetDates: resetDates,
    dividendAdjustment: true,
    priceReset: true
]

// Update the blotter
currentBlotter.equitySchedule = equitySchedule
currentBlotter.paymentDates = paymentDates
currentBlotter.resetDates = resetDates

return [
    equitySchedule: equitySchedule,
    paymentDates: paymentDates,
    resetDates: resetDates,
    appliedRule: "GROOVY-SCHEDULE-001",
    frequency: "QUARTERLY",
    numPayments: paymentDates.size()
]
```

## API Endpoints

### Enrich Trade
```bash
POST /api/v1/trades/enrich
Content-Type: application/json

{
    "tradeId": "TRADE-001",
    "symbol": "AAPL",
    "quantity": 1000,
    "price": 150.50,
    "side": "BUY",
    "tradeDate": "2024-01-15",
    "client": "XYZ",
    "counterparty": "BANK-A",
    "market": "US"
}
```

### Test Specific Rule
```bash
POST /api/v1/trades/enrich/test-rule/{ruleId}
Content-Type: application/json

{
    "tradeId": "TRADE-001",
    "symbol": "AAPL",
    "quantity": 1000,
    "price": 150.50,
    "side": "BUY",
    "tradeDate": "2024-01-15",
    "client": "XYZ",
    "counterparty": "BANK-A",
    "market": "US"
}
```

### Get Statistics
```bash
GET /api/v1/trades/enrich/statistics
```

### Clear Cache
```bash
POST /api/v1/trades/enrich/clear-cache
```

## Security Considerations

### Current Implementation
- **Script Isolation** - Each rule runs in its own context
- **Timeout Protection** - 5-second execution timeout
- **Memory Limits** - 100MB memory limit per script
- **Error Handling** - Graceful failure handling

### Production Enhancements
- **Class Whitelist** - Restrict access to specific Java classes
- **Method Restrictions** - Prevent file system and network access
- **Sandbox Environment** - Isolated execution environment
- **Resource Monitoring** - Real-time resource usage tracking

## Performance Optimization

### Caching Strategy
- **Compiled Scripts** - Cache compiled Groovy scripts
- **Result Cache** - Cache rule results for identical inputs
- **Context Reuse** - Reuse execution contexts where possible

### Monitoring
- **Execution Time** - Track time per rule execution
- **Success Rates** - Monitor rule success/failure rates
- **Resource Usage** - Monitor memory and CPU usage
- **Cache Hit Rates** - Track script cache effectiveness

## Testing

### Test Script
Run the comprehensive test script:
```bash
./scripts/test_groovy_engine.sh
```

### Manual Testing
```bash
# Test enrichment
curl -X POST http://localhost:8080/api/v1/trades/enrich \
  -H "Content-Type: application/json" \
  -d '{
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

# Test specific rule
curl -X POST http://localhost:8080/api/v1/trades/enrich/test-rule/GROOVY-SPREAD-001 \
  -H "Content-Type: application/json" \
  -d '{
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
```

## Best Practices

### Script Writing
1. **Use Descriptive Variable Names** - Make scripts readable
2. **Add Logging** - Use `log.info()` for debugging
3. **Handle Edge Cases** - Check for null values and edge conditions
4. **Return Structured Data** - Return maps with clear field names
5. **Keep Scripts Focused** - One script per business rule

### Performance
1. **Minimize Object Creation** - Reuse objects where possible
2. **Use Efficient Data Structures** - Choose appropriate collections
3. **Avoid Expensive Operations** - Keep scripts lightweight
4. **Cache Results** - Cache expensive calculations

### Security
1. **Validate Inputs** - Check all input parameters
2. **Limit Resource Usage** - Avoid infinite loops
3. **Use Safe Operations** - Avoid file system access
4. **Log Security Events** - Track suspicious activities

## Troubleshooting

### Common Issues

1. **Script Compilation Errors**
   - Check Groovy syntax
   - Verify variable names
   - Ensure proper imports

2. **Execution Timeouts**
   - Optimize script logic
   - Reduce complexity
   - Use caching

3. **Memory Issues**
   - Limit object creation
   - Use efficient data structures
   - Monitor memory usage

4. **Security Violations**
   - Review script content
   - Check class access
   - Verify operation safety

### Debugging

1. **Enable Debug Logging**
   ```properties
   logging.level.com.synthetics.equityswap.tradecapture.enrichment.engine=DEBUG
   ```

2. **Check Rule Execution**
   - Review rule execution logs
   - Monitor performance metrics
   - Verify rule applicability

3. **Test Individual Rules**
   - Use the test-rule endpoint
   - Verify script compilation
   - Check execution results

## Future Enhancements

### Planned Features
1. **Multi-Engine Support** - JavaScript and Expression engines
2. **Advanced Security** - Sandboxed execution environment
3. **Performance Monitoring** - Real-time metrics dashboard
4. **Rule Versioning** - Version control for rules
5. **A/B Testing** - Rule comparison and testing

### Integration Opportunities
1. **External Data Sources** - Market data integration
2. **Machine Learning** - ML-powered rule generation
3. **Real-time Updates** - Dynamic rule updates
4. **Audit Trail** - Comprehensive execution history

## Conclusion

The Groovy Rule Engine provides a powerful, flexible foundation for implementing complex business logic in the equity swaps lifecycle management system. With proper security controls, performance optimization, and comprehensive testing, it enables business users to define and manage enrichment rules without requiring code changes.

The implementation demonstrates:
- **Flexibility** - Support for complex business logic
- **Performance** - Caching and optimization features
- **Security** - Controlled execution environment
- **Monitoring** - Comprehensive tracking and metrics
- **Usability** - Simple API for testing and management 