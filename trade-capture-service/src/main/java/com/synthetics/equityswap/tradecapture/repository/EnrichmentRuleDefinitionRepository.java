package com.synthetics.equityswap.tradecapture.repository;

import com.synthetics.equityswap.tradecapture.enrichment.EnrichmentCategory;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for managing enrichment rule definitions
 * Supports separate queries for Economic and Non-Economic rules
 */
@Repository
public interface EnrichmentRuleDefinitionRepository extends JpaRepository<EnrichmentRuleDefinition, Long> {
    
    /**
     * Find by rule ID
     */
    Optional<EnrichmentRuleDefinition> findByRuleId(String ruleId);
    
    /**
     * Find by rule ID and version
     */
    Optional<EnrichmentRuleDefinition> findByRuleIdAndVersion(String ruleId, String version);
    
    /**
     * Find all active rules (enabled and status = ACTIVE)
     */
    List<EnrichmentRuleDefinition> findByEnabledTrueAndStatusOrderByPriorityAsc(String status);
    
    /**
     * Find all active rules by category
     */
    List<EnrichmentRuleDefinition> findByEnabledTrueAndStatusAndCategoryOrderByPriorityAsc(
        String status, EnrichmentCategory category);
    
    /**
     * Find rules by status
     */
    List<EnrichmentRuleDefinition> findByStatusOrderByCreatedAtDesc(String status);
    
    /**
     * Find rules by category
     */
    List<EnrichmentRuleDefinition> findByCategoryOrderByPriorityAsc(EnrichmentCategory category);
    
    /**
     * Find rules by rule type
     */
    List<EnrichmentRuleDefinition> findByRuleTypeOrderByPriorityAsc(String ruleType);
    
    /**
     * Find rules by rule engine
     */
    List<EnrichmentRuleDefinition> findByRuleEngineOrderByPriorityAsc(String ruleEngine);
    
    /**
     * Find rules by tags (contains)
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE r.tags LIKE %:tag%")
    List<EnrichmentRuleDefinition> findByTagsContaining(@Param("tag") String tag);
    
    /**
     * Find rules by created by
     */
    List<EnrichmentRuleDefinition> findByCreatedByOrderByCreatedAtDesc(String createdBy);
    
    /**
     * Find rules by approved by
     */
    List<EnrichmentRuleDefinition> findByApprovedByOrderByApprovedAtDesc(String approvedBy);
    
    /**
     * Find rules that are currently effective (within effective date range)
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE " +
           "r.enabled = true AND r.status = 'ACTIVE' AND " +
           "(r.effectiveFrom IS NULL OR r.effectiveFrom <= :currentTime) AND " +
           "(r.effectiveTo IS NULL OR r.effectiveTo >= :currentTime)")
    List<EnrichmentRuleDefinition> findCurrentlyEffectiveRules(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Find rules that are currently effective by category
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE " +
           "r.enabled = true AND r.status = 'ACTIVE' AND r.category = :category AND " +
           "(r.effectiveFrom IS NULL OR r.effectiveFrom <= :currentTime) AND " +
           "(r.effectiveTo IS NULL OR r.effectiveTo >= :currentTime) " +
           "ORDER BY r.priority ASC")
    List<EnrichmentRuleDefinition> findCurrentlyEffectiveRulesByCategory(
        @Param("category") EnrichmentCategory category, 
        @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Find rules pending approval
     */
    List<EnrichmentRuleDefinition> findByStatusOrderByCreatedAtAsc(String status);
    
    /**
     * Find rules by priority range
     */
    List<EnrichmentRuleDefinition> findByPriorityBetweenOrderByPriorityAsc(Integer minPriority, Integer maxPriority);
    
    /**
     * Find rules by version
     */
    List<EnrichmentRuleDefinition> findByVersionOrderByRuleIdAsc(String version);
    
    /**
     * Find latest version of each rule
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE r.ruleId IN " +
           "(SELECT r2.ruleId FROM EnrichmentRuleDefinition r2 GROUP BY r2.ruleId " +
           "HAVING MAX(r2.version) = r.version)")
    List<EnrichmentRuleDefinition> findLatestVersions();
    
    /**
     * Find rules by multiple criteria with pagination
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE " +
           "(:ruleId IS NULL OR r.ruleId = :ruleId) AND " +
           "(:category IS NULL OR r.category = :category) AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:enabled IS NULL OR r.enabled = :enabled) AND " +
           "(:ruleType IS NULL OR r.ruleType = :ruleType) AND " +
           "(:ruleEngine IS NULL OR r.ruleEngine = :ruleEngine) AND " +
           "(:createdBy IS NULL OR r.createdBy = :createdBy)")
    Page<EnrichmentRuleDefinition> findByCriteria(
        @Param("ruleId") String ruleId,
        @Param("category") EnrichmentCategory category,
        @Param("status") String status,
        @Param("enabled") Boolean enabled,
        @Param("ruleType") String ruleType,
        @Param("ruleEngine") String ruleEngine,
        @Param("createdBy") String createdBy,
        Pageable pageable);
    
    // ECONOMIC RULES QUERIES
    
    /**
     * Find all economic rules
     */
    List<EnrichmentRuleDefinition> findByIsEconomicTrueOrderByPriorityAsc();
    
    /**
     * Find active economic rules
     */
    List<EnrichmentRuleDefinition> findByIsEconomicTrueAndEnabledTrueAndStatusOrderByPriorityAsc(String status);
    
    /**
     * Find economic rules by category
     */
    List<EnrichmentRuleDefinition> findByIsEconomicTrueAndCategoryOrderByPriorityAsc(EnrichmentCategory category);
    
    /**
     * Find economic rules by risk level
     */
    List<EnrichmentRuleDefinition> findByIsEconomicTrueAndRiskLevelOrderByPriorityAsc(String riskLevel);
    
    /**
     * Find economic rules by approval level
     */
    List<EnrichmentRuleDefinition> findByIsEconomicTrueAndApprovalLevelOrderByPriorityAsc(String approvalLevel);
    
    /**
     * Find currently effective economic rules
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE " +
           "r.isEconomic = true AND r.enabled = true AND r.status = 'ACTIVE' AND " +
           "(r.effectiveFrom IS NULL OR r.effectiveFrom <= :currentTime) AND " +
           "(r.effectiveTo IS NULL OR r.effectiveTo >= :currentTime) " +
           "ORDER BY r.priority ASC")
    List<EnrichmentRuleDefinition> findCurrentlyEffectiveEconomicRules(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Find economic rules by user group access
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE " +
           "r.isEconomic = true AND " +
           "(r.allowedUserGroups LIKE %:userGroup% OR r.allowedUserGroups IS NULL) AND " +
           "(r.restrictedUserGroups NOT LIKE %:userGroup% OR r.restrictedUserGroups IS NULL)")
    List<EnrichmentRuleDefinition> findEconomicRulesByUserGroup(@Param("userGroup") String userGroup);
    
    // NON-ECONOMIC RULES QUERIES
    
    /**
     * Find all non-economic rules
     */
    List<EnrichmentRuleDefinition> findByIsEconomicFalseOrderByPriorityAsc();
    
    /**
     * Find active non-economic rules
     */
    List<EnrichmentRuleDefinition> findByIsEconomicFalseAndEnabledTrueAndStatusOrderByPriorityAsc(String status);
    
    /**
     * Find non-economic rules by category
     */
    List<EnrichmentRuleDefinition> findByIsEconomicFalseAndCategoryOrderByPriorityAsc(EnrichmentCategory category);
    
    /**
     * Find currently effective non-economic rules
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE " +
           "r.isEconomic = false AND r.enabled = true AND r.status = 'ACTIVE' AND " +
           "(r.effectiveFrom IS NULL OR r.effectiveFrom <= :currentTime) AND " +
           "(r.effectiveTo IS NULL OR r.effectiveTo >= :currentTime) " +
           "ORDER BY r.priority ASC")
    List<EnrichmentRuleDefinition> findCurrentlyEffectiveNonEconomicRules(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Find non-economic rules by user group access
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE " +
           "r.isEconomic = false AND " +
           "(r.allowedUserGroups LIKE %:userGroup% OR r.allowedUserGroups IS NULL) AND " +
           "(r.restrictedUserGroups NOT LIKE %:userGroup% OR r.restrictedUserGroups IS NULL)")
    List<EnrichmentRuleDefinition> findNonEconomicRulesByUserGroup(@Param("userGroup") String userGroup);
    
    // COMBINED QUERIES WITH ECONOMIC FILTER
    
    /**
     * Find rules by economic type and criteria
     */
    @Query("SELECT r FROM EnrichmentRuleDefinition r WHERE " +
           "r.isEconomic = :isEconomic AND " +
           "(:category IS NULL OR r.category = :category) AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:enabled IS NULL OR r.enabled = :enabled) AND " +
           "(:riskLevel IS NULL OR r.riskLevel = :riskLevel)")
    Page<EnrichmentRuleDefinition> findByEconomicTypeAndCriteria(
        @Param("isEconomic") Boolean isEconomic,
        @Param("category") EnrichmentCategory category,
        @Param("status") String status,
        @Param("enabled") Boolean enabled,
        @Param("riskLevel") String riskLevel,
        Pageable pageable);
    
    // STATISTICS QUERIES
    
    /**
     * Count rules by economic type
     */
    long countByIsEconomic(Boolean isEconomic);
    
    /**
     * Count economic rules by status
     */
    long countByIsEconomicTrueAndStatus(String status);
    
    /**
     * Count non-economic rules by status
     */
    long countByIsEconomicFalseAndStatus(String status);
    
    /**
     * Count economic rules by risk level
     */
    long countByIsEconomicTrueAndRiskLevel(String riskLevel);
    
    /**
     * Count rules by status
     */
    long countByStatus(String status);
    
    /**
     * Count rules by category
     */
    long countByCategory(EnrichmentCategory category);
    
    /**
     * Count active rules
     */
    long countByEnabledTrueAndStatus(String status);
    
    /**
     * Find active rules by status and enabled
     */
    List<EnrichmentRuleDefinition> findByStatusAndEnabledTrueOrderByPriorityAsc(String status);
    
    /**
     * Count rules by status and enabled
     */
    long countByStatusAndEnabledTrue(String status);
    
    /**
     * Count economic rules
     */
    long countByIsEconomicTrue();
    
    /**
     * Count non-economic rules
     */
    long countByIsEconomicFalse();
    
    /**
     * Check if rule ID exists
     */
    boolean existsByRuleId(String ruleId);
    
    /**
     * Check if rule ID and version exists
     */
    boolean existsByRuleIdAndVersion(String ruleId, String version);
    
    /**
     * Delete by rule ID (all versions)
     */
    void deleteByRuleId(String ruleId);
    
    /**
     * Delete by rule ID and version
     */
    void deleteByRuleIdAndVersion(String ruleId, String version);
} 