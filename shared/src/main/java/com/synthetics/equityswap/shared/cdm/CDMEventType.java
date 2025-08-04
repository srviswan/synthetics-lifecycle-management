package com.synthetics.equityswap.shared.cdm;

/**
 * CDM Event Types following FINOS CDM standard
 * Based on https://github.com/finos/common-domain-model
 */
public enum CDMEventType {
    
    // Trade Events (CDM Trade Domain)
    TRADE_RECEIVED("TradeReceived"),
    TRADE_VALIDATED("TradeValidated"),
    TRADE_ENRICHED("TradeEnriched"),
    TRADE_REJECTED("TradeRejected"),
    TRADE_RECONCILED("TradeReconciled"),
    
    // Contract Events (CDM Contract Domain)
    CONTRACT_CREATED("ContractCreated"),
    CONTRACT_ACTIVATED("ContractActivated"),
    CONTRACT_AMENDED("ContractAmended"),
    CONTRACT_NOVATED("ContractNovated"),
    CONTRACT_TERMINATED("ContractTerminated"),
    CONTRACT_VERSIONED("ContractVersioned"),
    
    // Position Events (CDM Position Domain)
    POSITION_CREATED("PositionCreated"),
    POSITION_INCREASED("PositionIncreased"),
    POSITION_DECREASED("PositionDecreased"),
    POSITION_CLOSED("PositionClosed"),
    POSITION_ADJUSTED("PositionAdjusted"),
    
    // Settlement Events (CDM Settlement Domain)
    SETTLEMENT_INITIATED("SettlementInitiated"),
    SETTLEMENT_CONFIRMED("SettlementConfirmed"),
    SETTLEMENT_FAILED("SettlementFailed"),
    PAYMENT_INSTRUCTION_CREATED("PaymentInstructionCreated"),
    PAYMENT_INSTRUCTION_SENT("PaymentInstructionSent"),
    
    // Pricing Events (CDM Pricing Domain)
    PRICE_UPDATED("PriceUpdated"),
    VALUATION_CALCULATED("ValuationCalculated"),
    MARGIN_CALCULATED("MarginCalculated"),
    PNL_CALCULATED("PnLCalculated"),
    
    // Cashflow Events (CDM Cashflow Domain)
    CASHFLOW_CREATED("CashflowCreated"),
    CASHFLOW_SCHEDULED("CashflowScheduled"),
    CASHFLOW_PAID("CashflowPaid"),
    CASHFLOW_CANCELLED("CashflowCancelled"),
    
    // Reset Events (CDM Reset Domain)
    RESET_EVENT("ResetEvent"),
    END_OF_DAY_RESET("EndOfDayReset"),
    SYSTEM_RESET("SystemReset"),
    CALCULATION_RESET("CalculationReset"),
    
    // Lifecycle Events (CDM Lifecycle Domain)
    LIFECYCLE_EVENT("LifecycleEvent"),
    EXERCISE_EVENT("ExerciseEvent"),
    ASSIGNMENT_EVENT("AssignmentEvent"),
    EXPIRY_EVENT("ExpiryEvent");
    
    private final String eventTypeName;
    
    CDMEventType(String eventTypeName) {
        this.eventTypeName = eventTypeName;
    }
    
    public String getEventTypeName() {
        return eventTypeName;
    }
} 