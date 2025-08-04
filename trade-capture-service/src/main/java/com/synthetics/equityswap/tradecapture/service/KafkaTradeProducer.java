package com.synthetics.equityswap.tradecapture.service;

import com.synthetics.equityswap.tradecapture.model.RawTradeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Kafka Producer for sending raw trade messages (for testing purposes)
 */
@Service
public class KafkaTradeProducer {

    private static final Logger logger = LoggerFactory.getLogger(KafkaTradeProducer.class);

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.raw-trades:raw-trades}")
    private String rawTradesTopic;

    /**
     * Send a raw trade message to Kafka
     */
    public CompletableFuture<SendResult<String, Object>> sendRawTrade(RawTradeMessage rawTradeMessage) {
        String messageId = rawTradeMessage.getMessageId();
        
        logger.info("Sending raw trade message: {} to topic: {}", messageId, rawTradesTopic);
        
        return kafkaTemplate.send(rawTradesTopic, messageId, rawTradeMessage)
                .whenComplete((result, throwable) -> {
                    if (throwable == null) {
                        logger.info("Successfully sent raw trade message: {} to topic: {} at offset: {}", 
                                  messageId, rawTradesTopic, result.getRecordMetadata().offset());
                    } else {
                        logger.error("Failed to send raw trade message: {} to topic: {}", messageId, rawTradesTopic, throwable);
                    }
                });
    }

    /**
     * Create and send a sample raw trade message
     */
    public CompletableFuture<SendResult<String, Object>> sendSampleRawTrade() {
        RawTradeMessage sampleTrade = createSampleRawTrade();
        return sendRawTrade(sampleTrade);
    }

    /**
     * Create a sample raw trade message for testing
     */
    private RawTradeMessage createSampleRawTrade() {
        String messageId = "MSG-" + UUID.randomUUID().toString().substring(0, 8);
        
        return new RawTradeMessage(
            messageId,
            "TRADING_SYSTEM_A",
            "TRADE-" + System.currentTimeMillis(),
            "TSLA",
            500,
            new BigDecimal("250.50"),
            "BUY",
            "2024-01-20"
        );
    }

    /**
     * Create and send a custom raw trade message
     */
    public CompletableFuture<SendResult<String, Object>> sendCustomRawTrade(
            String sourceSystem, String tradeId, String symbol, Integer quantity, 
            BigDecimal price, String side, String tradeDate) {
        
        String messageId = "MSG-" + UUID.randomUUID().toString().substring(0, 8);
        
        RawTradeMessage customTrade = new RawTradeMessage(
            messageId,
            sourceSystem,
            tradeId,
            symbol,
            quantity,
            price,
            side,
            tradeDate
        );
        
        return sendRawTrade(customTrade);
    }

    /**
     * Send multiple sample raw trade messages
     */
    public void sendMultipleSampleTrades(int count) {
        logger.info("Sending {} sample raw trade messages", count);
        
        for (int i = 0; i < count; i++) {
            try {
                sendSampleRawTrade();
                Thread.sleep(100); // Small delay between messages
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
} 