package com.synthetics.equityswap.tradecapture.controller;

import com.synthetics.equityswap.tradecapture.enrichment.EnrichmentCategory;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import com.synthetics.equityswap.tradecapture.service.EnrichmentRuleManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing enrichment rule definitions
 * Supports separate management of Economic and Non-Economic rules
 */
@RestController
@RequestMapping("/api/v1/enrichment-rules")
public class EnrichmentRuleController {

    @Autowired
    private EnrichmentRuleManagementService ruleManagementService;

    /**
     * Get all enrichment rules
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRules() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getAllRules();
            
            response.put("status", "SUCCESS");
            response.put("message", "Rules retrieved successfully");
            response.put("rules", rules);
            response.put("totalCount", rules.size());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to retrieve rules: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Create a new enrichment rule
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createRule(@RequestBody EnrichmentRuleDefinition ruleDefinition,
                                                         @RequestParam(value = "createdBy", required = false) String createdBy) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition createdRule = ruleManagementService.createRule(ruleDefinition, createdBy);
            
            response.put("status", "SUCCESS");
            response.put("message", "Enrichment rule created successfully");
            response.put("ruleId", createdRule.getRuleId());
            response.put("version", createdRule.getVersion());
            response.put("status", createdRule.getStatus());
            response.put("isEconomic", createdRule.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to create enrichment rule: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update an existing rule
     */
    @PutMapping("/{ruleId}")
    public ResponseEntity<Map<String, Object>> updateRule(@PathVariable("ruleId") String ruleId,
                                                         @RequestBody EnrichmentRuleDefinition updatedRule,
                                                         @RequestParam(value = "updatedBy", required = false) String updatedBy) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition updated = ruleManagementService.updateRule(ruleId, updatedRule, updatedBy);
            
            response.put("status", "SUCCESS");
            response.put("message", "Enrichment rule updated successfully");
            response.put("ruleId", updated.getRuleId());
            response.put("version", updated.getVersion());
            response.put("status", updated.getStatus());
            response.put("isEconomic", updated.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to update enrichment rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Submit rule for approval
     */
    @PostMapping("/{ruleId}/submit")
    public ResponseEntity<Map<String, Object>> submitForApproval(@PathVariable("ruleId") String ruleId,
                                                                @RequestParam(value = "submittedBy", required = false) String submittedBy) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition rule = ruleManagementService.submitForApproval(ruleId, submittedBy);
            
            response.put("status", "SUCCESS");
            response.put("message", "Rule submitted for approval successfully");
            response.put("ruleId", rule.getRuleId());
            response.put("status", rule.getStatus());
            response.put("isEconomic", rule.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to submit rule for approval: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Approve a rule
     */
    @PostMapping("/{ruleId}/approve")
    public ResponseEntity<Map<String, Object>> approveRule(@PathVariable("ruleId") String ruleId,
                                                          @RequestParam(value = "approvedBy", required = false) String approvedBy) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition rule = ruleManagementService.approveRule(ruleId, approvedBy);
            
            response.put("status", "SUCCESS");
            response.put("message", "Rule approved successfully");
            response.put("ruleId", rule.getRuleId());
            response.put("status", rule.getStatus());
            response.put("approvedBy", rule.getApprovedBy());
            response.put("isEconomic", rule.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to approve rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Activate a rule
     */
    @PostMapping("/{ruleId}/activate")
    public ResponseEntity<Map<String, Object>> activateRule(@PathVariable("ruleId") String ruleId,
                                                           @RequestParam(value = "activatedBy", required = false) String activatedBy) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition rule = ruleManagementService.activateRule(ruleId, activatedBy);
            
            response.put("status", "SUCCESS");
            response.put("message", "Rule activated successfully");
            response.put("ruleId", rule.getRuleId());
            response.put("status", rule.getStatus());
            response.put("isEconomic", rule.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to activate rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Deactivate a rule
     */
    @PostMapping("/{ruleId}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateRule(@PathVariable("ruleId") String ruleId,
                                                             @RequestParam(value = "deactivatedBy", required = false) String deactivatedBy) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition rule = ruleManagementService.deactivateRule(ruleId, deactivatedBy);
            
            response.put("status", "SUCCESS");
            response.put("message", "Rule deactivated successfully");
            response.put("ruleId", rule.getRuleId());
            response.put("status", rule.getStatus());
            response.put("isEconomic", rule.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to deactivate rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Enable/disable a rule
     */
    @PostMapping("/{ruleId}/enable")
    public ResponseEntity<Map<String, Object>> setRuleEnabled(@PathVariable("ruleId") String ruleId,
                                                             @RequestParam(value = "enabled") boolean enabled,
                                                             @RequestParam(value = "updatedBy", required = false) String updatedBy) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition rule = ruleManagementService.setRuleEnabled(ruleId, enabled, updatedBy);
            
            response.put("status", "SUCCESS");
            response.put("message", "Rule enabled status updated successfully");
            response.put("ruleId", rule.getRuleId());
            response.put("enabled", rule.getEnabled());
            response.put("isEconomic", rule.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to update rule enabled status: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Delete a rule
     */
    @DeleteMapping("/{ruleId}")
    public ResponseEntity<Map<String, Object>> deleteRule(@PathVariable("ruleId") String ruleId,
                                                         @RequestParam(value = "deletedBy", required = false) String deletedBy) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            ruleManagementService.deleteRule(ruleId, deletedBy);
            
            response.put("status", "SUCCESS");
            response.put("message", "Rule deleted successfully");
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to delete rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ECONOMIC RULES ENDPOINTS

    /**
     * Get all economic rules
     */
    @GetMapping("/economic")
    public ResponseEntity<Map<String, Object>> getEconomicRules() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getEconomicRules();
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("count", rules.size());
            response.put("ruleType", "ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get economic rules: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get active economic rules
     */
    @GetMapping("/economic/active")
    public ResponseEntity<Map<String, Object>> getActiveEconomicRules() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getActiveEconomicRules();
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("count", rules.size());
            response.put("ruleType", "ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get active economic rules: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get economic rules by category
     */
    @GetMapping("/economic/category/{category}")
    public ResponseEntity<Map<String, Object>> getEconomicRulesByCategory(@PathVariable("category") EnrichmentCategory category) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getEconomicRulesByCategory(category);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("category", category);
            response.put("count", rules.size());
            response.put("ruleType", "ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get economic rules by category: " + e.getMessage());
            response.put("category", category);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get economic rules by risk level
     */
    @GetMapping("/economic/risk/{riskLevel}")
    public ResponseEntity<Map<String, Object>> getEconomicRulesByRiskLevel(@PathVariable("riskLevel") String riskLevel) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getEconomicRulesByRiskLevel(riskLevel);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("riskLevel", riskLevel);
            response.put("count", rules.size());
            response.put("ruleType", "ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get economic rules by risk level: " + e.getMessage());
            response.put("riskLevel", riskLevel);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get economic rules by user group
     */
    @GetMapping("/economic/user-group/{userGroup}")
    public ResponseEntity<Map<String, Object>> getEconomicRulesByUserGroup(@PathVariable("userGroup") String userGroup) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getEconomicRulesByUserGroup(userGroup);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("userGroup", userGroup);
            response.put("count", rules.size());
            response.put("ruleType", "ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get economic rules by user group: " + e.getMessage());
            response.put("userGroup", userGroup);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // NON-ECONOMIC RULES ENDPOINTS

    /**
     * Get all non-economic rules
     */
    @GetMapping("/non-economic")
    public ResponseEntity<Map<String, Object>> getNonEconomicRules() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getNonEconomicRules();
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("count", rules.size());
            response.put("ruleType", "NON_ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get non-economic rules: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get active non-economic rules
     */
    @GetMapping("/non-economic/active")
    public ResponseEntity<Map<String, Object>> getActiveNonEconomicRules() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getActiveNonEconomicRules();
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("count", rules.size());
            response.put("ruleType", "NON_ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get active non-economic rules: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get non-economic rules by category
     */
    @GetMapping("/non-economic/category/{category}")
    public ResponseEntity<Map<String, Object>> getNonEconomicRulesByCategory(@PathVariable("category") EnrichmentCategory category) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getNonEconomicRulesByCategory(category);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("category", category);
            response.put("count", rules.size());
            response.put("ruleType", "NON_ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get non-economic rules by category: " + e.getMessage());
            response.put("category", category);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get non-economic rules by user group
     */
    @GetMapping("/non-economic/user-group/{userGroup}")
    public ResponseEntity<Map<String, Object>> getNonEconomicRulesByUserGroup(@PathVariable("userGroup") String userGroup) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getNonEconomicRulesByUserGroup(userGroup);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("userGroup", userGroup);
            response.put("count", rules.size());
            response.put("ruleType", "NON_ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get non-economic rules by user group: " + e.getMessage());
            response.put("userGroup", userGroup);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // GENERAL RULE ENDPOINTS

    /**
     * Get rule by ID
     */
    @GetMapping("/{ruleId}")
    public ResponseEntity<Map<String, Object>> getRule(@PathVariable("ruleId") String ruleId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition rule = ruleManagementService.getRule(ruleId);
            
            response.put("status", "SUCCESS");
            response.put("rule", rule);
            response.put("isEconomic", rule.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get rule by ID and version
     */
    @GetMapping("/{ruleId}/versions/{version}")
    public ResponseEntity<Map<String, Object>> getRuleByVersion(@PathVariable("ruleId") String ruleId, @PathVariable("version") String version) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentRuleDefinition rule = ruleManagementService.getRule(ruleId, version);
            
            response.put("status", "SUCCESS");
            response.put("rule", rule);
            response.put("isEconomic", rule.getIsEconomic());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get rule: " + e.getMessage());
            response.put("ruleId", ruleId);
            response.put("version", version);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all active rules
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActiveRules() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getActiveRules();
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("count", rules.size());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get active rules: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get active rules by category
     */
    @GetMapping("/active/category/{category}")
    public ResponseEntity<Map<String, Object>> getActiveRulesByCategory(@PathVariable("category") EnrichmentCategory category) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getActiveRulesByCategory(category);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("category", category);
            response.put("count", rules.size());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get active rules by category: " + e.getMessage());
            response.put("category", category);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get currently effective rules
     */
    @GetMapping("/effective")
    public ResponseEntity<Map<String, Object>> getCurrentlyEffectiveRules() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getCurrentlyEffectiveRules();
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("count", rules.size());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get currently effective rules: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get rules by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getRulesByStatus(@PathVariable("status") String status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getRulesByStatus(status);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("ruleStatus", status);
            response.put("count", rules.size());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get rules by status: " + e.getMessage());
            response.put("ruleStatus", status);
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get rules by criteria with pagination
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchRules(
            @RequestParam(value = "ruleId", required = false) String ruleId,
            @RequestParam(value = "category", required = false) EnrichmentCategory category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "enabled", required = false) Boolean enabled,
            @RequestParam(value = "ruleType", required = false) String ruleType,
            @RequestParam(value = "ruleEngine", required = false) String ruleEngine,
            @RequestParam(value = "createdBy", required = false) String createdBy,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<EnrichmentRuleDefinition> rules = ruleManagementService.getRulesByCriteria(
                ruleId, category, status, enabled, ruleType, ruleEngine, createdBy, pageable);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules.getContent());
            response.put("totalElements", rules.getTotalElements());
            response.put("totalPages", rules.getTotalPages());
            response.put("currentPage", page);
            response.put("pageSize", size);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to search rules: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get rules by economic type and criteria
     */
    @GetMapping("/search/economic-type")
    public ResponseEntity<Map<String, Object>> searchRulesByEconomicType(
            @RequestParam(value = "isEconomic") Boolean isEconomic,
            @RequestParam(value = "category", required = false) EnrichmentCategory category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "enabled", required = false) Boolean enabled,
            @RequestParam(value = "riskLevel", required = false) String riskLevel,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<EnrichmentRuleDefinition> rules = ruleManagementService.getRulesByEconomicTypeAndCriteria(
                isEconomic, category, status, enabled, riskLevel, pageable);
            
            response.put("status", "SUCCESS");
            response.put("rules", rules.getContent());
            response.put("totalElements", rules.getTotalElements());
            response.put("totalPages", rules.getTotalPages());
            response.put("currentPage", page);
            response.put("pageSize", size);
            response.put("isEconomic", isEconomic);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to search rules by economic type: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get rules pending approval
     */
    @GetMapping("/pending-approval")
    public ResponseEntity<Map<String, Object>> getRulesPendingApproval() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<EnrichmentRuleDefinition> rules = ruleManagementService.getRulesPendingApproval();
            
            response.put("status", "SUCCESS");
            response.put("rules", rules);
            response.put("count", rules.size());
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get rules pending approval: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get rule statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getRuleStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, Object> stats = ruleManagementService.getRuleStatistics();
            
            response.put("status", "SUCCESS");
            response.put("statistics", stats);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get rule statistics: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get available categories
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getCategories() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentCategory[] categories = EnrichmentCategory.values();
            
            response.put("status", "SUCCESS");
            response.put("categories", categories);
            response.put("count", categories.length);
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get categories: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get economic categories
     */
    @GetMapping("/categories/economic")
    public ResponseEntity<Map<String, Object>> getEconomicCategories() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentCategory[] categories = EnrichmentCategory.getEconomicCategories();
            
            response.put("status", "SUCCESS");
            response.put("categories", categories);
            response.put("count", categories.length);
            response.put("categoryType", "ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get economic categories: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get non-economic categories
     */
    @GetMapping("/categories/non-economic")
    public ResponseEntity<Map<String, Object>> getNonEconomicCategories() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            EnrichmentCategory[] categories = EnrichmentCategory.getNonEconomicCategories();
            
            response.put("status", "SUCCESS");
            response.put("categories", categories);
            response.put("count", categories.length);
            response.put("categoryType", "NON_ECONOMIC");
            response.put("service", "trade-capture-service");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Failed to get non-economic categories: " + e.getMessage());
            response.put("service", "trade-capture-service");
            return ResponseEntity.badRequest().body(response);
        }
    }
} 