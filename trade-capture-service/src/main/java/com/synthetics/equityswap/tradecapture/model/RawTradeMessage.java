package com.synthetics.equityswap.tradecapture.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Raw trade message from upstream systems via Kafka
 */
public class RawTradeMessage {

    @JsonProperty("messageId")
    private String messageId;

    @JsonProperty("sourceSystem")
    private String sourceSystem;

    @JsonProperty("tradeId")
    private String tradeId;

    @JsonProperty("symbol")
    private String symbol;

    @JsonProperty("quantity")
    private Integer quantity;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("side")
    private String side;

    @JsonProperty("tradeDate")
    private String tradeDate;

    @JsonProperty("counterparty")
    private String counterparty;

    @JsonProperty("traderId")
    private String traderId;

    @JsonProperty("orderId")
    private String orderId;

    @JsonProperty("executionVenue")
    private String executionVenue;

    @JsonProperty("client")
    private String client;

    @JsonProperty("market")
    private String market;

    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @JsonProperty("messageType")
    private String messageType = "RAW_TRADE";

    // Constructors
    public RawTradeMessage() {}

    public RawTradeMessage(String messageId, String sourceSystem, String tradeId, String symbol, 
                          Integer quantity, BigDecimal price, String side, String tradeDate) {
        this.messageId = messageId;
        this.sourceSystem = sourceSystem;
        this.tradeId = tradeId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.side = side;
        this.tradeDate = tradeDate;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getSourceSystem() {
        return sourceSystem;
    }

    public void setSourceSystem(String sourceSystem) {
        this.sourceSystem = sourceSystem;
    }

    public String getTradeId() {
        return tradeId;
    }

    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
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

    public String getCounterparty() {
        return counterparty;
    }

    public void setCounterparty(String counterparty) {
        this.counterparty = counterparty;
    }

    public String getTraderId() {
        return traderId;
    }

    public void setTraderId(String traderId) {
        this.traderId = traderId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getExecutionVenue() {
        return executionVenue;
    }

    public void setExecutionVenue(String executionVenue) {
        this.executionVenue = executionVenue;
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

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    @Override
    public String toString() {
        return "RawTradeMessage{" +
                "messageId='" + messageId + '\'' +
                ", sourceSystem='" + sourceSystem + '\'' +
                ", tradeId='" + tradeId + '\'' +
                ", symbol='" + symbol + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", side='" + side + '\'' +
                ", tradeDate='" + tradeDate + '\'' +
                ", counterparty='" + counterparty + '\'' +
                ", traderId='" + traderId + '\'' +
                ", orderId='" + orderId + '\'' +
                ", executionVenue='" + executionVenue + '\'' +
                ", client='" + client + '\'' +
                ", market='" + market + '\'' +
                ", timestamp=" + timestamp +
                ", messageType='" + messageType + '\'' +
                '}';
    }
} 