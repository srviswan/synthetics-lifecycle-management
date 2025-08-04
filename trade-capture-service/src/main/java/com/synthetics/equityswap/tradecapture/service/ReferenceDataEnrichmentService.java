package com.synthetics.equityswap.tradecapture.service;

import com.synthetics.equityswap.tradecapture.model.Trade;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for enriching trade data with reference information
 */
@Service
public class ReferenceDataEnrichmentService {

    /**
     * Enriches trade with reference data
     */
    public Map<String, Object> enrichTradeWithReferenceData(Trade trade) {
        Map<String, Object> enrichmentResult = new HashMap<>();
        
        // Simulate reference data lookup
        Map<String, Object> referenceData = getReferenceDataForSymbol(trade.getSymbol());
        
        enrichmentResult.put("originalTrade", trade);
        enrichmentResult.put("referenceData", referenceData);
        enrichmentResult.put("enriched", true);
        enrichmentResult.put("message", "Trade enriched with reference data");
        
        return enrichmentResult;
    }

    /**
     * Simulates reference data lookup for a given symbol
     */
    private Map<String, Object> getReferenceDataForSymbol(String symbol) {
        Map<String, Object> referenceData = new HashMap<>();
        
        // Simulate reference data based on symbol
        switch (symbol.toUpperCase()) {
            case "TSLA":
                referenceData.put("companyName", "Tesla, Inc.");
                referenceData.put("sector", "Automotive");
                referenceData.put("exchange", "NASDAQ");
                referenceData.put("currency", "USD");
                referenceData.put("tickSize", new BigDecimal("0.01"));
                referenceData.put("lotSize", 100);
                break;
            case "NVDA":
                referenceData.put("companyName", "NVIDIA Corporation");
                referenceData.put("sector", "Technology");
                referenceData.put("exchange", "NASDAQ");
                referenceData.put("currency", "USD");
                referenceData.put("tickSize", new BigDecimal("0.01"));
                referenceData.put("lotSize", 100);
                break;
            case "AAPL":
                referenceData.put("companyName", "Apple Inc.");
                referenceData.put("sector", "Technology");
                referenceData.put("exchange", "NASDAQ");
                referenceData.put("currency", "USD");
                referenceData.put("tickSize", new BigDecimal("0.01"));
                referenceData.put("lotSize", 100);
                break;
            default:
                referenceData.put("companyName", "Unknown");
                referenceData.put("sector", "Unknown");
                referenceData.put("exchange", "Unknown");
                referenceData.put("currency", "USD");
                referenceData.put("tickSize", new BigDecimal("0.01"));
                referenceData.put("lotSize", 100);
                break;
        }
        
        return referenceData;
    }

    /**
     * Validates trade against reference data rules
     */
    public Map<String, Object> validateAgainstReferenceData(Trade trade) {
        Map<String, Object> validationResult = new HashMap<>();
        boolean isValid = true;
        String message = "Reference data validation passed";
        
        Map<String, Object> referenceData = getReferenceDataForSymbol(trade.getSymbol());
        
        // Check if symbol exists in reference data
        if ("Unknown".equals(referenceData.get("companyName"))) {
            isValid = false;
            message = "Symbol not found in reference data";
        }
        
        // Check lot size compliance
        Integer lotSize = (Integer) referenceData.get("lotSize");
        if (trade.getQuantity() % lotSize != 0) {
            isValid = false;
            message = "Quantity must be multiple of lot size: " + lotSize;
        }
        
        validationResult.put("isValid", isValid);
        validationResult.put("message", message);
        validationResult.put("referenceData", referenceData);
        return validationResult;
    }
} 