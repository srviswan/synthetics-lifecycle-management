package com.synthetics.equityswap.tradecapture.model;

import com.synthetics.equityswap.tradecapture.enrichment.EnrichmentCategory;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * JPA Entity for storing user-manageable enrichment rule definitions
 * Supports separation of Economic and Non-Economic rules for different user access
 */
@Entity
@Table(name = "enrichment_rule_definitions")
public class EnrichmentRuleDefinition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "rule_id", unique = true, nullable = false)
    private String ruleId;
    
    @Column(name = "rule_name", nullable = false)
    private String ruleName;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private EnrichmentCategory category;
    
    @Column(name = "priority", nullable = false)
    private Integer priority;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "version", nullable = false)
    private String version;
    
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;
    
    @Column(name = "rule_type", nullable = false)
    private String ruleType; // SPREAD, SCHEDULE, LEG_STRUCTURE, etc.
    
    @Column(name = "rule_engine", nullable = false)
    private String ruleEngine; // GROOVY, JAVASCRIPT, EXPRESSION, etc.
    
    @Column(name = "rule_script", columnDefinition = "TEXT")
    private String ruleScript; // The actual rule logic
    
    @Column(name = "rule_config", columnDefinition = "TEXT")
    private String ruleConfig; // JSON configuration for the rule
    
    @Column(name = "conditions", columnDefinition = "TEXT")
    private String conditions; // JSON conditions for when to apply the rule
    
    @Column(name = "parameters", columnDefinition = "TEXT")
    private String parameters; // JSON parameters for the rule
    
    // Economic vs Non-Economic Classification
    @Column(name = "is_economic", nullable = false)
    private Boolean isEconomic = false;
    
    @Column(name = "economic_impact", length = 500)
    private String economicImpact; // Description of economic impact
    
    @Column(name = "risk_level", length = 50)
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL
    
    @Column(name = "approval_required", nullable = false)
    private Boolean approvalRequired = true;
    
    @Column(name = "approval_level", length = 50)
    private String approvalLevel; // TRADER, SENIOR_TRADER, RISK_MANAGER, CHIEF_RISK_OFFICER
    
    // User Access Control
    @Column(name = "allowed_user_groups", length = 1000)
    private String allowedUserGroups; // Comma-separated list of user groups
    
    @Column(name = "restricted_user_groups", length = 1000)
    private String restrictedUserGroups; // Comma-separated list of restricted groups
    
    @Column(name = "created_by", nullable = false)
    private String createdBy;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_by")
    private String updatedBy;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "approved_by")
    private String approvedBy;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(name = "status", nullable = false)
    private String status = "DRAFT"; // DRAFT, PENDING_APPROVAL, APPROVED, ACTIVE, INACTIVE
    
    @Column(name = "effective_from")
    private LocalDateTime effectiveFrom;
    
    @Column(name = "effective_to")
    private LocalDateTime effectiveTo;
    
    @Column(name = "tags")
    private String tags; // Comma-separated tags for categorization
    
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // Additional JSON metadata
    
    // Constructors
    public EnrichmentRuleDefinition() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public EnrichmentRuleDefinition(String ruleId, String ruleName, EnrichmentCategory category, 
                                   Integer priority, String description, String version) {
        this();
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.category = category;
        this.priority = priority;
        this.description = description;
        this.version = version;
        this.isEconomic = category.isEconomic();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public EnrichmentCategory getCategory() {
        return category;
    }
    
    public void setCategory(EnrichmentCategory category) {
        this.category = category;
        this.isEconomic = category.isEconomic();
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getRuleType() {
        return ruleType;
    }
    
    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }
    
    public String getRuleEngine() {
        return ruleEngine;
    }
    
    public void setRuleEngine(String ruleEngine) {
        this.ruleEngine = ruleEngine;
    }
    
    public String getRuleScript() {
        return ruleScript;
    }
    
    public void setRuleScript(String ruleScript) {
        this.ruleScript = ruleScript;
    }
    
    public String getRuleConfig() {
        return ruleConfig;
    }
    
    public void setRuleConfig(String ruleConfig) {
        this.ruleConfig = ruleConfig;
    }
    
    public String getConditions() {
        return conditions;
    }
    
    public void setConditions(String conditions) {
        this.conditions = conditions;
    }
    
    public String getParameters() {
        return parameters;
    }
    
    public void setParameters(String parameters) {
        this.parameters = parameters;
    }
    
    public Boolean getIsEconomic() {
        return isEconomic;
    }
    
    public void setIsEconomic(Boolean isEconomic) {
        this.isEconomic = isEconomic;
    }
    
    public String getEconomicImpact() {
        return economicImpact;
    }
    
    public void setEconomicImpact(String economicImpact) {
        this.economicImpact = economicImpact;
    }
    
    public String getRiskLevel() {
        return riskLevel;
    }
    
    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
    
    public Boolean getApprovalRequired() {
        return approvalRequired;
    }
    
    public void setApprovalRequired(Boolean approvalRequired) {
        this.approvalRequired = approvalRequired;
    }
    
    public String getApprovalLevel() {
        return approvalLevel;
    }
    
    public void setApprovalLevel(String approvalLevel) {
        this.approvalLevel = approvalLevel;
    }
    
    public String getAllowedUserGroups() {
        return allowedUserGroups;
    }
    
    public void setAllowedUserGroups(String allowedUserGroups) {
        this.allowedUserGroups = allowedUserGroups;
    }
    
    public String getRestrictedUserGroups() {
        return restrictedUserGroups;
    }
    
    public void setRestrictedUserGroups(String restrictedUserGroups) {
        this.restrictedUserGroups = restrictedUserGroups;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getApprovedBy() {
        return approvedBy;
    }
    
    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
    
    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }
    
    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getEffectiveFrom() {
        return effectiveFrom;
    }
    
    public void setEffectiveFrom(LocalDateTime effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }
    
    public LocalDateTime getEffectiveTo() {
        return effectiveTo;
    }
    
    public void setEffectiveTo(LocalDateTime effectiveTo) {
        this.effectiveTo = effectiveTo;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (category != null) {
            isEconomic = category.isEconomic();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (category != null) {
            isEconomic = category.isEconomic();
        }
    }
    
    @Override
    public String toString() {
        return "EnrichmentRuleDefinition{" +
                "id=" + id +
                ", ruleId='" + ruleId + '\'' +
                ", ruleName='" + ruleName + '\'' +
                ", category=" + category +
                ", priority=" + priority +
                ", enabled=" + enabled +
                ", isEconomic=" + isEconomic +
                ", status='" + status + '\'' +
                ", version='" + version + '\'' +
                '}';
    }
} 