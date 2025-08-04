-- Script to insert predefined Economic and Non-Economic Enrichment Rules
-- This script populates the enrichment_rule_definitions table with sample rules

-- Clear existing rules (optional - uncomment if you want to start fresh)
-- DELETE FROM enrichment_rule_definitions;

-- ============================================================================
-- ECONOMIC RULES (Managed by Trading Desk, Risk Management)
-- ============================================================================

-- 1. Client Spread Rule (Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'ECON-SPREAD-001',
    'Client Spread Calculation Rule',
    'SPREAD',
    1,
    'Calculates and applies spread based on client, trade direction, and market',
    '1.0',
    true,
    'SPREAD_CALCULATION',
    'GROOVY',
    'if (client == "XYZ" && direction == "BUY" && market == "US") { spread = 0.003; } else if (client == "ABC" && direction == "SELL" && market == "EU") { spread = 0.002; } else { spread = 0.001; }',
    '{"defaultSpread": 0.001, "maxSpread": 0.005}',
    '{"client": ["XYZ", "ABC"], "direction": ["BUY", "SELL"], "market": ["US", "EU"]}',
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
    'spread,client,pricing',
    '{"businessUnit": "Trading", "regulatoryApproval": false, "auditTrail": true}'
);

-- 2. Pricing Rule (Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'ECON-PRICING-001',
    'Market Price Validation Rule',
    'PRICING',
    2,
    'Validates trade price against market data and applies price adjustments',
    '1.0',
    true,
    'PRICE_VALIDATION',
    'JAVASCRIPT',
    'function validatePrice(trade) { var marketPrice = getMarketPrice(trade.symbol); var tolerance = 0.02; return Math.abs(trade.price - marketPrice) / marketPrice <= tolerance; }',
    '{"priceTolerance": 0.02, "maxPriceDeviation": 0.05}',
    '{"symbol": ["AAPL", "MSFT", "GOOGL"], "notional": {"min": 10000, "max": 1000000}}',
    '{"toleranceMultiplier": 1.0, "priceAdjustment": 0.0}',
    true,
    'Critical impact on trade valuation and risk exposure',
    'HIGH',
    true,
    'RISK_MANAGER',
    'TRADING_DESK,RISK_MANAGEMENT',
    'OPERATIONS',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'pricing,validation,market-data',
    '{"businessUnit": "Risk Management", "regulatoryApproval": true, "auditTrail": true}'
);

-- 3. Margin Rule (Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'ECON-MARGIN-001',
    'Initial Margin Calculation Rule',
    'MARGIN',
    3,
    'Calculates initial margin requirements based on trade characteristics and counterparty risk',
    '1.0',
    true,
    'MARGIN_CALCULATION',
    'GROOVY',
    'def calculateMargin(trade) { def baseMargin = trade.notional * 0.05; def riskMultiplier = getCounterpartyRisk(trade.counterparty); def marketVolatility = getMarketVolatility(trade.symbol); return baseMargin * riskMultiplier * marketVolatility; }',
    '{"baseMarginRate": 0.05, "maxMarginRate": 0.20, "volatilityAdjustment": true}',
    '{"notional": {"min": 10000}, "counterparty": ["A", "B", "C"], "symbol": ["AAPL", "MSFT"]}',
    '{"marginMultiplier": 1.0, "volatilityAdjustment": 1.0}',
    true,
    'Direct impact on capital requirements and regulatory compliance',
    'CRITICAL',
    true,
    'CHIEF_RISK_OFFICER',
    'RISK_MANAGEMENT,TREASURY',
    'TRADING_DESK',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'margin,risk,capital',
    '{"businessUnit": "Risk Management", "regulatoryApproval": true, "auditTrail": true}'
);

-- 4. Fees Rule (Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'ECON-FEES-001',
    'Transaction Fee Calculation Rule',
    'FEES',
    4,
    'Calculates transaction fees based on trade size, client tier, and service level',
    '1.0',
    true,
    'FEE_CALCULATION',
    'EXPRESSION',
    'baseFee = 50; sizeFee = trade.notional * 0.0001; clientDiscount = getClientDiscount(trade.client); totalFee = (baseFee + sizeFee) * clientDiscount;',
    '{"baseFee": 50, "sizeFeeRate": 0.0001, "maxFee": 1000}',
    '{"notional": {"min": 10000}, "client": ["PREMIUM", "STANDARD", "BASIC"]}',
    '{"feeMultiplier": 1.0, "clientDiscount": 1.0}',
    true,
    'Impact on revenue generation and client profitability',
    'MEDIUM',
    true,
    'SENIOR_TRADER',
    'TRADING_DESK,SALES',
    'COMPLIANCE',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'fees,revenue,client',
    '{"businessUnit": "Trading", "regulatoryApproval": false, "auditTrail": true}'
);

-- 5. Currency Rule (Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'ECON-CURRENCY-001',
    'FX Rate Application Rule',
    'CURRENCY',
    5,
    'Applies FX rates for cross-currency trades and calculates currency adjustments',
    '1.0',
    true,
    'FX_RATE_APPLICATION',
    'GROOVY',
    'def applyFXRate(trade) { def fxRate = getFXRate(trade.baseCurrency, trade.quoteCurrency); def fxAdjustment = calculateFXAdjustment(trade.notional, fxRate); return fxAdjustment; }',
    '{"fxRateSource": "BLOOMBERG", "fxAdjustmentThreshold": 0.001}',
    '{"baseCurrency": ["USD", "EUR", "GBP"], "quoteCurrency": ["USD", "EUR", "GBP"]}',
    '{"fxRateMultiplier": 1.0, "adjustmentThreshold": 0.001}',
    true,
    'Impact on cross-currency trade valuation and FX risk',
    'HIGH',
    true,
    'RISK_MANAGER',
    'TRADING_DESK,TREASURY',
    'OPERATIONS',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'fx,currency,risk',
    '{"businessUnit": "Treasury", "regulatoryApproval": true, "auditTrail": true}'
);

-- ============================================================================
-- NON-ECONOMIC RULES (Managed by Operations, Compliance)
-- ============================================================================

-- 6. Schedule Rule (Non-Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'NONECON-SCHEDULE-001',
    'Payment Schedule Generation Rule',
    'SCHEDULE',
    1,
    'Generates payment and reset schedules for equity swap legs',
    '1.0',
    true,
    'SCHEDULE_GENERATION',
    'GROOVY',
    'def generateSchedule(trade) { def effectiveDate = parseDate(trade.effectiveDate); def maturityDate = effectiveDate.plusYears(trade.tenor); def schedule = generateQuarterlySchedule(effectiveDate, maturityDate); return schedule; }',
    '{"scheduleFrequency": "QUARTERLY", "businessDayConvention": "MODIFIED_FOLLOWING"}',
    '{"tenor": {"min": 1, "max": 10}, "legType": ["EQUITY", "INTEREST"]}',
    '{"frequency": "QUARTERLY", "convention": "MODIFIED_FOLLOWING"}',
    false,
    'No direct economic impact - operational efficiency',
    'LOW',
    false,
    'TRADER',
    'OPERATIONS,TRADING_DESK',
    'RISK_MANAGEMENT',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'schedule,operations,payment',
    '{"businessUnit": "Operations", "regulatoryApproval": false, "auditTrail": true}'
);

-- 7. Leg Structure Rule (Non-Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'NONECON-LEG-001',
    'Equity Leg Structure Rule',
    'LEG_STRUCTURE',
    2,
    'Defines equity leg structure with dividend handling and price reset mechanisms',
    '1.0',
    true,
    'LEG_STRUCTURE_DEFINITION',
    'JAVASCRIPT',
    'function createEquityLeg(trade) { return { type: "TOTAL_RETURN", dividendHandling: "REINVEST", priceReset: "QUARTERLY", dividendRate: 0.02 }; }',
    '{"legType": "TOTAL_RETURN", "dividendHandling": "REINVEST", "priceReset": "QUARTERLY"}',
    '{"legType": ["EQUITY"], "symbol": ["AAPL", "MSFT", "GOOGL"]}',
    '{"dividendRate": 0.02, "resetFrequency": "QUARTERLY"}',
    false,
    'No direct economic impact - structural definition',
    'LOW',
    false,
    'TRADER',
    'OPERATIONS,TRADING_DESK',
    'RISK_MANAGEMENT',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'leg,structure,equity',
    '{"businessUnit": "Operations", "regulatoryApproval": false, "auditTrail": true}'
);

-- 8. Counterparty Rule (Non-Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'NONECON-COUNTERPARTY-001',
    'Counterparty Credit Check Rule',
    'COUNTERPARTY',
    3,
    'Validates counterparty credit limits and applies credit terms',
    '1.0',
    true,
    'CREDIT_VALIDATION',
    'GROOVY',
    'def validateCounterparty(trade) { def creditLimit = getCreditLimit(trade.counterparty); def currentExposure = getCurrentExposure(trade.counterparty); return (currentExposure + trade.notional) <= creditLimit; }',
    '{"creditCheckRequired": true, "exposureThreshold": 0.8}',
    '{"counterparty": ["A", "B", "C"], "notional": {"min": 10000}}',
    '{"creditThreshold": 0.8, "exposureLimit": 1.0}',
    false,
    'Operational risk mitigation - no direct economic impact',
    'MEDIUM',
    true,
    'RISK_MANAGER',
    'RISK_MANAGEMENT,OPERATIONS',
    'TRADING_DESK',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'credit,counterparty,risk',
    '{"businessUnit": "Risk Management", "regulatoryApproval": false, "auditTrail": true}'
);

-- 9. Reference Data Rule (Non-Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'NONECON-REFDATA-001',
    'Reference Data Enrichment Rule',
    'REFERENCE_DATA',
    4,
    'Enriches trade data with reference information from external sources',
    '1.0',
    true,
    'REFERENCE_DATA_ENRICHMENT',
    'EXPRESSION',
    'companyName = getCompanyName(symbol); sector = getSector(symbol); exchange = getExchange(symbol); currency = getCurrency(symbol);',
    '{"dataSource": "BLOOMBERG", "updateFrequency": "DAILY"}',
    '{"symbol": ["AAPL", "MSFT", "GOOGL", "AMZN"]}',
    '{"dataSource": "BLOOMBERG", "updateFrequency": "DAILY"}',
    false,
    'No direct economic impact - data quality improvement',
    'LOW',
    false,
    'TRADER',
    'OPERATIONS,TRADING_DESK',
    'RISK_MANAGEMENT',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'reference,data,enrichment',
    '{"businessUnit": "Operations", "regulatoryApproval": false, "auditTrail": true}'
);

-- 10. Compliance Rule (Non-Economic)
INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'NONECON-COMPLIANCE-001',
    'Regulatory Compliance Check Rule',
    'COMPLIANCE',
    5,
    'Validates trades against regulatory requirements and compliance rules',
    '1.0',
    true,
    'COMPLIANCE_VALIDATION',
    'GROOVY',
    'def validateCompliance(trade) { def restrictions = getRestrictions(trade.symbol, trade.client); def limits = getRegulatoryLimits(trade.notional); return !restrictions && trade.notional <= limits; }',
    '{"complianceRequired": true, "regulatoryReporting": true}',
    '{"symbol": ["ALL"], "client": ["ALL"], "notional": {"min": 0}}',
    '{"complianceCheck": true, "reportingRequired": true}',
    false,
    'Regulatory compliance - operational requirement',
    'HIGH',
    true,
    'COMPLIANCE_OFFICER',
    'COMPLIANCE,OPERATIONS',
    'TRADING_DESK',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'compliance,regulatory,reporting',
    '{"businessUnit": "Compliance", "regulatoryApproval": true, "auditTrail": true}'
);

-- ============================================================================
-- SUMMARY
-- ============================================================================
-- Total Rules Inserted: 10
-- Economic Rules: 5 (SPREAD, PRICING, MARGIN, FEES, CURRENCY)
-- Non-Economic Rules: 5 (SCHEDULE, LEG_STRUCTURE, COUNTERPARTY, REFERENCE_DATA, COMPLIANCE)
-- All rules are set to ACTIVE status and enabled
-- Risk levels: LOW (3), MEDIUM (4), HIGH (2), CRITICAL (1)
-- Approval levels: TRADER (3), SENIOR_TRADER (2), RISK_MANAGER (3), CHIEF_RISK_OFFICER (1), COMPLIANCE_OFFICER (1) 