package com.synthetics.equityswap.shared.cdm;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * CDM-aligned event base class following FINOS CDM standard
 * Based on https://github.com/finos/common-domain-model
 */
public abstract class CDMEvent {
    
    private String eventId;
    private String eventType;
    private LocalDateTime eventTimestamp;
    private String eventVersion;
    private String sourceService;
    private String correlationId;
    private Map<String, Object> eventData;
    
    public CDMEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.eventTimestamp = LocalDateTime.now();
        this.eventVersion = "1.0.0";
    }
    
    public CDMEvent(String eventType, String sourceService) {
        this();
        this.eventType = eventType;
        this.sourceService = sourceService;
    }
    
    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    
    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    
    public String getEventVersion() { return eventVersion; }
    public void setEventVersion(String eventVersion) { this.eventVersion = eventVersion; }
    
    public String getSourceService() { return sourceService; }
    public void setSourceService(String sourceService) { this.sourceService = sourceService; }
    
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    
    public Map<String, Object> getEventData() { return eventData; }
    public void setEventData(Map<String, Object> eventData) { this.eventData = eventData; }
} 