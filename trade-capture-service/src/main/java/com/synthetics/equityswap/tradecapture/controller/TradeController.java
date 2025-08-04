package com.synthetics.equityswap.tradecapture.controller;

import com.synthetics.equityswap.tradecapture.model.Trade;
import com.synthetics.equityswap.tradecapture.repository.TradeRepository;
import com.synthetics.equityswap.tradecapture.service.TradeValidationService;
import com.synthetics.equityswap.tradecapture.service.ReferenceDataEnrichmentService;
import com.synthetics.equityswap.tradecapture.service.TradeTransformationService;
import com.synthetics.equityswap.tradecapture.service.KafkaTradeProducer;
import com.synthetics.equityswap.tradecapture.service.EnrichmentService;
import com.synthetics.equityswap.tradecapture.service.EnrichmentRuleManagementService;
import com.synthetics.equityswap.tradecapture.model.RawTradeMessage;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import com.synthetics.equityswap.tradecapture.enrichment.EnrichmentCategory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Enhanced Trade Controller for Trade Capture Service with full lifecycle management, Kafka integration, and Rule Engine
 */
@RestController
@RequestMapping("/api/v1/trades")
public class TradeController {

    @Autowired
    private TradeRepository tradeRepository;

    @Autowired
    private TradeValidationService tradeValidationService;

    @Autowired
    private ReferenceDataEnrichmentService referenceDataEnrichmentService;

    @Autowired
    private TradeTransformationService tradeTransformationService;

    @Autowired
    private KafkaTradeProducer kafkaTradeProducer;

    @Autowired
    private EnrichmentService enrichmentService;

    @Autowired
    private EnrichmentRuleManagementService enrichmentRuleManagementService;

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "trade-capture-service");
        response.put("message", "Trade Capture Service is running");
        response.put("capabilities", new String[]{
            "Raw trade ingestion and validation",
            "Reference data enrichment", 
            "Economic rules application",
            "Non-economic rules validation",
            "Cash trade → Derivative trade transformation",
            "Swap blotter creation",
            "Kafka message processing",
            "Rule Engine with priority-based execution"
        });
        return ResponseEntity.ok(response);
    }

    @PostMapping("/capture")
    public ResponseEntity<Map<String, Object>> captureTrade(@RequestBody Map<String, Object> tradeData) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 1. Create Trade object
            Trade trade = new Trade();
            trade.setTradeId((String) tradeData.get("tradeId"));
            trade.setSymbol((String) tradeData.get("symbol"));
            trade.setQuantity((Integer) tradeData.get("quantity"));
            trade.setPrice(new BigDecimal(tradeData.get("price").toString()));
            trade.setSide((String) tradeData.get("side"));
            trade.setTradeDate((String) tradeData.get("tradeDate"));
            trade.setCreatedAt(LocalDateTime.now());
            trade.setUpdatedAt(LocalDateTime.now());
            
            // 2. Enhanced trade validation using Rule Engine
            Map<String, Object> validationResult = tradeValidationService.validateTrade(trade);
            boolean isValidationPassed = (Boolean) validationResult.get("overallValid");
            
            if (!isValidationPassed) {
                response.put("status", "VALIDATION_FAILED");
                response.put("message", "Trade validation failed");
                response.put("validationDetails", validationResult);
                response.put("service", "trade-capture-service");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 3. Reference data enrichment
            Map<String, Object> enrichmentResult = referenceDataEnrichmentService.enrichTradeWithReferenceData(trade);
            Map<String, Object> referenceValidation = referenceDataEnrichmentService.validateAgainstReferenceData(trade);
            boolean isReferenceValid = (Boolean) referenceValidation.get("isValid");
            
            if (!isReferenceValid) {
                response.put("status", "REFERENCE_DATA_FAILED");
                response.put("message", "Reference data validation failed");
                response.put("referenceValidation", referenceValidation);
                response.put("service", "trade-capture-service");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 4. Save validated trade
            Trade savedTrade = tradeRepository.save(trade);
            
            // 5. Transform to derivative (if eligible)
            Map<String, Object> transformationEligibility = tradeTransformationService.validateTransformationEligibility(savedTrade);
            boolean isEligibleForTransformation = (Boolean) transformationEligibility.get("isEligible");
            
            Map<String, Object> transformationResult = null;
            Map<String, Object> blotterEntry = null;
            
            if (isEligibleForTransformation) {
                transformationResult = tradeTransformationService.transformCashToDerivative(savedTrade);
                Map<String, Object> derivativeTrade = (Map<String, Object>) transformationResult.get("derivativeTrade");
                blotterEntry = tradeTransformationService.createSwapBlotter(derivativeTrade);
            }
            
            // 6. Build comprehensive response
            response.put("status", "SUCCESS");
            response.put("message", "Trade captured and processed successfully");
            response.put("tradeId", savedTrade.getTradeId());
            response.put("validation", validationResult);
            response.put("enrichment", enrichmentResult);
            response.put("referenceValidation", referenceValidation);
            response.put("transformationEligible", isEligibleForTransformation);
            
            if (transformationResult != null) {
                response.put("transformation", transformationResult);
                response.put("blotterEntry", blotterEntry);
            }
            
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to capture trade: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{tradeId}")
    public ResponseEntity<Map<String, Object>> getTrade(@PathVariable("tradeId") String tradeId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Trade> trade = tradeRepository.findByTradeId(tradeId);
            
            if (trade.isPresent()) {
                Trade foundTrade = trade.get();
                response.put("tradeId", foundTrade.getTradeId());
                response.put("symbol", foundTrade.getSymbol());
                response.put("quantity", foundTrade.getQuantity());
                response.put("price", foundTrade.getPrice());
                response.put("side", foundTrade.getSide());
                response.put("tradeDate", foundTrade.getTradeDate());
                response.put("status", "FOUND");
                response.put("service", "trade-capture-service");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "NOT_FOUND");
                response.put("message", "Trade not found");
                response.put("tradeId", tradeId);
                response.put("service", "trade-capture-service");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to retrieve trade: " + e.getMessage());
            response.put("tradeId", tradeId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{tradeId}/validate")
    public ResponseEntity<Map<String, Object>> validateTrade(@PathVariable("tradeId") String tradeId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Trade> trade = tradeRepository.findByTradeId(tradeId);
            
            if (trade.isPresent()) {
                Trade foundTrade = trade.get();
                
                // Perform comprehensive validation using Rule Engine
                Map<String, Object> validationResult = tradeValidationService.validateTrade(foundTrade);
                Map<String, Object> referenceValidation = referenceDataEnrichmentService.validateAgainstReferenceData(foundTrade);
                Map<String, Object> transformationEligibility = tradeTransformationService.validateTransformationEligibility(foundTrade);
                
                response.put("tradeId", tradeId);
                response.put("validation", validationResult);
                response.put("referenceValidation", referenceValidation);
                response.put("transformationEligibility", transformationEligibility);
                response.put("status", "VALIDATION_COMPLETED");
                response.put("service", "trade-capture-service");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "NOT_FOUND");
                response.put("message", "Trade not found");
                response.put("tradeId", tradeId);
                response.put("service", "trade-capture-service");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to validate trade: " + e.getMessage());
            response.put("tradeId", tradeId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{tradeId}/transform")
    public ResponseEntity<Map<String, Object>> transformTrade(@PathVariable("tradeId") String tradeId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Trade> trade = tradeRepository.findByTradeId(tradeId);
            
            if (trade.isPresent()) {
                Trade foundTrade = trade.get();
                
                // Check transformation eligibility
                Map<String, Object> transformationEligibility = tradeTransformationService.validateTransformationEligibility(foundTrade);
                boolean isEligible = (Boolean) transformationEligibility.get("isEligible");
                
                if (!isEligible) {
                    response.put("status", "TRANSFORMATION_FAILED");
                    response.put("message", "Trade not eligible for transformation");
                    response.put("eligibilityCheck", transformationEligibility);
                    response.put("tradeId", tradeId);
                    response.put("service", "trade-capture-service");
                    return ResponseEntity.badRequest().body(response);
                }
                
                // Perform transformation
                Map<String, Object> transformationResult = tradeTransformationService.transformCashToDerivative(foundTrade);
                Map<String, Object> derivativeTrade = (Map<String, Object>) transformationResult.get("derivativeTrade");
                Map<String, Object> blotterEntry = tradeTransformationService.createSwapBlotter(derivativeTrade);
                
                response.put("tradeId", tradeId);
                response.put("transformation", transformationResult);
                response.put("blotterEntry", blotterEntry);
                response.put("status", "TRANSFORMATION_SUCCESS");
                response.put("service", "trade-capture-service");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "NOT_FOUND");
                response.put("message", "Trade not found");
                response.put("tradeId", tradeId);
                response.put("service", "trade-capture-service");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to transform trade: " + e.getMessage());
            response.put("tradeId", tradeId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Rule Engine Management Endpoints

    @GetMapping("/rules")
    public ResponseEntity<Map<String, Object>> getRules() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("rules", tradeValidationService.getAllRules());
        response.put("service", "trade-capture-service");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rules/statistics")
    public ResponseEntity<Map<String, Object>> getRuleStatistics() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("statistics", tradeValidationService.getRuleEngineStatistics());
        response.put("service", "trade-capture-service");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/rules/{ruleId}/enable")
    public ResponseEntity<Map<String, Object>> enableRule(@PathVariable("ruleId") String ruleId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            tradeValidationService.setRuleEnabled(ruleId, true);
            response.put("status", "SUCCESS");
            response.put("message", "Rule enabled successfully");
            response.put("ruleId", ruleId);
            response.put("enabled", true);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to enable rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/rules/{ruleId}/disable")
    public ResponseEntity<Map<String, Object>> disableRule(@PathVariable("ruleId") String ruleId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            tradeValidationService.setRuleEnabled(ruleId, false);
            response.put("status", "SUCCESS");
            response.put("message", "Rule disabled successfully");
            response.put("ruleId", ruleId);
            response.put("enabled", false);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to disable rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Kafka Testing Endpoints

    @PostMapping("/kafka/send-sample")
    public ResponseEntity<Map<String, Object>> sendSampleKafkaMessage() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            kafkaTradeProducer.sendSampleRawTrade();
            
            response.put("status", "SUCCESS");
            response.put("message", "Sample raw trade message sent to Kafka");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to send Kafka message: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/kafka/send-custom")
    public ResponseEntity<Map<String, Object>> sendCustomKafkaMessage(@RequestBody Map<String, Object> tradeData) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String sourceSystem = (String) tradeData.get("sourceSystem");
            String tradeId = (String) tradeData.get("tradeId");
            String symbol = (String) tradeData.get("symbol");
            Integer quantity = (Integer) tradeData.get("quantity");
            BigDecimal price = new BigDecimal(tradeData.get("price").toString());
            String side = (String) tradeData.get("side");
            String tradeDate = (String) tradeData.get("tradeDate");
            
            kafkaTradeProducer.sendCustomRawTrade(sourceSystem, tradeId, symbol, quantity, price, side, tradeDate);
            
            response.put("status", "SUCCESS");
            response.put("message", "Custom raw trade message sent to Kafka");
            response.put("tradeId", tradeId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to send custom Kafka message: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/kafka/send-bulk/{count}")
    public ResponseEntity<Map<String, Object>> sendBulkKafkaMessages(@PathVariable("count") int count) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            kafkaTradeProducer.sendMultipleSampleTrades(count);
            
            response.put("status", "SUCCESS");
            response.put("message", count + " sample raw trade messages sent to Kafka");
            response.put("count", count);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to send bulk Kafka messages: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ==================== ENRICHMENT ENDPOINTS ====================

    @PostMapping("/enrich")
    public ResponseEntity<Map<String, Object>> enrichTrade(@RequestBody Map<String, Object> tradeData) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Create RawTradeMessage from request data
            RawTradeMessage rawTrade = new RawTradeMessage();
            rawTrade.setTradeId((String) tradeData.get("tradeId"));
            rawTrade.setSymbol((String) tradeData.get("symbol"));
            rawTrade.setQuantity((Integer) tradeData.get("quantity"));
            rawTrade.setPrice(new BigDecimal(tradeData.get("price").toString()));
            rawTrade.setSide((String) tradeData.get("side"));
            rawTrade.setTradeDate((String) tradeData.get("tradeDate"));
            rawTrade.setClient((String) tradeData.get("client"));
            rawTrade.setCounterparty((String) tradeData.get("counterparty"));
            rawTrade.setMarket((String) tradeData.get("market"));
            
            // Perform enrichment
            var enrichmentResult = enrichmentService.enrichTrade(rawTrade);
            
            response.put("status", enrichmentResult.isSuccess() ? "SUCCESS" : "PARTIAL_SUCCESS");
            response.put("tradeId", enrichmentResult.getTradeId());
            response.put("enrichedBlotter", enrichmentResult.getEnrichedBlotter());
            response.put("totalRules", enrichmentResult.getTotalRules());
            response.put("successfulRules", enrichmentResult.getSuccessfulRules());
            response.put("successRate", enrichmentResult.getSuccessRate());
            response.put("executionTimeMs", enrichmentResult.getExecutionTimeMs());
            response.put("ruleResults", enrichmentResult.getRuleResults());
            
            if (!enrichmentResult.isSuccess()) {
                response.put("errorMessage", enrichmentResult.getErrorMessage());
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Enrichment failed: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/enrich/test-rule/{ruleId}")
    public ResponseEntity<Map<String, Object>> testRule(@PathVariable("ruleId") String ruleId, 
                                                       @RequestBody Map<String, Object> tradeData) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Convert trade data to RawTradeMessage
            RawTradeMessage rawTrade = new RawTradeMessage();
            rawTrade.setTradeId((String) tradeData.get("tradeId"));
            rawTrade.setSymbol((String) tradeData.get("symbol"));
            rawTrade.setQuantity((Integer) tradeData.get("quantity"));
            rawTrade.setPrice(new BigDecimal(tradeData.get("price").toString()));
            rawTrade.setSide((String) tradeData.get("side"));
            rawTrade.setTradeDate((String) tradeData.get("tradeDate"));
            rawTrade.setClient((String) tradeData.get("client"));
            rawTrade.setCounterparty((String) tradeData.get("counterparty"));
            rawTrade.setMarket((String) tradeData.get("market"));
            
            var ruleResult = enrichmentService.testRule(ruleId, rawTrade);
            
            response.put("status", (Boolean) ruleResult.get("success") ? "SUCCESS" : "FAILED");
            response.put("ruleId", ruleResult.get("ruleId"));
            response.put("success", ruleResult.get("success"));
            response.put("resultData", ruleResult);
            
            if (!(Boolean) ruleResult.getOrDefault("success", false)) {
                response.put("errorMessage", ruleResult.get("error"));
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Rule test failed: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/enrich/statistics")
    public ResponseEntity<Map<String, Object>> getEnrichmentStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            var stats = enrichmentService.getEnrichmentStats();
            response.put("status", "SUCCESS");
            response.put("statistics", stats);
            response.put("service", "trade-capture-service");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get enrichment statistics: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/enrich/clear-cache")
    public ResponseEntity<Map<String, Object>> clearEnrichmentCache() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            enrichmentService.clearRuleCache();
            response.put("status", "SUCCESS");
            response.put("message", "Enrichment cache cleared successfully");
            response.put("service", "trade-capture-service");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to clear enrichment cache: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // ==================== DEBUG ENDPOINTS ====================

    @PostMapping("/debug/create-test-rule")
    public ResponseEntity<Map<String, Object>> createTestRule() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Create a simple test rule programmatically
            EnrichmentRuleDefinition rule = new EnrichmentRuleDefinition();
            rule.setRuleId("DEBUG-TEST-001");
            rule.setRuleName("Debug Test Rule");
            rule.setCategory(EnrichmentCategory.SPREAD);
            rule.setPriority(1);
            rule.setDescription("Simple test rule for debugging Groovy engine");
            rule.setVersion("1.0");
            rule.setEnabled(true);
            rule.setRuleType("SPREAD_CALCULATION");
            rule.setRuleEngine("GROOVY");
            rule.setRuleScript("""
                // Simple test script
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
                ]
                """);
            rule.setRuleConfig("{\"defaultSpread\": 0.001}");
            rule.setConditions("{\"client\": [\"XYZ\", \"ABC\"]}");
            rule.setParameters("{\"spreadMultiplier\": 1.0}");
            rule.setIsEconomic(true);
            rule.setEconomicImpact("Test rule for debugging");
            rule.setRiskLevel("LOW");
            rule.setApprovalRequired(false);
            rule.setApprovalLevel("TRADER");
            rule.setAllowedUserGroups("TRADING_DESK");
            rule.setRestrictedUserGroups("COMPLIANCE");
            rule.setStatus("ACTIVE");
            rule.setEffectiveFrom(LocalDateTime.now());
            rule.setTags("debug,test,groovy");
            rule.setMetadata("{\"test\": true, \"debug\": true}");
            
            // Use the enrichment rule management service to create the rule
            EnrichmentRuleDefinition savedRule = enrichmentRuleManagementService.createRule(rule, "system");
            
            response.put("status", "SUCCESS");
            response.put("message", "Test rule created successfully");
            response.put("ruleId", savedRule.getRuleId());
            response.put("ruleName", savedRule.getRuleName());
            response.put("ruleStatus", savedRule.getStatus());
            response.put("service", "trade-capture-service");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to create test rule: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/debug/activate-test-rule")
    public ResponseEntity<Map<String, Object>> activateTestRule() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get the existing rule and update its status to ACTIVE
            EnrichmentRuleDefinition rule = enrichmentRuleManagementService.getRule("DEBUG-TEST-001");
            rule.setStatus("ACTIVE");
            rule.setEnabled(true);
            
            // Update the rule
            EnrichmentRuleDefinition updatedRule = enrichmentRuleManagementService.updateRule("DEBUG-TEST-001", rule, "system");
            
            response.put("status", "SUCCESS");
            response.put("message", "Test rule activated successfully");
            response.put("ruleId", updatedRule.getRuleId());
            response.put("ruleName", updatedRule.getRuleName());
            response.put("ruleStatus", updatedRule.getStatus());
            response.put("service", "trade-capture-service");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to activate test rule: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.internalServerError().body(response);
        }
    }
} 