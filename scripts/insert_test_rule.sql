-- Simple Test Groovy Rule for Debugging
-- This rule will help us test the Groovy rule engine

INSERT INTO enrichment_rule_definitions (
    rule_id, rule_name, category, priority, description, version, enabled,
    rule_type, rule_engine, rule_script, rule_config, conditions, parameters,
    is_economic, economic_impact, risk_level, approval_required, approval_level,
    allowed_user_groups, restricted_user_groups, created_by, created_at, status,
    effective_from, tags, metadata
) VALUES (
    'DEBUG-TEST-001',
    'Debug Test Rule',
    'SPREAD',
    1,
    'Simple test rule for debugging Groovy engine',
    '1.0',
    true,
    'SPREAD_CALCULATION',
    'GROOVY',
    '// Simple test script
def spread = 0.001
log.info("Executing debug test rule for client: {}", rawTrade.client)

if (rawTrade.client == "XYZ") {
    spread = 0.003
    log.info("Applied XYZ spread: {}", spread)
} else if (rawTrade.client == "ABC") {
    spread = 0.002
    log.info("Applied ABC spread: {}", spread)
}

// Update the blotter
currentBlotter.spread = new BigDecimal(spread)

// Return result
return [
    spread: spread,
    appliedRule: "DEBUG-TEST-001",
    client: rawTrade.client,
    success: true
]',
    '{"defaultSpread": 0.001}',
    '{"client": ["XYZ", "ABC"]}',
    '{"spreadMultiplier": 1.0}',
    true,
    'Test rule for debugging',
    'LOW',
    false,
    'TRADER',
    'TRADING_DESK',
    'COMPLIANCE',
    'system',
    NOW(),
    'ACTIVE',
    NOW(),
    'debug,test,groovy',
    '{"test": true, "debug": true}'
); 