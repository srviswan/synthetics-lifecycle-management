package com.synthetics.equityswap.tradecapture.enrichment.engine;

import com.synthetics.equityswap.tradecapture.model.RawTradeMessage;
import com.synthetics.equityswap.tradecapture.model.EnrichedSwapBlotter;
import com.synthetics.equityswap.tradecapture.enrichment.EnrichmentCategory;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Execution context for rule processing
 * Contains all data and configuration needed for rule execution
 */
public class RuleExecutionContext {
    
    private RawTradeMessage rawTrade;
    private EnrichedSwapBlotter currentBlotter;
    private Map<String, Object> ruleConfig;
    private Map<String, Object> ruleParameters;
    private Map<String, Object> ruleConditions;
    private LocalDateTime executionTime;
    private int rulePriority;
    private EnrichmentCategory ruleCategory;
    
    // Getters and Setters
    public RawTradeMessage getRawTrade() {
        return rawTrade;
    }
    
    public void setRawTrade(RawTradeMessage rawTrade) {
        this.rawTrade = rawTrade;
    }
    
    public EnrichedSwapBlotter getCurrentBlotter() {
        return currentBlotter;
    }
    
    public void setCurrentBlotter(EnrichedSwapBlotter currentBlotter) {
        this.currentBlotter = currentBlotter;
    }
    
    public Map<String, Object> getRuleConfig() {
        return ruleConfig;
    }
    
    public void setRuleConfig(Map<String, Object> ruleConfig) {
        this.ruleConfig = ruleConfig;
    }
    
    public Map<String, Object> getRuleParameters() {
        return ruleParameters;
    }
    
    public void setRuleParameters(Map<String, Object> ruleParameters) {
        this.ruleParameters = ruleParameters;
    }
    
    public Map<String, Object> getRuleConditions() {
        return ruleConditions;
    }
    
    public void setRuleConditions(Map<String, Object> ruleConditions) {
        this.ruleConditions = ruleConditions;
    }
    
    public LocalDateTime getExecutionTime() {
        return executionTime;
    }
    
    public void setExecutionTime(LocalDateTime executionTime) {
        this.executionTime = executionTime;
    }
    
    public int getRulePriority() {
        return rulePriority;
    }
    
    public void setRulePriority(int rulePriority) {
        this.rulePriority = rulePriority;
    }
    
    public EnrichmentCategory getRuleCategory() {
        return ruleCategory;
    }
    
    public void setRuleCategory(EnrichmentCategory ruleCategory) {
        this.ruleCategory = ruleCategory;
    }
} 