package com.synthetics.equityswap.tradecapture.service;

import com.synthetics.equityswap.tradecapture.model.EnrichedSwapBlotter;

import java.util.List;
import java.util.Map;

/**
 * Result of the enrichment process
 * Contains the enriched blotter and execution details
 */
public class EnrichmentResult {
    
    private String tradeId;
    private boolean success;
    private String errorMessage;
    private EnrichedSwapBlotter enrichedBlotter;
    private List<Map<String, Object>> ruleResults;
    private int totalRules;
    private int successfulRules;
    private long startTime;
    private long endTime;
    private int rulesApplied;
    private Map<String, Object> metadata;
    
    // Constructors
    public EnrichmentResult() {
        this.success = false;
        this.totalRules = 0;
        this.successfulRules = 0;
        this.rulesApplied = 0;
        this.startTime = 0;
        this.endTime = 0;
    }
    
    public EnrichmentResult(String tradeId) {
        this();
        this.tradeId = tradeId;
    }
    
    // Getters and Setters
    public String getTradeId() {
        return tradeId;
    }
    
    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public EnrichedSwapBlotter getEnrichedBlotter() {
        return enrichedBlotter;
    }
    
    public void setEnrichedBlotter(EnrichedSwapBlotter enrichedBlotter) {
        this.enrichedBlotter = enrichedBlotter;
    }
    
    public List<Map<String, Object>> getRuleResults() {
        return ruleResults;
    }
    
    public void setRuleResults(List<Map<String, Object>> ruleResults) {
        this.ruleResults = ruleResults;
    }
    
    public int getTotalRules() {
        return totalRules;
    }
    
    public void setTotalRules(int totalRules) {
        this.totalRules = totalRules;
    }
    
    public int getSuccessfulRules() {
        return successfulRules;
    }
    
    public void setSuccessfulRules(int successfulRules) {
        this.successfulRules = successfulRules;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public long getEndTime() {
        return endTime;
    }
    
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
    
    public int getRulesApplied() {
        return rulesApplied;
    }
    
    public void setRulesApplied(int rulesApplied) {
        this.rulesApplied = rulesApplied;
    }
    
    public long getExecutionTimeMs() {
        return endTime - startTime;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
    
    /**
     * Get success rate as percentage
     */
    public double getSuccessRate() {
        if (totalRules == 0) {
            return 0.0;
        }
        return (double) successfulRules / totalRules * 100.0;
    }
    
    /**
     * Check if all rules were successful
     */
    public boolean isAllRulesSuccessful() {
        return successfulRules == totalRules && totalRules > 0;
    }
    
    /**
     * Get failed rule results
     */
    public List<Map<String, Object>> getFailedRuleResults() {
        if (ruleResults == null) {
            return List.of();
        }
        return ruleResults.stream()
                .filter(result -> !(Boolean) result.getOrDefault("success", false))
                .toList();
    }
    
    /**
     * Get successful rule results
     */
    public List<Map<String, Object>> getSuccessfulRuleResults() {
        if (ruleResults == null) {
            return List.of();
        }
        return ruleResults.stream()
                .filter(result -> (Boolean) result.getOrDefault("success", false))
                .toList();
    }
    
    @Override
    public String toString() {
        return "EnrichmentResult{" +
                "tradeId='" + tradeId + '\'' +
                ", success=" + success +
                ", errorMessage='" + errorMessage + '\'' +
                ", totalRules=" + totalRules +
                ", successfulRules=" + successfulRules +
                ", rulesApplied=" + rulesApplied +
                ", successRate=" + getSuccessRate() + "%" +
                ", executionTimeMs=" + getExecutionTimeMs() +
                ", enrichedBlotter=" + (enrichedBlotter != null ? enrichedBlotter.getBlotterId() : "null") +
                '}';
    }
} 