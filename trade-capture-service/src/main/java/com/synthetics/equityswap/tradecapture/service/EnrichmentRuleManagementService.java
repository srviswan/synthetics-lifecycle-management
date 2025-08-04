package com.synthetics.equityswap.tradecapture.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.synthetics.equityswap.tradecapture.enrichment.EnrichmentCategory;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import com.synthetics.equityswap.tradecapture.repository.EnrichmentRuleDefinitionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing enrichment rule definitions with CRUD operations, versioning, and approval workflow
 * Supports separate management of Economic and Non-Economic rules for different user access
 */
@Service
@Transactional
public class EnrichmentRuleManagementService {
    
    private static final Logger logger = LoggerFactory.getLogger(EnrichmentRuleManagementService.class);
    
    @Autowired
    private EnrichmentRuleDefinitionRepository ruleRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Get all rules
     */
    public List<EnrichmentRuleDefinition> getAllRules() {
        return ruleRepository.findAll();
    }

    /**
     * Create a new enrichment rule
     */
    public EnrichmentRuleDefinition createRule(EnrichmentRuleDefinition ruleDefinition, String createdBy) {
        logger.info("Creating new enrichment rule: {} by user: {}", ruleDefinition.getRuleId(), createdBy);
        
        // Validate rule ID uniqueness
        if (ruleRepository.existsByRuleId(ruleDefinition.getRuleId())) {
            throw new IllegalArgumentException("Rule ID already exists: " + ruleDefinition.getRuleId());
        }
        
        // Set metadata
        ruleDefinition.setCreatedBy(createdBy != null ? createdBy : "system");
        ruleDefinition.setStatus("DRAFT");
        ruleDefinition.setEnabled(true);
        ruleDefinition.setVersion("1.0");
        
        // Set default category if not provided
        if (ruleDefinition.getCategory() == null) {
            ruleDefinition.setCategory(EnrichmentCategory.SPREAD);
        }
        
        // Set economic classification based on category
        if (ruleDefinition.getCategory() != null) {
            ruleDefinition.setIsEconomic(ruleDefinition.getCategory().isEconomic());
        }
        
        // Validate rule script
        validateRuleScript(ruleDefinition);
        
        EnrichmentRuleDefinition savedRule = ruleRepository.save(ruleDefinition);
        logger.info("Created enrichment rule: {} with ID: {}", savedRule.getRuleId(), savedRule.getId());
        
        return savedRule;
    }
    
    /**
     * Update an existing rule
     */
    public EnrichmentRuleDefinition updateRule(String ruleId, EnrichmentRuleDefinition updatedRule, String updatedBy) {
        logger.info("Updating enrichment rule: {} by user: {}", ruleId, updatedBy);
        
        EnrichmentRuleDefinition existingRule = ruleRepository.findByRuleId(ruleId)
            .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + ruleId));
        
        // Create new version if status is ACTIVE
        if ("ACTIVE".equals(existingRule.getStatus())) {
            return createNewVersion(existingRule, updatedRule, updatedBy);
        }
        
        // Update existing rule
        updateRuleFields(existingRule, updatedRule);
        existingRule.setUpdatedBy(updatedBy != null ? updatedBy : "system");
        existingRule.setStatus("DRAFT");
        
        // Validate rule script
        validateRuleScript(existingRule);
        
        EnrichmentRuleDefinition savedRule = ruleRepository.save(existingRule);
        logger.info("Updated enrichment rule: {} with ID: {}", savedRule.getRuleId(), savedRule.getId());
        
        return savedRule;
    }
    
    /**
     * Create new version of a rule
     */
    public EnrichmentRuleDefinition createNewVersion(EnrichmentRuleDefinition existingRule, 
                                                   EnrichmentRuleDefinition updatedRule, String createdBy) {
        logger.info("Creating new version of rule: {} by user: {}", existingRule.getRuleId(), createdBy);
        
        // Increment version
        String newVersion = incrementVersion(existingRule.getVersion());
        
        // Create new rule definition
        EnrichmentRuleDefinition newVersionRule = new EnrichmentRuleDefinition();
        updateRuleFields(newVersionRule, updatedRule);
        newVersionRule.setRuleId(existingRule.getRuleId());
        newVersionRule.setVersion(newVersion);
        newVersionRule.setCreatedBy(createdBy);
        newVersionRule.setStatus("DRAFT");
        newVersionRule.setEnabled(true);
        
        // Validate rule script
        validateRuleScript(newVersionRule);
        
        EnrichmentRuleDefinition savedRule = ruleRepository.save(newVersionRule);
        logger.info("Created new version: {} of rule: {}", newVersion, existingRule.getRuleId());
        
        return savedRule;
    }
    
    /**
     * Submit rule for approval
     */
    public EnrichmentRuleDefinition submitForApproval(String ruleId, String submittedBy) {
        logger.info("Submitting rule for approval: {} by user: {}", ruleId, submittedBy);
        
        EnrichmentRuleDefinition rule = ruleRepository.findByRuleId(ruleId)
            .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + ruleId));
        
        if (!"DRAFT".equals(rule.getStatus())) {
            throw new IllegalStateException("Rule must be in DRAFT status to submit for approval");
        }
        
        rule.setStatus("PENDING_APPROVAL");
        rule.setUpdatedBy(submittedBy != null ? submittedBy : "system");
        
        EnrichmentRuleDefinition savedRule = ruleRepository.save(rule);
        logger.info("Rule submitted for approval: {}", ruleId);
        
        return savedRule;
    }
    
    /**
     * Approve a rule
     */
    public EnrichmentRuleDefinition approveRule(String ruleId, String approvedBy) {
        logger.info("Approving rule: {} by user: {}", ruleId, approvedBy);
        
        EnrichmentRuleDefinition rule = ruleRepository.findByRuleId(ruleId)
            .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + ruleId));
        
        if (!"PENDING_APPROVAL".equals(rule.getStatus())) {
            throw new IllegalStateException("Rule must be in PENDING_APPROVAL status to approve");
        }
        
        rule.setStatus("APPROVED");
        rule.setApprovedBy(approvedBy != null ? approvedBy : "system");
        rule.setApprovedAt(LocalDateTime.now());
        rule.setEffectiveFrom(LocalDateTime.now());
        
        EnrichmentRuleDefinition savedRule = ruleRepository.save(rule);
        logger.info("Rule approved: {}", ruleId);
        
        return savedRule;
    }
    
    /**
     * Activate a rule
     */
    public EnrichmentRuleDefinition activateRule(String ruleId, String activatedBy) {
        logger.info("Activating rule: {} by user: {}", ruleId, activatedBy);
        
        EnrichmentRuleDefinition rule = ruleRepository.findByRuleId(ruleId)
            .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + ruleId));
        
        if (!"APPROVED".equals(rule.getStatus())) {
            throw new IllegalStateException("Rule must be in APPROVED status to activate");
        }
        
        rule.setStatus("ACTIVE");
        rule.setUpdatedBy(activatedBy != null ? activatedBy : "system");
        
        EnrichmentRuleDefinition savedRule = ruleRepository.save(rule);
        logger.info("Rule activated: {}", ruleId);
        
        return savedRule;
    }
    
    /**
     * Deactivate a rule
     */
    public EnrichmentRuleDefinition deactivateRule(String ruleId, String deactivatedBy) {
        logger.info("Deactivating rule: {} by user: {}", ruleId, deactivatedBy);
        
        EnrichmentRuleDefinition rule = ruleRepository.findByRuleId(ruleId)
            .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + ruleId));
        
        rule.setStatus("INACTIVE");
        rule.setUpdatedBy(deactivatedBy != null ? deactivatedBy : "system");
        rule.setEffectiveTo(LocalDateTime.now());
        
        EnrichmentRuleDefinition savedRule = ruleRepository.save(rule);
        logger.info("Rule deactivated: {}", ruleId);
        
        return savedRule;
    }
    
    /**
     * Enable/disable a rule
     */
    public EnrichmentRuleDefinition setRuleEnabled(String ruleId, boolean enabled, String updatedBy) {
        logger.info("Setting rule enabled: {} = {} by user: {}", ruleId, enabled, updatedBy);
        
        EnrichmentRuleDefinition rule = ruleRepository.findByRuleId(ruleId)
            .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + ruleId));
        
        rule.setEnabled(enabled);
        rule.setUpdatedBy(updatedBy != null ? updatedBy : "system");
        
        EnrichmentRuleDefinition savedRule = ruleRepository.save(rule);
        logger.info("Rule enabled status updated: {} = {}", ruleId, enabled);
        
        return savedRule;
    }
    
    /**
     * Delete a rule
     */
    public void deleteRule(String ruleId, String deletedBy) {
        logger.info("Deleting rule: {} by user: {}", ruleId, deletedBy);
        
        if (!ruleRepository.existsByRuleId(ruleId)) {
            throw new IllegalArgumentException("Rule not found: " + ruleId);
        }
        
        ruleRepository.deleteByRuleId(ruleId);
        logger.info("Rule deleted: {}", ruleId);
    }
    
    // ECONOMIC RULES MANAGEMENT
    
    /**
     * Get all economic rules
     */
    public List<EnrichmentRuleDefinition> getEconomicRules() {
        return ruleRepository.findByIsEconomicTrueOrderByPriorityAsc();
    }
    
    /**
     * Get active economic rules
     */
    public List<EnrichmentRuleDefinition> getActiveEconomicRules() {
        return ruleRepository.findByIsEconomicTrueAndEnabledTrueAndStatusOrderByPriorityAsc("ACTIVE");
    }
    
    /**
     * Get economic rules by category
     */
    public List<EnrichmentRuleDefinition> getEconomicRulesByCategory(EnrichmentCategory category) {
        return ruleRepository.findByIsEconomicTrueAndCategoryOrderByPriorityAsc(category);
    }
    
    /**
     * Get economic rules by risk level
     */
    public List<EnrichmentRuleDefinition> getEconomicRulesByRiskLevel(String riskLevel) {
        return ruleRepository.findByIsEconomicTrueAndRiskLevelOrderByPriorityAsc(riskLevel);
    }
    
    /**
     * Get economic rules by approval level
     */
    public List<EnrichmentRuleDefinition> getEconomicRulesByApprovalLevel(String approvalLevel) {
        return ruleRepository.findByIsEconomicTrueAndApprovalLevelOrderByPriorityAsc(approvalLevel);
    }
    
    /**
     * Get currently effective economic rules
     */
    public List<EnrichmentRuleDefinition> getCurrentlyEffectiveEconomicRules() {
        return ruleRepository.findCurrentlyEffectiveEconomicRules(LocalDateTime.now());
    }
    
    /**
     * Get economic rules by user group access
     */
    public List<EnrichmentRuleDefinition> getEconomicRulesByUserGroup(String userGroup) {
        return ruleRepository.findEconomicRulesByUserGroup(userGroup);
    }
    
    // NON-ECONOMIC RULES MANAGEMENT
    
    /**
     * Get all non-economic rules
     */
    public List<EnrichmentRuleDefinition> getNonEconomicRules() {
        return ruleRepository.findByIsEconomicFalseOrderByPriorityAsc();
    }
    
    /**
     * Get active non-economic rules
     */
    public List<EnrichmentRuleDefinition> getActiveNonEconomicRules() {
        return ruleRepository.findByIsEconomicFalseAndEnabledTrueAndStatusOrderByPriorityAsc("ACTIVE");
    }
    
    /**
     * Get non-economic rules by category
     */
    public List<EnrichmentRuleDefinition> getNonEconomicRulesByCategory(EnrichmentCategory category) {
        return ruleRepository.findByIsEconomicFalseAndCategoryOrderByPriorityAsc(category);
    }
    
    /**
     * Get currently effective non-economic rules
     */
    public List<EnrichmentRuleDefinition> getCurrentlyEffectiveNonEconomicRules() {
        return ruleRepository.findCurrentlyEffectiveNonEconomicRules(LocalDateTime.now());
    }
    
    /**
     * Get non-economic rules by user group access
     */
    public List<EnrichmentRuleDefinition> getNonEconomicRulesByUserGroup(String userGroup) {
        return ruleRepository.findNonEconomicRulesByUserGroup(userGroup);
    }
    
    // GENERAL RULE MANAGEMENT
    
    /**
     * Get rule by ID
     */
    public EnrichmentRuleDefinition getRule(String ruleId) {
        return ruleRepository.findByRuleId(ruleId)
            .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + ruleId));
    }
    
    /**
     * Get rule by ID and version
     */
    public EnrichmentRuleDefinition getRule(String ruleId, String version) {
        return ruleRepository.findByRuleIdAndVersion(ruleId, version)
            .orElseThrow(() -> new IllegalArgumentException("Rule not found: " + ruleId + " version: " + version));
    }
    
    /**
     * Get all active rules
     */
    public List<EnrichmentRuleDefinition> getActiveRules() {
        return ruleRepository.findByEnabledTrueAndStatusOrderByPriorityAsc("ACTIVE");
    }
    
    /**
     * Get active rules by category
     */
    public List<EnrichmentRuleDefinition> getActiveRulesByCategory(EnrichmentCategory category) {
        return ruleRepository.findByEnabledTrueAndStatusAndCategoryOrderByPriorityAsc("ACTIVE", category);
    }
    
    /**
     * Get currently effective rules
     */
    public List<EnrichmentRuleDefinition> getCurrentlyEffectiveRules() {
        return ruleRepository.findCurrentlyEffectiveRules(LocalDateTime.now());
    }
    
    /**
     * Get currently effective rules by category
     */
    public List<EnrichmentRuleDefinition> getCurrentlyEffectiveRulesByCategory(EnrichmentCategory category) {
        return ruleRepository.findCurrentlyEffectiveRulesByCategory(category, LocalDateTime.now());
    }
    
    /**
     * Get rules by status
     */
    public List<EnrichmentRuleDefinition> getRulesByStatus(String status) {
        return ruleRepository.findByStatusOrderByCreatedAtDesc(status);
    }
    
    /**
     * Get rules by category
     */
    public List<EnrichmentRuleDefinition> getRulesByCategory(EnrichmentCategory category) {
        return ruleRepository.findByCategoryOrderByPriorityAsc(category);
    }
    
    /**
     * Get rules by criteria with pagination
     */
    public Page<EnrichmentRuleDefinition> getRulesByCriteria(String ruleId, EnrichmentCategory category, 
                                                            String status, Boolean enabled, String ruleType, 
                                                            String ruleEngine, String createdBy, Pageable pageable) {
        return ruleRepository.findByCriteria(ruleId, category, status, enabled, ruleType, ruleEngine, createdBy, pageable);
    }
    
    /**
     * Get rules by economic type and criteria
     */
    public Page<EnrichmentRuleDefinition> getRulesByEconomicTypeAndCriteria(Boolean isEconomic, 
                                                                           EnrichmentCategory category, 
                                                                           String status, Boolean enabled, 
                                                                           String riskLevel, Pageable pageable) {
        return ruleRepository.findByEconomicTypeAndCriteria(isEconomic, category, status, enabled, riskLevel, pageable);
    }
    
    /**
     * Get latest versions of all rules
     */
    public List<EnrichmentRuleDefinition> getLatestVersions() {
        return ruleRepository.findLatestVersions();
    }
    
    /**
     * Get rules pending approval
     */
    public List<EnrichmentRuleDefinition> getRulesPendingApproval() {
        return ruleRepository.findByStatusOrderByCreatedAtAsc("PENDING_APPROVAL");
    }
    
    /**
     * Get rule statistics
     */
    public Map<String, Object> getRuleStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalRules", ruleRepository.count());
        stats.put("activeRules", ruleRepository.countByEnabledTrueAndStatus("ACTIVE"));
        stats.put("draftRules", ruleRepository.countByStatus("DRAFT"));
        stats.put("pendingApprovalRules", ruleRepository.countByStatus("PENDING_APPROVAL"));
        stats.put("approvedRules", ruleRepository.countByStatus("APPROVED"));
        stats.put("inactiveRules", ruleRepository.countByStatus("INACTIVE"));
        
        // Economic vs Non-Economic statistics
        stats.put("totalEconomicRules", ruleRepository.countByIsEconomic(true));
        stats.put("totalNonEconomicRules", ruleRepository.countByIsEconomic(false));
        stats.put("activeEconomicRules", ruleRepository.countByIsEconomicTrueAndStatus("ACTIVE"));
        stats.put("activeNonEconomicRules", ruleRepository.countByIsEconomicFalseAndStatus("ACTIVE"));
        
        // Count by category
        Map<String, Long> categoryStats = new HashMap<>();
        for (EnrichmentCategory category : EnrichmentCategory.values()) {
            categoryStats.put(category.name(), ruleRepository.countByCategory(category));
        }
        stats.put("rulesByCategory", categoryStats);
        
        // Risk level statistics for economic rules
        Map<String, Long> riskLevelStats = new HashMap<>();
        riskLevelStats.put("LOW", ruleRepository.countByIsEconomicTrueAndRiskLevel("LOW"));
        riskLevelStats.put("MEDIUM", ruleRepository.countByIsEconomicTrueAndRiskLevel("MEDIUM"));
        riskLevelStats.put("HIGH", ruleRepository.countByIsEconomicTrueAndRiskLevel("HIGH"));
        riskLevelStats.put("CRITICAL", ruleRepository.countByIsEconomicTrueAndRiskLevel("CRITICAL"));
        stats.put("economicRulesByRiskLevel", riskLevelStats);
        
        return stats;
    }
    
    /**
     * Validate rule script
     */
    private void validateRuleScript(EnrichmentRuleDefinition rule) {
        // Basic validation - in production, this would include syntax checking
        if (rule.getRuleScript() == null || rule.getRuleScript().trim().isEmpty()) {
            throw new IllegalArgumentException("Rule script cannot be empty");
        }
        
        // Validate JSON fields
        validateJsonField(rule.getRuleConfig(), "ruleConfig");
        validateJsonField(rule.getConditions(), "conditions");
        validateJsonField(rule.getParameters(), "parameters");
        validateJsonField(rule.getMetadata(), "metadata");
    }
    
    /**
     * Validate JSON field
     */
    private void validateJsonField(String jsonString, String fieldName) {
        if (jsonString != null && !jsonString.trim().isEmpty()) {
            try {
                objectMapper.readTree(jsonString);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Invalid JSON in " + fieldName + ": " + e.getMessage());
            }
        }
    }
    
    /**
     * Update rule fields
     */
    private void updateRuleFields(EnrichmentRuleDefinition target, EnrichmentRuleDefinition source) {
        target.setRuleName(source.getRuleName());
        target.setCategory(source.getCategory());
        target.setPriority(source.getPriority());
        target.setDescription(source.getDescription());
        target.setRuleType(source.getRuleType());
        target.setRuleEngine(source.getRuleEngine());
        target.setRuleScript(source.getRuleScript());
        target.setRuleConfig(source.getRuleConfig());
        target.setConditions(source.getConditions());
        target.setParameters(source.getParameters());
        target.setTags(source.getTags());
        target.setMetadata(source.getMetadata());
        target.setIsEconomic(source.getIsEconomic());
        target.setEconomicImpact(source.getEconomicImpact());
        target.setRiskLevel(source.getRiskLevel());
        target.setApprovalRequired(source.getApprovalRequired());
        target.setApprovalLevel(source.getApprovalLevel());
        target.setAllowedUserGroups(source.getAllowedUserGroups());
        target.setRestrictedUserGroups(source.getRestrictedUserGroups());
    }
    
    /**
     * Increment version string
     */
    private String incrementVersion(String currentVersion) {
        try {
            String[] parts = currentVersion.split("\\.");
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
            
            patch++;
            if (patch > 99) {
                patch = 0;
                minor++;
                if (minor > 99) {
                    minor = 0;
                    major++;
                }
            }
            
            return String.format("%d.%d.%d", major, minor, patch);
        } catch (Exception e) {
            // If version parsing fails, append timestamp
            return currentVersion + "." + System.currentTimeMillis();
        }
    }
} 