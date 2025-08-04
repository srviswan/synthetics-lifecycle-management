-- Example Groovy Rules for Testing the Rule Engine
-- These rules demonstrate different types of enrichment logic

-- 1. Client Spread Rule (Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'GROOVY-SPREAD-001',
    'Client Spread Calculation (Groovy)',
    'SPREAD',
    1,
    'Calculates spread based on client, direction, and market using Groovy',
    '1.0',
    true,
    'SPREAD_CALCULATION',
    'GROOVY',
    '// Groovy script for spread calculation
def spread = 0.001 // default spread

if (rawTrade.client == "XYZ" && rawTrade.side == "BUY" && rawTrade.market == "US") {
    spread = 0.003
    log.info("Applied XYZ US BUY spread: {}", spread)
} else if (rawTrade.client == "ABC" && rawTrade.side == "SELL" && rawTrade.market == "EU") {
    spread = 0.002
    log.info("Applied ABC EU SELL spread: {}", spread)
} else if (rawTrade.client == "DEF") {
    spread = 0.004
    log.info("Applied DEF client spread: {}", spread)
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
]',
    '{"defaultSpread": 0.001, "maxSpread": 0.005}',
    '{"client": ["XYZ", "ABC", "DEF"], "side": ["BUY", "SELL"], "market": ["US", "EU"]}',
    '{"spreadMultiplier": 1.0, "spreadAdjustment": 0.0}',
    true,
    'Direct impact on trade profitability and client pricing',
    'MEDIUM',
    true,
    'SENIOR_TRADER',
    'TRADING_DESK,RISK_MANAGEMENT',
    'COMPLIANCE,OPERATIONS',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'groovy,spread,client,pricing',
    '{"businessUnit": "Trading", "regulatoryApproval": false, "auditTrail": true}'
);

-- 2. Fee Calculation Rule (Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'GROOVY-FEE-001',
    'Fee Calculation (Groovy)',
    'FEES',
    2,
    'Calculates fees based on notional and client tier using Groovy',
    '1.0',
    true,
    'FEE_CALCULATION',
    'GROOVY',
    '// Groovy script for fee calculation
def notional = rawTrade.quantity * rawTrade.price
def fee = 0.0

// Calculate fee based on notional and client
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

log.info("Calculated fee: {} for notional: {}", fee, notional)

// Update the blotter
currentBlotter.fee = new BigDecimal(fee)
currentBlotter.notional = new BigDecimal(notional)

// Return result map
return [
    fee: fee,
    notional: notional,
    appliedRule: "GROOVY-FEE-001",
    client: rawTrade.client,
    tradeSize: notional > 1000000 ? "LARGE" : "SMALL"
]',
    '{"minFee": 0.0, "maxFee": 10000.0}',
    '{"client": ["XYZ", "ABC", "DEF"], "quantity": [">0"]}',
    '{"feeMultiplier": 1.0, "feeAdjustment": 0.0}',
    true,
    'Direct impact on trade costs and profitability',
    'MEDIUM',
    true,
    'SENIOR_TRADER',
    'TRADING_DESK,RISK_MANAGEMENT',
    'COMPLIANCE,OPERATIONS',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'groovy,fee,notional,client',
    '{"businessUnit": "Trading", "regulatoryApproval": false, "auditTrail": true}'
);

-- 3. Schedule Generation Rule (Non-Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'GROOVY-SCHEDULE-001',
    'Payment Schedule Generation (Groovy)',
    'SCHEDULE',
    3,
    'Generates payment and reset schedules using Groovy',
    '1.0',
    true,
    'SCHEDULE_GENERATION',
    'GROOVY',
    '// Groovy script for schedule generation
import java.time.LocalDate
import java.time.format.DateTimeFormatter

def formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
def tradeDate = LocalDate.parse(rawTrade.tradeDate, formatter)

// Generate payment dates (quarterly)
def paymentDates = []
def resetDates = []

// Generate 4 quarterly payments
for (int i = 1; i <= 4; i++) {
    def paymentDate = tradeDate.plusMonths(i * 3)
    paymentDates.add(paymentDate.format(formatter))
    
    // Reset date is 2 business days before payment
    def resetDate = paymentDate.minusDays(2)
    resetDates.add(resetDate.format(formatter))
}

// Create equity schedule
def equitySchedule = [
    type: "EQUITY_LEG",
    frequency: "QUARTERLY",
    paymentDates: paymentDates,
    resetDates: resetDates,
    dividendAdjustment: true,
    priceReset: true
]

// Create interest schedule
def interestSchedule = [
    type: "INTEREST_LEG", 
    frequency: "QUARTERLY",
    paymentDates: paymentDates,
    resetDates: resetDates,
    rateType: "FLOATING",
    spread: currentBlotter.spread ?: 0.001
]

log.info("Generated schedules for trade: {}", rawTrade.tradeId)

// Update the blotter
currentBlotter.equitySchedule = equitySchedule
currentBlotter.interestSchedule = interestSchedule
currentBlotter.paymentDates = paymentDates
currentBlotter.resetDates = resetDates

// Return result map
return [
    equitySchedule: equitySchedule,
    interestSchedule: interestSchedule,
    paymentDates: paymentDates,
    resetDates: resetDates,
    appliedRule: "GROOVY-SCHEDULE-001",
    frequency: "QUARTERLY",
    numPayments: paymentDates.size()
]',
    '{"defaultFrequency": "QUARTERLY", "maxPayments": 12}',
    '{"side": ["BUY", "SELL"], "quantity": [">0"]}',
    '{"scheduleType": "QUARTERLY", "resetOffset": 2}',
    false,
    'No direct economic impact - operational schedule only',
    'LOW',
    false,
    'TRADER',
    'TRADING_DESK,OPERATIONS',
    'RISK_MANAGEMENT',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'groovy,schedule,payment,reset',
    '{"businessUnit": "Operations", "regulatoryApproval": false, "auditTrail": true}'
);

-- 4. Risk Level Assignment Rule (Non-Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'GROOVY-RISK-001',
    'Risk Level Assignment (Groovy)',
    'COMPLIANCE',
    4,
    'Assigns risk level based on trade characteristics using Groovy',
    '1.0',
    true,
    'RISK_ASSIGNMENT',
    'GROOVY',
    '// Groovy script for risk level assignment
def notional = rawTrade.quantity * rawTrade.price
def riskLevel = "LOW"
def complianceStatus = "APPROVED"

// Determine risk level based on notional and client
if (notional > 5000000) { // > 5M
    riskLevel = "HIGH"
    complianceStatus = "PENDING_REVIEW"
} else if (notional > 1000000) { // > 1M
    riskLevel = "MEDIUM"
} else {
    riskLevel = "LOW"
}

// Additional risk factors
if (rawTrade.client == "DEF") {
    riskLevel = "HIGH"
    complianceStatus = "PENDING_REVIEW"
}

// Risk metrics
def riskMetrics = [
    notional: notional,
    clientRisk: rawTrade.client == "DEF" ? "HIGH" : "LOW",
    sizeRisk: notional > 5000000 ? "HIGH" : notional > 1000000 ? "MEDIUM" : "LOW",
    marketRisk: rawTrade.market == "EU" ? "MEDIUM" : "LOW"
]

log.info("Assigned risk level: {} for trade: {}", riskLevel, rawTrade.tradeId)

// Update the blotter
currentBlotter.riskLevel = riskLevel
currentBlotter.complianceStatus = complianceStatus
currentBlotter.riskMetrics = riskMetrics

// Return result map
return [
    riskLevel: riskLevel,
    complianceStatus: complianceStatus,
    riskMetrics: riskMetrics,
    appliedRule: "GROOVY-RISK-001",
    notional: notional,
    client: rawTrade.client
]',
    '{"defaultRiskLevel": "LOW", "highRiskThreshold": 5000000}',
    '{"client": ["XYZ", "ABC", "DEF"], "side": ["BUY", "SELL"]}',
    '{"riskMultiplier": 1.0, "riskAdjustment": 0.0}',
    false,
    'No direct economic impact - compliance and risk management',
    'LOW',
    false,
    'TRADER',
    'COMPLIANCE,RISK_MANAGEMENT',
    'TRADING_DESK',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'groovy,risk,compliance,notional',
    '{"businessUnit": "Risk Management", "regulatoryApproval": false, "auditTrail": true}'
);

-- 5. Currency Assignment Rule (Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'GROOVY-CURRENCY-001',
    'Currency Assignment (Groovy)',
    'CURRENCY',
    5,
    'Assigns currency based on market and client using Groovy',
    '1.0',
    true,
    'CURRENCY_ASSIGNMENT',
    'GROOVY',
    '// Groovy script for currency assignment
def currency = "USD" // default

// Assign currency based on market
if (rawTrade.market == "US") {
    currency = "USD"
} else if (rawTrade.market == "EU") {
    currency = "EUR"
} else if (rawTrade.market == "UK") {
    currency = "GBP"
} else if (rawTrade.market == "JP") {
    currency = "JPY"
}

// Override for specific clients
if (rawTrade.client == "XYZ") {
    currency = "USD" // XYZ always trades in USD
} else if (rawTrade.client == "ABC" && rawTrade.market == "EU") {
    currency = "EUR" // ABC in EU trades in EUR
}

log.info("Assigned currency: {} for market: {} client: {}", currency, rawTrade.market, rawTrade.client)

// Update the blotter
currentBlotter.currency = currency

// Return result map
return [
    currency: currency,
    market: rawTrade.market,
    client: rawTrade.client,
    appliedRule: "GROOVY-CURRENCY-001"
]',
    '{"defaultCurrency": "USD", "supportedCurrencies": ["USD", "EUR", "GBP", "JPY"]}',
    '{"market": ["US", "EU", "UK", "JP"], "client": ["XYZ", "ABC", "DEF"]}',
    '{"currencyOverride": true, "clientSpecific": true}',
    true,
    'Affects FX exposure and settlement currency',
    'MEDIUM',
    true,
    'SENIOR_TRADER',
    'TRADING_DESK,TREASURY',
    'COMPLIANCE,OPERATIONS',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'groovy,currency,fx,settlement',
    '{"businessUnit": "Trading", "regulatoryApproval": false, "auditTrail": true}'
); 