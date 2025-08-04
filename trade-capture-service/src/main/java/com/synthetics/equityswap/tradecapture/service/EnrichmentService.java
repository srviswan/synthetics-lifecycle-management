package com.synthetics.equityswap.tradecapture.service;

import com.synthetics.equityswap.tradecapture.enrichment.engine.PythonRuleEngine;
import com.synthetics.equityswap.tradecapture.enrichment.engine.RuleExecutionResult;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import com.synthetics.equityswap.tradecapture.model.RawTradeMessage;
import com.synthetics.equityswap.tradecapture.model.EnrichedSwapBlotter;
import com.synthetics.equityswap.tradecapture.repository.EnrichmentRuleDefinitionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.math.BigDecimal;

/**
 * Service for enriching raw trades into fully processed swap blotters
 * Orchestrates the application of enrichment rules using the Groovy rule engine
 */
@Service
public class EnrichmentService {

    private static final Logger logger = LoggerFactory.getLogger(EnrichmentService.class);

    @Autowired
    private PythonRuleEngine pythonRuleEngine;

    @Autowired
    private EnrichmentRuleDefinitionRepository ruleRepository;

    /**
     * Enrich a raw trade message by applying all applicable rules
     */
    public EnrichmentResult enrichTrade(RawTradeMessage rawTrade) {
        EnrichmentResult result = new EnrichmentResult();
        result.setTradeId(rawTrade.getTradeId());
        result.setStartTime(System.currentTimeMillis());
        
        try {
            // Create initial blotter from raw trade
            EnrichedSwapBlotter blotter = new EnrichedSwapBlotter(rawTrade);
            
            // Get applicable rules
            List<EnrichmentRuleDefinition> applicableRules = getApplicableRules(rawTrade);
            result.setRulesApplied(applicableRules.size());
            
            List<Map<String, Object>> ruleResults = new ArrayList<>();
            
            // Apply each rule
            for (EnrichmentRuleDefinition rule : applicableRules) {
                try {
                    Map<String, Object> ruleResult = pythonRuleEngine.executeRule(rule, rawTrade, blotter);
                    ruleResults.add(ruleResult);
                    
                    // Update blotter based on rule result
                    if (ruleResult.containsKey("spread")) {
                        blotter.setSpread(new BigDecimal(ruleResult.get("spread").toString()));
                    }
                    if (ruleResult.containsKey("fee")) {
                        blotter.setFee(new BigDecimal(ruleResult.get("fee").toString()));
                    }
                    if (ruleResult.containsKey("currency")) {
                        blotter.setCurrency(ruleResult.get("currency").toString());
                    }
                    if (ruleResult.containsKey("riskLevel")) {
                        blotter.setRiskLevel(ruleResult.get("riskLevel").toString());
                    }
                    
                } catch (Exception e) {
                    logger.error("Error executing rule {}: {}", rule.getRuleId(), e.getMessage());
                    Map<String, Object> errorResult = new HashMap<>();
                    errorResult.put("ruleId", rule.getRuleId());
                    errorResult.put("success", false);
                    errorResult.put("error", e.getMessage());
                    ruleResults.add(errorResult);
                }
            }
            
            result.setEnrichedBlotter(blotter);
            result.setRuleResults(ruleResults);
            result.setSuccess(true);
            
        } catch (Exception e) {
            logger.error("Error enriching trade {}: {}", rawTrade.getTradeId(), e.getMessage());
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
        }
        
        result.setEndTime(System.currentTimeMillis());
        return result;
    }
    
    /**
     * Get applicable rules for a trade, ordered by priority
     */
    private List<EnrichmentRuleDefinition> getApplicableRules(RawTradeMessage rawTrade) {
        
        // Get all active rules
        List<EnrichmentRuleDefinition> activeRules = ruleRepository.findByStatusAndEnabledTrueOrderByPriorityAsc("ACTIVE");
        
        // Filter rules based on trade attributes
        return activeRules.stream()
                .filter(rule -> isRuleApplicable(rule, rawTrade))
                .sorted(Comparator.comparing(EnrichmentRuleDefinition::getPriority))
                .collect(Collectors.toList());
    }
    
    /**
     * Check if a rule is applicable to the given trade
     */
    private boolean isRuleApplicable(EnrichmentRuleDefinition rule, RawTradeMessage rawTrade) {
        
        // Basic applicability checks
        if (rule.getConditions() == null || rule.getConditions().trim().isEmpty()) {
            return true; // No conditions means rule applies to all trades
        }
        
        try {
            // Simple condition checking - in production, this would be more sophisticated
            String conditions = rule.getConditions().toLowerCase();
            
            // Check client condition
            if (conditions.contains("client") && rawTrade.getClient() != null) {
                if (!conditions.contains(rawTrade.getClient().toLowerCase())) {
                    return false;
                }
            }
            
            // Check market condition
            if (conditions.contains("market") && rawTrade.getMarket() != null) {
                if (!conditions.contains(rawTrade.getMarket().toLowerCase())) {
                    return false;
                }
            }
            
            // Check side condition
            if (conditions.contains("side") && rawTrade.getSide() != null) {
                if (!conditions.contains(rawTrade.getSide().toLowerCase())) {
                    return false;
                }
            }
            
            return true;
            
        } catch (Exception e) {
            logger.warn("Error checking rule applicability for rule {}: {}", rule.getRuleId(), e.getMessage());
            return false;
        }
    }
    
    /**
     * Generate a unique blotter ID
     */
    private String generateBlotterId(String tradeId) {
        return "BLOTTER_" + tradeId + "_" + System.currentTimeMillis();
    }
    
    /**
     * Test a specific rule with provided trade data
     */
    public Map<String, Object> testRule(String ruleId, RawTradeMessage rawTrade) {
        EnrichmentRuleDefinition rule = ruleRepository.findByRuleId(ruleId)
                .orElseThrow(() -> new RuntimeException("Rule not found: " + ruleId));
        
        EnrichedSwapBlotter testBlotter = new EnrichedSwapBlotter(rawTrade);
        
        return pythonRuleEngine.executeRule(rule, rawTrade, testBlotter);
    }
    
    /**
     * Get enrichment statistics
     */
    public Map<String, Object> getEnrichmentStats() {
        
        long totalRules = ruleRepository.count();
        long activeRules = ruleRepository.countByStatusAndEnabledTrue("ACTIVE");
        long economicRules = ruleRepository.countByIsEconomicTrue();
        long nonEconomicRules = ruleRepository.countByIsEconomicFalse();
        
        Map<String, Object> cacheStats = pythonRuleEngine.getCacheStats();
        
        return Map.of(
            "totalRules", totalRules,
            "activeRules", activeRules,
            "economicRules", economicRules,
            "nonEconomicRules", nonEconomicRules,
            "cacheStats", cacheStats
        );
    }
    
    /**
     * Clear the rule engine cache
     */
    public void clearRuleCache() {
        pythonRuleEngine.clearCache();
        logger.info("Rule engine cache cleared");
    }
} 