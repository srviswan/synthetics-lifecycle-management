package com.synthetics.equityswap.tradecapture.service;

import com.synthetics.equityswap.tradecapture.model.Trade;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for transforming cash trades to derivative trades
 */
@Service
public class TradeTransformationService {

    /**
     * Transforms a cash trade to a derivative trade
     */
    public Map<String, Object> transformCashToDerivative(Trade cashTrade) {
        Map<String, Object> transformationResult = new HashMap<>();
        
        // Create derivative trade structure
        Map<String, Object> derivativeTrade = new HashMap<>();
        derivativeTrade.put("originalTradeId", cashTrade.getTradeId());
        derivativeTrade.put("derivativeTradeId", "DERIV-" + cashTrade.getTradeId());
        derivativeTrade.put("underlyingSymbol", cashTrade.getSymbol());
        derivativeTrade.put("notionalAmount", cashTrade.getPrice().multiply(new BigDecimal(cashTrade.getQuantity())));
        derivativeTrade.put("contractType", "EQUITY_SWAP");
        derivativeTrade.put("direction", cashTrade.getSide());
        derivativeTrade.put("effectiveDate", cashTrade.getTradeDate());
        derivativeTrade.put("maturityDate", calculateMaturityDate(cashTrade.getTradeDate()));
        derivativeTrade.put("strikePrice", cashTrade.getPrice());
        derivativeTrade.put("quantity", cashTrade.getQuantity());
        derivativeTrade.put("counterparty", "DEFAULT_COUNTERPARTY");
        derivativeTrade.put("status", "PENDING_CONFIRMATION");
        derivativeTrade.put("createdAt", LocalDateTime.now());
        
        transformationResult.put("cashTrade", cashTrade);
        transformationResult.put("derivativeTrade", derivativeTrade);
        transformationResult.put("transformed", true);
        transformationResult.put("message", "Cash trade successfully transformed to derivative");
        
        return transformationResult;
    }

    /**
     * Calculates maturity date based on trade date
     */
    private String calculateMaturityDate(String tradeDate) {
        // Simple logic: add 1 year to trade date
        // In a real implementation, this would use proper date parsing and business logic
        return tradeDate + "-MATURITY";
    }

    /**
     * Creates a swap blotter entry
     */
    public Map<String, Object> createSwapBlotter(Map<String, Object> derivativeTrade) {
        Map<String, Object> blotterEntry = new HashMap<>();
        
        blotterEntry.put("blotterId", "BLOTTER-" + System.currentTimeMillis());
        blotterEntry.put("tradeId", derivativeTrade.get("derivativeTradeId"));
        blotterEntry.put("symbol", derivativeTrade.get("underlyingSymbol"));
        blotterEntry.put("contractType", derivativeTrade.get("contractType"));
        blotterEntry.put("direction", derivativeTrade.get("direction"));
        blotterEntry.put("notional", derivativeTrade.get("notionalAmount"));
        blotterEntry.put("strike", derivativeTrade.get("strikePrice"));
        blotterEntry.put("quantity", derivativeTrade.get("quantity"));
        blotterEntry.put("counterparty", derivativeTrade.get("counterparty"));
        blotterEntry.put("status", derivativeTrade.get("status"));
        blotterEntry.put("effectiveDate", derivativeTrade.get("effectiveDate"));
        blotterEntry.put("maturityDate", derivativeTrade.get("maturityDate"));
        blotterEntry.put("createdAt", LocalDateTime.now());
        
        return blotterEntry;
    }

    /**
     * Validates if trade can be transformed to derivative
     */
    public Map<String, Object> validateTransformationEligibility(Trade cashTrade) {
        Map<String, Object> validationResult = new HashMap<>();
        boolean isEligible = true;
        String message = "Trade is eligible for transformation";
        
        // Check minimum notional
        BigDecimal notional = cashTrade.getPrice().multiply(new BigDecimal(cashTrade.getQuantity()));
        if (notional.compareTo(new BigDecimal("10000")) < 0) {
            isEligible = false;
            message = "Notional amount below minimum threshold for derivative transformation";
        }
        
        // Check if symbol is supported for derivatives
        if (!isSymbolSupportedForDerivatives(cashTrade.getSymbol())) {
            isEligible = false;
            message = "Symbol not supported for derivative trading";
        }
        
        validationResult.put("isEligible", isEligible);
        validationResult.put("message", message);
        validationResult.put("notionalAmount", notional);
        
        return validationResult;
    }

    /**
     * Checks if symbol is supported for derivative trading
     */
    private boolean isSymbolSupportedForDerivatives(String symbol) {
        // Simulate supported symbols for derivatives
        String[] supportedSymbols = {"TSLA", "NVDA", "AAPL", "MSFT", "GOOGL"};
        for (String supported : supportedSymbols) {
            if (supported.equalsIgnoreCase(symbol)) {
                return true;
            }
        }
        return false;
    }
} 