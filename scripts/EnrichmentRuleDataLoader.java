package com.synthetics.equityswap.tradecapture.scripts;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.synthetics.equityswap.tradecapture.enrichment.EnrichmentCategory;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import com.synthetics.equityswap.tradecapture.repository.EnrichmentRuleDefinitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data loader for predefined Economic and Non-Economic Enrichment Rules
 * This component runs on application startup to populate the database with sample rules
 */
@Component
public class EnrichmentRuleDataLoader implements CommandLineRunner {

    @Autowired
    private EnrichmentRuleDefinitionRepository ruleRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Loading predefined enrichment rules...");
        
        // Check if rules already exist
        if (ruleRepository.count() > 0) {
            System.out.println("Rules already exist in database. Skipping data load.");
            return;
        }

        List<EnrichmentRuleDefinition> rules = createPredefinedRules();
        
        for (EnrichmentRuleDefinition rule : rules) {
            ruleRepository.save(rule);
            System.out.println("Loaded rule: " + rule.getRuleId() + " - " + rule.getRuleName());
        }
        
        System.out.println("Successfully loaded " + rules.size() + " predefined enrichment rules");
        printSummary();
    }

    private List<EnrichmentRuleDefinition> createPredefinedRules() throws Exception {
        return Arrays.asList(
            // ============================================================================
            // ECONOMIC RULES (Managed by Trading Desk, Risk Management)
            // ============================================================================
            
            // 1. Client Spread Rule (Economic)
            createEconomicRule(
                "ECON-SPREAD-001",
                "Client Spread Calculation Rule",
                EnrichmentCategory.SPREAD,
                1,
                "Calculates and applies spread based on client, trade direction, and market",
                "SPREAD_CALCULATION",
                "GROOVY",
                "if (client == \"XYZ\" && direction == \"BUY\" && market == \"US\") { spread = 0.003; } else if (client == \"ABC\" && direction == \"SELL\" && market == \"EU\") { spread = 0.002; } else { spread = 0.001; }",
                Map.of("defaultSpread", 0.001, "maxSpread", 0.005),
                Map.of("client", Arrays.asList("XYZ", "ABC"), "direction", Arrays.asList("BUY", "SELL"), "market", Arrays.asList("US", "EU")),
                Map.of("spreadMultiplier", 1.0, "spreadAdjustment", 0.0),
                "Direct impact on trade profitability and client pricing",
                "MEDIUM",
                "SENIOR_TRADER",
                Arrays.asList("TRADING_DESK", "RISK_MANAGEMENT"),
                Arrays.asList("COMPLIANCE", "OPERATIONS"),
                Arrays.asList("spread", "client", "pricing")
            ),

            // 2. Pricing Rule (Economic)
            createEconomicRule(
                "ECON-PRICING-001",
                "Market Price Validation Rule",
                EnrichmentCategory.PRICING,
                2,
                "Validates trade price against market data and applies price adjustments",
                "PRICE_VALIDATION",
                "JAVASCRIPT",
                "function validatePrice(trade) { var marketPrice = getMarketPrice(trade.symbol); var tolerance = 0.02; return Math.abs(trade.price - marketPrice) / marketPrice <= tolerance; }",
                Map.of("priceTolerance", 0.02, "maxPriceDeviation", 0.05),
                Map.of("symbol", Arrays.asList("AAPL", "MSFT", "GOOGL"), "notional", Map.of("min", 10000, "max", 1000000)),
                Map.of("toleranceMultiplier", 1.0, "priceAdjustment", 0.0),
                "Critical impact on trade valuation and risk exposure",
                "HIGH",
                "RISK_MANAGER",
                Arrays.asList("TRADING_DESK", "RISK_MANAGEMENT"),
                Arrays.asList("OPERATIONS"),
                Arrays.asList("pricing", "validation", "market-data")
            ),

            // 3. Margin Rule (Economic)
            createEconomicRule(
                "ECON-MARGIN-001",
                "Initial Margin Calculation Rule",
                EnrichmentCategory.MARGIN,
                3,
                "Calculates initial margin requirements based on trade characteristics and counterparty risk",
                "MARGIN_CALCULATION",
                "GROOVY",
                "def calculateMargin(trade) { def baseMargin = trade.notional * 0.05; def riskMultiplier = getCounterpartyRisk(trade.counterparty); def marketVolatility = getMarketVolatility(trade.symbol); return baseMargin * riskMultiplier * marketVolatility; }",
                Map.of("baseMarginRate", 0.05, "maxMarginRate", 0.20, "volatilityAdjustment", true),
                Map.of("notional", Map.of("min", 10000), "counterparty", Arrays.asList("A", "B", "C"), "symbol", Arrays.asList("AAPL", "MSFT")),
                Map.of("marginMultiplier", 1.0, "volatilityAdjustment", 1.0),
                "Direct impact on capital requirements and regulatory compliance",
                "CRITICAL",
                "CHIEF_RISK_OFFICER",
                Arrays.asList("RISK_MANAGEMENT", "TREASURY"),
                Arrays.asList("TRADING_DESK"),
                Arrays.asList("margin", "risk", "capital")
            ),

            // 4. Fees Rule (Economic)
            createEconomicRule(
                "ECON-FEES-001",
                "Transaction Fee Calculation Rule",
                EnrichmentCategory.FEES,
                4,
                "Calculates transaction fees based on trade size, client tier, and service level",
                "FEE_CALCULATION",
                "EXPRESSION",
                "baseFee = 50; sizeFee = trade.notional * 0.0001; clientDiscount = getClientDiscount(trade.client); totalFee = (baseFee + sizeFee) * clientDiscount;",
                Map.of("baseFee", 50, "sizeFeeRate", 0.0001, "maxFee", 1000),
                Map.of("notional", Map.of("min", 10000), "client", Arrays.asList("PREMIUM", "STANDARD", "BASIC")),
                Map.of("feeMultiplier", 1.0, "clientDiscount", 1.0),
                "Impact on revenue generation and client profitability",
                "MEDIUM",
                "SENIOR_TRADER",
                Arrays.asList("TRADING_DESK", "SALES"),
                Arrays.asList("COMPLIANCE"),
                Arrays.asList("fees", "revenue", "client")
            ),

            // 5. Currency Rule (Economic)
            createEconomicRule(
                "ECON-CURRENCY-001",
                "FX Rate Application Rule",
                EnrichmentCategory.CURRENCY,
                5,
                "Applies FX rates for cross-currency trades and calculates currency adjustments",
                "FX_RATE_APPLICATION",
                "GROOVY",
                "def applyFXRate(trade) { def fxRate = getFXRate(trade.baseCurrency, trade.quoteCurrency); def fxAdjustment = calculateFXAdjustment(trade.notional, fxRate); return fxAdjustment; }",
                Map.of("fxRateSource", "BLOOMBERG", "fxAdjustmentThreshold", 0.001),
                Map.of("baseCurrency", Arrays.asList("USD", "EUR", "GBP"), "quoteCurrency", Arrays.asList("USD", "EUR", "GBP")),
                Map.of("fxRateMultiplier", 1.0, "adjustmentThreshold", 0.001),
                "Impact on cross-currency trade valuation and FX risk",
                "HIGH",
                "RISK_MANAGER",
                Arrays.asList("TRADING_DESK", "TREASURY"),
                Arrays.asList("OPERATIONS"),
                Arrays.asList("fx", "currency", "risk")
            ),

            // ============================================================================
            // NON-ECONOMIC RULES (Managed by Operations, Compliance)
            // ============================================================================

            // 6. Schedule Rule (Non-Economic)
            createNonEconomicRule(
                "NONECON-SCHEDULE-001",
                "Payment Schedule Generation Rule",
                EnrichmentCategory.SCHEDULE,
                1,
                "Generates payment and reset schedules for equity swap legs",
                "SCHEDULE_GENERATION",
                "GROOVY",
                "def generateSchedule(trade) { def effectiveDate = parseDate(trade.effectiveDate); def maturityDate = effectiveDate.plusYears(trade.tenor); def schedule = generateQuarterlySchedule(effectiveDate, maturityDate); return schedule; }",
                Map.of("scheduleFrequency", "QUARTERLY", "businessDayConvention", "MODIFIED_FOLLOWING"),
                Map.of("tenor", Map.of("min", 1, "max", 10), "legType", Arrays.asList("EQUITY", "INTEREST")),
                Map.of("frequency", "QUARTERLY", "convention", "MODIFIED_FOLLOWING"),
                "No direct economic impact - operational efficiency",
                "LOW",
                "TRADER",
                Arrays.asList("OPERATIONS", "TRADING_DESK"),
                Arrays.asList("RISK_MANAGEMENT"),
                Arrays.asList("schedule", "operations", "payment")
            ),

            // 7. Leg Structure Rule (Non-Economic)
            createNonEconomicRule(
                "NONECON-LEG-001",
                "Equity Leg Structure Rule",
                EnrichmentCategory.LEG_STRUCTURE,
                2,
                "Defines equity leg structure with dividend handling and price reset mechanisms",
                "LEG_STRUCTURE_DEFINITION",
                "JAVASCRIPT",
                "function createEquityLeg(trade) { return { type: \"TOTAL_RETURN\", dividendHandling: \"REINVEST\", priceReset: \"QUARTERLY\", dividendRate: 0.02 }; }",
                Map.of("legType", "TOTAL_RETURN", "dividendHandling", "REINVEST", "priceReset", "QUARTERLY"),
                Map.of("legType", Arrays.asList("EQUITY"), "symbol", Arrays.asList("AAPL", "MSFT", "GOOGL")),
                Map.of("dividendRate", 0.02, "resetFrequency", "QUARTERLY"),
                "No direct economic impact - structural definition",
                "LOW",
                "TRADER",
                Arrays.asList("OPERATIONS", "TRADING_DESK"),
                Arrays.asList("RISK_MANAGEMENT"),
                Arrays.asList("leg", "structure", "equity")
            ),

            // 8. Counterparty Rule (Non-Economic)
            createNonEconomicRule(
                "NONECON-COUNTERPARTY-001",
                "Counterparty Credit Check Rule",
                EnrichmentCategory.COUNTERPARTY,
                3,
                "Validates counterparty credit limits and applies credit terms",
                "CREDIT_VALIDATION",
                "GROOVY",
                "def validateCounterparty(trade) { def creditLimit = getCreditLimit(trade.counterparty); def currentExposure = getCurrentExposure(trade.counterparty); return (currentExposure + trade.notional) <= creditLimit; }",
                Map.of("creditCheckRequired", true, "exposureThreshold", 0.8),
                Map.of("counterparty", Arrays.asList("A", "B", "C"), "notional", Map.of("min", 10000)),
                Map.of("creditThreshold", 0.8, "exposureLimit", 1.0),
                "Operational risk mitigation - no direct economic impact",
                "MEDIUM",
                "RISK_MANAGER",
                Arrays.asList("RISK_MANAGEMENT", "OPERATIONS"),
                Arrays.asList("TRADING_DESK"),
                Arrays.asList("credit", "counterparty", "risk")
            ),

            // 9. Reference Data Rule (Non-Economic)
            createNonEconomicRule(
                "NONECON-REFDATA-001",
                "Reference Data Enrichment Rule",
                EnrichmentCategory.REFERENCE_DATA,
                4,
                "Enriches trade data with reference information from external sources",
                "REFERENCE_DATA_ENRICHMENT",
                "EXPRESSION",
                "companyName = getCompanyName(symbol); sector = getSector(symbol); exchange = getExchange(symbol); currency = getCurrency(symbol);",
                Map.of("dataSource", "BLOOMBERG", "updateFrequency", "DAILY"),
                Map.of("symbol", Arrays.asList("AAPL", "MSFT", "GOOGL", "AMZN")),
                Map.of("dataSource", "BLOOMBERG", "updateFrequency", "DAILY"),
                "No direct economic impact - data quality improvement",
                "LOW",
                "TRADER",
                Arrays.asList("OPERATIONS", "TRADING_DESK"),
                Arrays.asList("RISK_MANAGEMENT"),
                Arrays.asList("reference", "data", "enrichment")
            ),

            // 10. Compliance Rule (Non-Economic)
            createNonEconomicRule(
                "NONECON-COMPLIANCE-001",
                "Regulatory Compliance Check Rule",
                EnrichmentCategory.COMPLIANCE,
                5,
                "Validates trades against regulatory requirements and compliance rules",
                "COMPLIANCE_VALIDATION",
                "GROOVY",
                "def validateCompliance(trade) { def restrictions = getRestrictions(trade.symbol, trade.client); def limits = getRegulatoryLimits(trade.notional); return !restrictions && trade.notional <= limits; }",
                Map.of("complianceRequired", true, "regulatoryReporting", true),
                Map.of("symbol", Arrays.asList("ALL"), "client", Arrays.asList("ALL"), "notional", Map.of("min", 0)),
                Map.of("complianceCheck", true, "reportingRequired", true),
                "Regulatory compliance - operational requirement",
                "HIGH",
                "COMPLIANCE_OFFICER",
                Arrays.asList("COMPLIANCE", "OPERATIONS"),
                Arrays.asList("TRADING_DESK"),
                Arrays.asList("compliance", "regulatory", "reporting")
            )
        );
    }

    private EnrichmentRuleDefinition createEconomicRule(
            String ruleId, String ruleName, EnrichmentCategory category, Integer priority,
            String description, String ruleType, String ruleEngine, String ruleScript,
            Map<String, Object> ruleConfig, Map<String, Object> conditions, Map<String, Object> parameters,
            String economicImpact, String riskLevel, String approvalLevel,
            List<String> allowedUserGroups, List<String> restrictedUserGroups, List<String> tags) throws Exception {
        
        EnrichmentRuleDefinition rule = new EnrichmentRuleDefinition();
        rule.setRuleId(ruleId);
        rule.setRuleName(ruleName);
        rule.setCategory(category);
        rule.setPriority(priority);
        rule.setDescription(description);
        rule.setVersion("1.0");
        rule.setEnabled(true);
        rule.setRuleType(ruleType);
        rule.setRuleEngine(ruleEngine);
        rule.setRuleScript(ruleScript);
        rule.setRuleConfig(objectMapper.writeValueAsString(ruleConfig));
        rule.setConditions(objectMapper.writeValueAsString(conditions));
        rule.setParameters(objectMapper.writeValueAsString(parameters));
        rule.setIsEconomic(true);
        rule.setEconomicImpact(economicImpact);
        rule.setRiskLevel(riskLevel);
        rule.setApprovalRequired(true);
        rule.setApprovalLevel(approvalLevel);
        rule.setAllowedUserGroups(String.join(",", allowedUserGroups));
        rule.setRestrictedUserGroups(String.join(",", restrictedUserGroups));
        rule.setCreatedBy("system");
        rule.setCreatedAt(LocalDateTime.now());
        rule.setStatus("ACTIVE");
        rule.setEffectiveFrom(LocalDateTime.now());
        rule.setTags(String.join(",", tags));
        rule.setMetadata(objectMapper.writeValueAsString(createMetadata(category, true)));
        
        return rule;
    }

    private EnrichmentRuleDefinition createNonEconomicRule(
            String ruleId, String ruleName, EnrichmentCategory category, Integer priority,
            String description, String ruleType, String ruleEngine, String ruleScript,
            Map<String, Object> ruleConfig, Map<String, Object> conditions, Map<String, Object> parameters,
            String economicImpact, String riskLevel, String approvalLevel,
            List<String> allowedUserGroups, List<String> restrictedUserGroups, List<String> tags) throws Exception {
        
        EnrichmentRuleDefinition rule = new EnrichmentRuleDefinition();
        rule.setRuleId(ruleId);
        rule.setRuleName(ruleName);
        rule.setCategory(category);
        rule.setPriority(priority);
        rule.setDescription(description);
        rule.setVersion("1.0");
        rule.setEnabled(true);
        rule.setRuleType(ruleType);
        rule.setRuleEngine(ruleEngine);
        rule.setRuleScript(ruleScript);
        rule.setRuleConfig(objectMapper.writeValueAsString(ruleConfig));
        rule.setConditions(objectMapper.writeValueAsString(conditions));
        rule.setParameters(objectMapper.writeValueAsString(parameters));
        rule.setIsEconomic(false);
        rule.setEconomicImpact(economicImpact);
        rule.setRiskLevel(riskLevel);
        rule.setApprovalRequired(false);
        rule.setApprovalLevel(approvalLevel);
        rule.setAllowedUserGroups(String.join(",", allowedUserGroups));
        rule.setRestrictedUserGroups(String.join(",", restrictedUserGroups));
        rule.setCreatedBy("system");
        rule.setCreatedAt(LocalDateTime.now());
        rule.setStatus("ACTIVE");
        rule.setEffectiveFrom(LocalDateTime.now());
        rule.setTags(String.join(",", tags));
        rule.setMetadata(objectMapper.writeValueAsString(createMetadata(category, false)));
        
        return rule;
    }

    private Map<String, Object> createMetadata(EnrichmentCategory category, boolean isEconomic) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("businessUnit", isEconomic ? "Trading" : "Operations");
        metadata.put("regulatoryApproval", category == EnrichmentCategory.COMPLIANCE || category == EnrichmentCategory.MARGIN);
        metadata.put("auditTrail", true);
        metadata.put("category", category.name());
        metadata.put("isEconomic", isEconomic);
        return metadata;
    }

    private void printSummary() {
        System.out.println("\n=== ENRICHMENT RULES SUMMARY ===");
        System.out.println("Total Rules: " + ruleRepository.count());
        System.out.println("Economic Rules: " + ruleRepository.countByIsEconomicTrue());
        System.out.println("Non-Economic Rules: " + ruleRepository.countByIsEconomicFalse());
        System.out.println("Active Rules: " + ruleRepository.countByStatus("ACTIVE"));
        System.out.println("================================");
    }
} 