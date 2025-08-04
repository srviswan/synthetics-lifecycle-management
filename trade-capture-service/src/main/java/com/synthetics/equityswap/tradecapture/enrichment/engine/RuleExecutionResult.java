package com.synthetics.equityswap.tradecapture.enrichment.engine;

import java.util.Map;

/**
 * Result of rule execution
 * Contains execution status, timing, and result data
 */
public class RuleExecutionResult {
    
    private String ruleId;
    private String ruleName;
    private boolean success;
    private String errorMessage;
    private long executionTimeMs;
    private Map<String, Object> resultData;
    
    // Constructors
    public RuleExecutionResult() {
        this.success = false;
        this.executionTimeMs = 0;
    }
    
    public RuleExecutionResult(String ruleId, String ruleName) {
        this();
        this.ruleId = ruleId;
        this.ruleName = ruleName;
    }
    
    // Getters and Setters
    public String getRuleId() {
        return ruleId;
    }
    
    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }
    
    public String getRuleName() {
        return ruleName;
    }
    
    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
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
    
    public long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    
    public Map<String, Object> getResultData() {
        return resultData;
    }
    
    public void setResultData(Map<String, Object> resultData) {
        this.resultData = resultData;
    }
    
    @Override
    public String toString() {
        return "RuleExecutionResult{" +
                "ruleId='" + ruleId + '\'' +
                ", ruleName='" + ruleName + '\'' +
                ", success=" + success +
                ", errorMessage='" + errorMessage + '\'' +
                ", executionTimeMs=" + executionTimeMs +
                ", resultData=" + resultData +
                '}';
    }
} 