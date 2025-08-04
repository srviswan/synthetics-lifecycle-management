package com.synthetics.equityswap.shared.cdm;

import java.util.List;
import java.util.Map;

/**
 * CDM ResetEvent - Critical for system recovery and end-of-day processing
 * Based on FINOS CDM standard: https://github.com/finos/common-domain-model
 */
public class ResetEvent extends CDMEvent {
    
    private ResetType resetType;
    private ResetReason resetReason;
    private ResetScope resetScope;
    private ResetData resetData;
    
    public ResetEvent() {
        super(CDMEventType.RESET_EVENT.getEventTypeName(), "SYSTEM");
    }
    
    public ResetEvent(ResetType resetType, ResetReason resetReason) {
        this();
        this.resetType = resetType;
        this.resetReason = resetReason;
    }
    
    // Enums for ResetEvent
    public enum ResetType {
        POSITION_RESET("PositionReset"),
        CALCULATION_RESET("CalculationReset"),
        SYSTEM_RESET("SystemReset"),
        END_OF_DAY_RESET("EndOfDayReset"),
        ERROR_RECOVERY_RESET("ErrorRecoveryReset");
        
        private final String typeName;
        
        ResetType(String typeName) {
            this.typeName = typeName;
        }
        
        public String getTypeName() {
            return typeName;
        }
    }
    
    public enum ResetReason {
        END_OF_DAY("EndOfDay"),
        SYSTEM_MAINTENANCE("SystemMaintenance"),
        ERROR_RECOVERY("ErrorRecovery"),
        MANUAL_INTERVENTION("ManualIntervention"),
        SCHEDULED_RESET("ScheduledReset");
        
        private final String reasonName;
        
        ResetReason(String reasonName) {
            this.reasonName = reasonName;
        }
        
        public String getReasonName() {
            return reasonName;
        }
    }
    
    public static class ResetScope {
        private List<String> affectedServices;
        private List<String> affectedEntities;
        private String resetLevel; // SYSTEM, SERVICE, ENTITY
        
        public ResetScope() {}
        
        public List<String> getAffectedServices() { return affectedServices; }
        public void setAffectedServices(List<String> affectedServices) { this.affectedServices = affectedServices; }
        
        public List<String> getAffectedEntities() { return affectedEntities; }
        public void setAffectedEntities(List<String> affectedEntities) { this.affectedEntities = affectedEntities; }
        
        public String getResetLevel() { return resetLevel; }
        public void setResetLevel(String resetLevel) { this.resetLevel = resetLevel; }
    }
    
    public static class ResetData {
        private Map<String, Object> beforeReset;
        private Map<String, Object> afterReset;
        private String resetTimestamp;
        
        public ResetData() {}
        
        public Map<String, Object> getBeforeReset() { return beforeReset; }
        public void setBeforeReset(Map<String, Object> beforeReset) { this.beforeReset = beforeReset; }
        
        public Map<String, Object> getAfterReset() { return afterReset; }
        public void setAfterReset(Map<String, Object> afterReset) { this.afterReset = afterReset; }
        
        public String getResetTimestamp() { return resetTimestamp; }
        public void setResetTimestamp(String resetTimestamp) { this.resetTimestamp = resetTimestamp; }
    }
    
    // Getters and Setters
    public ResetType getResetType() { return resetType; }
    public void setResetType(ResetType resetType) { this.resetType = resetType; }
    
    public ResetReason getResetReason() { return resetReason; }
    public void setResetReason(ResetReason resetReason) { this.resetReason = resetReason; }
    
    public ResetScope getResetScope() { return resetScope; }
    public void setResetScope(ResetScope resetScope) { this.resetScope = resetScope; }
    
    public ResetData getResetData() { return resetData; }
    public void setResetData(ResetData resetData) { this.resetData = resetData; }
} 