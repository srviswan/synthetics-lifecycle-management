package com.synthetics.equityswap.tradecapture.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Enriched Swap Blotter representing the fully processed swap trade
 * This is the target data structure that enrichment rules populate
 */
public class EnrichedSwapBlotter {
    
    // Basic trade information
    private String tradeId;
    private String blotterId;
    private String symbol;
    private BigDecimal quantity;
    private BigDecimal price;
    private String side;
    private String tradeDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Enrichment fields that rules can modify
    private BigDecimal spread;
    private BigDecimal fee;
    private BigDecimal notional;
    private String currency;
    private LocalDate maturityDate;
    private String counterparty;
    private String client;
    private String market;
    
    // Schedule information
    private Map<String, Object> equitySchedule;
    private Map<String, Object> interestSchedule;
    private List<LocalDate> resetDates;
    private List<LocalDate> paymentDates;
    
    // Risk and compliance
    private String riskLevel;
    private String complianceStatus;
    private Map<String, Object> riskMetrics;
    
    // Metadata
    private Map<String, Object> enrichmentMetadata;
    private List<String> appliedRules;
    private String processingStatus;
    
    // Constructors
    public EnrichedSwapBlotter() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.processingStatus = "PENDING";
    }
    
    public EnrichedSwapBlotter(RawTradeMessage rawTrade) {
        this();
        this.tradeId = rawTrade.getTradeId();
        this.symbol = rawTrade.getSymbol();
        this.quantity = rawTrade.getQuantity() != null ? BigDecimal.valueOf(rawTrade.getQuantity()) : null;
        this.price = rawTrade.getPrice();
        this.side = rawTrade.getSide();
        this.tradeDate = rawTrade.getTradeDate();
        this.client = rawTrade.getClient();
        this.counterparty = rawTrade.getCounterparty();
        this.market = rawTrade.getMarket();
    }
    
    // Getters and Setters
    public String getTradeId() {
        return tradeId;
    }
    
    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }
    
    public String getBlotterId() {
        return blotterId;
    }
    
    public void setBlotterId(String blotterId) {
        this.blotterId = blotterId;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
    
    public BigDecimal getQuantity() {
        return quantity;
    }
    
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public String getSide() {
        return side;
    }
    
    public void setSide(String side) {
        this.side = side;
    }
    
    public String getTradeDate() {
        return tradeDate;
    }
    
    public void setTradeDate(String tradeDate) {
        this.tradeDate = tradeDate;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public BigDecimal getSpread() {
        return spread;
    }
    
    public void setSpread(BigDecimal spread) {
        this.spread = spread;
    }
    
    public BigDecimal getFee() {
        return fee;
    }
    
    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
    
    public BigDecimal getNotional() {
        return notional;
    }
    
    public void setNotional(BigDecimal notional) {
        this.notional = notional;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public LocalDate getMaturityDate() {
        return maturityDate;
    }
    
    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }
    
    public String getCounterparty() {
        return counterparty;
    }
    
    public void setCounterparty(String counterparty) {
        this.counterparty = counterparty;
    }
    
    public String getClient() {
        return client;
    }
    
    public void setClient(String client) {
        this.client = client;
    }
    
    public String getMarket() {
        return market;
    }
    
    public void setMarket(String market) {
        this.market = market;
    }
    
    public Map<String, Object> getEquitySchedule() {
        return equitySchedule;
    }
    
    public void setEquitySchedule(Map<String, Object> equitySchedule) {
        this.equitySchedule = equitySchedule;
    }
    
    public Map<String, Object> getInterestSchedule() {
        return interestSchedule;
    }
    
    public void setInterestSchedule(Map<String, Object> interestSchedule) {
        this.interestSchedule = interestSchedule;
    }
    
    public List<LocalDate> getResetDates() {
        return resetDates;
    }
    
    public void setResetDates(List<LocalDate> resetDates) {
        this.resetDates = resetDates;
    }
    
    public List<LocalDate> getPaymentDates() {
        return paymentDates;
    }
    
    public void setPaymentDates(List<LocalDate> paymentDates) {
        this.paymentDates = paymentDates;
    }
    
    public String getRiskLevel() {
        return riskLevel;
    }
    
    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
    
    public String getComplianceStatus() {
        return complianceStatus;
    }
    
    public void setComplianceStatus(String complianceStatus) {
        this.complianceStatus = complianceStatus;
    }
    
    public Map<String, Object> getRiskMetrics() {
        return riskMetrics;
    }
    
    public void setRiskMetrics(Map<String, Object> riskMetrics) {
        this.riskMetrics = riskMetrics;
    }
    
    public Map<String, Object> getEnrichmentMetadata() {
        return enrichmentMetadata;
    }
    
    public void setEnrichmentMetadata(Map<String, Object> enrichmentMetadata) {
        this.enrichmentMetadata = enrichmentMetadata;
    }
    
    public List<String> getAppliedRules() {
        return appliedRules;
    }
    
    public void setAppliedRules(List<String> appliedRules) {
        this.appliedRules = appliedRules;
    }
    
    public String getProcessingStatus() {
        return processingStatus;
    }
    
    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }
    
    @Override
    public String toString() {
        return "EnrichedSwapBlotter{" +
                "tradeId='" + tradeId + '\'' +
                ", blotterId='" + blotterId + '\'' +
                ", symbol='" + symbol + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", side='" + side + '\'' +
                ", spread=" + spread +
                ", fee=" + fee +
                ", notional=" + notional +
                ", currency='" + currency + '\'' +
                ", client='" + client + '\'' +
                ", market='" + market + '\'' +
                ", processingStatus='" + processingStatus + '\'' +
                '}';
    }
} 