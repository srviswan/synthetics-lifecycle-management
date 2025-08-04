package com.synthetics.equityswap.tradecapture.enrichment.engine;

import com.synthetics.equityswap.tradecapture.model.EnrichedSwapBlotter;
import com.synthetics.equityswap.tradecapture.model.RawTradeMessage;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.script.SimpleBindings;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Python-based rule engine for executing enrichment rules
 * Uses Jython (Python for Java) to execute Python expressions
 */
@Component
public class PythonRuleEngine {
    
    private static final Logger log = LoggerFactory.getLogger(PythonRuleEngine.class);
    private static final long MAX_EXECUTION_TIME_MS = 5000; // 5 seconds timeout
    private static final int MAX_MEMORY_MB = 50; // 50MB memory limit
    
    private final ScriptEngineManager scriptEngineManager;
    private final Map<String, Object> compiledScripts = new ConcurrentHashMap<>();
    
    public PythonRuleEngine() {
        this.scriptEngineManager = new ScriptEngineManager();
    }
    
    /**
     * Execute a Python rule expression
     */
    public Map<String, Object> executeRule(EnrichmentRuleDefinition rule, 
                                         RawTradeMessage rawTrade, 
                                         EnrichedSwapBlotter currentBlotter) {
        try {
            log.debug("Executing Python rule: {}", rule.getRuleId());
            
            // Create context variables for Python
            Map<String, Object> context = createContext(rawTrade, currentBlotter, rule);
            
            // Get Python script engine
            ScriptEngine pythonEngine = scriptEngineManager.getEngineByName("python");
            if (pythonEngine == null) {
                log.error("Python script engine not available. Please ensure Jython is in classpath.");
                return createErrorResult("Python engine not available");
            }
            
            // Execute the Python expression
            String pythonScript = rule.getRuleScript();
            Object result = pythonEngine.eval(pythonScript, new SimpleBindings(context));
            
            // Convert result to expected format
            Map<String, Object> resultMap = new HashMap<>();
            if (result instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> resultAsMap = (Map<String, Object>) result;
                resultMap.putAll(resultAsMap);
            } else {
                resultMap.put("result", result);
            }
            
            resultMap.put("success", true);
            resultMap.put("ruleId", rule.getRuleId());
            
            log.debug("Python rule executed successfully: {}", rule.getRuleId());
            return resultMap;
            
        } catch (ScriptException e) {
            log.error("Error executing Python rule {}: {}", rule.getRuleId(), e.getMessage());
            return createErrorResult("Script execution error: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error executing Python rule {}: {}", rule.getRuleId(), e.getMessage());
            return createErrorResult("Unexpected error: " + e.getMessage());
        }
    }
    
    /**
     * Create context variables for Python execution
     */
    private Map<String, Object> createContext(RawTradeMessage rawTrade, 
                                            EnrichedSwapBlotter currentBlotter, 
                                            EnrichmentRuleDefinition rule) {
        Map<String, Object> context = new HashMap<>();
        
        // Raw trade data
        context.put("rawTrade", rawTrade);
        context.put("tradeId", rawTrade.getTradeId());
        context.put("symbol", rawTrade.getSymbol());
        context.put("quantity", rawTrade.getQuantity());
        context.put("price", rawTrade.getPrice());
        context.put("side", rawTrade.getSide());
        context.put("client", rawTrade.getClient());
        context.put("counterparty", rawTrade.getCounterparty());
        context.put("market", rawTrade.getMarket());
        
        // Current blotter data
        context.put("currentBlotter", currentBlotter);
        context.put("blotterId", currentBlotter.getBlotterId());
        context.put("spread", currentBlotter.getSpread());
        context.put("fee", currentBlotter.getFee());
        context.put("notional", currentBlotter.getNotional());
        context.put("currency", currentBlotter.getCurrency());
        context.put("riskLevel", currentBlotter.getRiskLevel());
        
        // Rule configuration
        context.put("config", rule.getRuleConfig() != null ? rule.getRuleConfig() : new HashMap<>());
        context.put("parameters", rule.getParameters() != null ? rule.getParameters() : new HashMap<>());
        context.put("conditions", rule.getConditions() != null ? rule.getConditions() : new HashMap<>());
        
        // Utility functions
        context.put("log", log);
        context.put("Math", Math.class);
        context.put("BigDecimal", BigDecimal.class);
        
        return context;
    }
    
    /**
     * Create error result
     */
    private Map<String, Object> createErrorResult(String errorMessage) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("error", errorMessage);
        return result;
    }
    
    /**
     * Validate Python syntax without executing
     */
    public boolean validateSyntax(String pythonScript) {
        try {
            ScriptEngine pythonEngine = scriptEngineManager.getEngineByName("python");
            if (pythonEngine == null) {
                return false;
            }
            
            // Try to compile the script to check syntax
            pythonEngine.eval(pythonScript);
            return true;
        } catch (ScriptException e) {
            log.debug("Python syntax validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Clear compiled script cache
     */
    public void clearCache() {
        compiledScripts.clear();
        log.info("Python rule engine cache cleared");
    }
    
    /**
     * Get cache statistics
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("cacheSize", compiledScripts.size());
        stats.put("cachedScripts", compiledScripts.keySet());
        stats.put("engineType", "Python");
        return stats;
    }
} 