package com.synthetics.equityswap.tradecapture.enrichment;

/**
 * Enrichment categories for classification
 * Separated into Economic and Non-Economic rules for different user access
 */
public enum EnrichmentCategory {
    // ECONOMIC RULES - Managed by Trading Desk, Risk Management
    SPREAD("Spread calculation and application rules", true),
    PRICING("Pricing and valuation rules", true),
    MARGIN("Margin calculation rules", true),
    FEES("Fee calculation and application rules", true),
    CURRENCY("Currency conversion and FX rules", true),
    VALUATION("Mark-to-market and valuation rules", true),
    
    // NON-ECONOMIC RULES - Managed by Operations, Compliance
    SCHEDULE("Payment and reset schedule generation rules", false),
    LEG_STRUCTURE("Equity and interest leg structure rules", false),
    COUNTERPARTY("Counterparty and credit terms rules", false),
    REFERENCE_DATA("Reference data enrichment rules", false),
    DOCUMENTATION("Documentation and legal terms rules", false),
    COMPLIANCE("Compliance and regulatory rules", false),
    SETTLEMENT("Settlement and clearing rules", false),
    REPORTING("Reporting and disclosure rules", false);
    
    private final String description;
    private final boolean isEconomic;
    
    EnrichmentCategory(String description, boolean isEconomic) {
        this.description = description;
        this.isEconomic = isEconomic;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isEconomic() {
        return isEconomic;
    }
    
    public boolean isNonEconomic() {
        return !isEconomic;
    }
    
    /**
     * Get all economic categories
     */
    public static EnrichmentCategory[] getEconomicCategories() {
        return java.util.Arrays.stream(values())
            .filter(EnrichmentCategory::isEconomic)
            .toArray(EnrichmentCategory[]::new);
    }
    
    /**
     * Get all non-economic categories
     */
    public static EnrichmentCategory[] getNonEconomicCategories() {
        return java.util.Arrays.stream(values())
            .filter(EnrichmentCategory::isNonEconomic)
            .toArray(EnrichmentCategory[]::new);
    }
} 