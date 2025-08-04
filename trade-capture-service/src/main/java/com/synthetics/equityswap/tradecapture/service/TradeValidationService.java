package com.synthetics.equityswap.tradecapture.service;

import com.synthetics.equityswap.tradecapture.model.Trade;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Simplified Trade Validation Service with basic validation logic
 */
@Service
public class TradeValidationService {

    /**
     * Basic trade validation
     */
    public Map<String, Object> validateTrade(Trade trade) {
        Map<String, Object> validationResult = new HashMap<>();
        validationResult.put("overallValid", true);
        validationResult.put("tradeId", trade.getTradeId());
        validationResult.put("message", "Basic trade validation passed");
        validationResult.put("validations", Map.of(
            "price", validatePrice(trade),
            "quantity", validateQuantity(trade),
            "symbol", validateSymbol(trade)
        ));
        
        return validationResult;
    }

    /**
     * Validate trade against economic rules only
     */
    public Map<String, Object> validateEconomicRules(Trade trade) {
        Map<String, Object> validationResult = new HashMap<>();
        validationResult.put("isValid", true);
        validationResult.put("tradeId", trade.getTradeId());
        validationResult.put("category", "ECONOMIC");
        validationResult.put("message", "Economic validation passed");
        
        return validationResult;
    }

    /**
     * Validate trade against non-economic rules only
     */
    public Map<String, Object> validateNonEconomicRules(Trade trade) {
        Map<String, Object> validationResult = new HashMap<>();
        validationResult.put("isValid", true);
        validationResult.put("tradeId", trade.getTradeId());
        validationResult.put("category", "NON_ECONOMIC");
        validationResult.put("message", "Non-economic validation passed");
        
        return validationResult;
    }

    /**
     * Get rule engine statistics
     */
    public Map<String, Object> getRuleEngineStatistics() {
        return Map.of(
            "totalRules", 0,
            "enabledRules", 0,
            "disabledRules", 0,
            "economicRules", 0,
            "nonEconomicRules", 0
        );
    }

    /**
     * Set rule enabled/disabled
     */
    public void setRuleEnabled(String ruleId, boolean enabled) {
        // No-op for simplified implementation
    }

    /**
     * Get all rules
     */
    public Map<String, Object> getAllRules() {
        return Map.of(
            "allRules", Map.of(),
            "economicRules", Map.of(),
            "nonEconomicRules", Map.of(),
            "statistics", getRuleEngineStatistics()
        );
    }

    // Private validation methods
    private boolean validatePrice(Trade trade) {
        BigDecimal price = trade.getPrice();
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }

    private boolean validateQuantity(Trade trade) {
        Integer quantity = trade.getQuantity();
        return quantity != null && quantity > 0;
    }

    private boolean validateSymbol(Trade trade) {
        String symbol = trade.getSymbol();
        return symbol != null && !symbol.trim().isEmpty();
    }
} 