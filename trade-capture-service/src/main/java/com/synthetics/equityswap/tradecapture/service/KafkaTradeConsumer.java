package com.synthetics.equityswap.tradecapture.service;

import com.synthetics.equityswap.tradecapture.model.RawTradeMessage;
import com.synthetics.equityswap.tradecapture.model.Trade;
import com.synthetics.equityswap.tradecapture.repository.TradeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Kafka Consumer for processing raw trade messages from upstream systems
 */
@Service
public class KafkaTradeConsumer {

    private static final Logger logger = LoggerFactory.getLogger(KafkaTradeConsumer.class);

    @Autowired
    private TradeRepository tradeRepository;

    @Autowired
    private TradeValidationService tradeValidationService;

    @Autowired
    private ReferenceDataEnrichmentService referenceDataEnrichmentService;

    @Autowired
    private TradeTransformationService tradeTransformationService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Consume raw trade messages from Kafka topic
     */
    @KafkaListener(
        topics = "${kafka.topics.raw-trades:raw-trades}",
        groupId = "${spring.kafka.consumer.group-id:trade-capture-group}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeRawTrade(
            @Payload RawTradeMessage rawTradeMessage,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) Integer partition,
            @Header(KafkaHeaders.OFFSET) Long offset) {

        logger.info("Received raw trade message: {} from topic: {}, partition: {}, offset: {}", 
                   rawTradeMessage.getMessageId(), topic, partition, offset);

        try {
            // Process the raw trade message
            Map<String, Object> processingResult = processRawTrade(rawTradeMessage);
            
            // Publish processing result to output topic
            publishProcessingResult(rawTradeMessage.getMessageId(), processingResult);
            
            logger.info("Successfully processed raw trade message: {}", rawTradeMessage.getMessageId());
            
        } catch (Exception e) {
            logger.error("Error processing raw trade message: {}", rawTradeMessage.getMessageId(), e);
            
            // Publish error to dead letter queue
            publishToDeadLetterQueue(rawTradeMessage, e.getMessage());
        }
    }

    /**
     * Process raw trade message through the full lifecycle
     */
    private Map<String, Object> processRawTrade(RawTradeMessage rawTradeMessage) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. Convert raw message to Trade entity
        Trade trade = convertRawMessageToTrade(rawTradeMessage);
        
        // 2. Validate trade
        Map<String, Object> validationResult = tradeValidationService.validateTrade(trade);
        boolean isValidationPassed = (Boolean) validationResult.get("overallValid");
        
        if (!isValidationPassed) {
            result.put("status", "VALIDATION_FAILED");
            result.put("message", "Trade validation failed");
            result.put("validationDetails", validationResult);
            result.put("rawMessage", rawTradeMessage);
            return result;
        }
        
        // 3. Reference data enrichment
        Map<String, Object> enrichmentResult = referenceDataEnrichmentService.enrichTradeWithReferenceData(trade);
        Map<String, Object> referenceValidation = referenceDataEnrichmentService.validateAgainstReferenceData(trade);
        boolean isReferenceValid = (Boolean) referenceValidation.get("isValid");
        
        if (!isReferenceValid) {
            result.put("status", "REFERENCE_DATA_FAILED");
            result.put("message", "Reference data validation failed");
            result.put("referenceValidation", referenceValidation);
            result.put("rawMessage", rawTradeMessage);
            return result;
        }
        
        // 4. Save validated trade to database
        Trade savedTrade = tradeRepository.save(trade);
        logger.info("Saved trade to database: {}", savedTrade.getTradeId());
        
        // 5. Transform to derivative (if eligible)
        Map<String, Object> transformationEligibility = tradeTransformationService.validateTransformationEligibility(savedTrade);
        boolean isEligibleForTransformation = (Boolean) transformationEligibility.get("isEligible");
        
        Map<String, Object> transformationResult = null;
        Map<String, Object> blotterEntry = null;
        
        if (isEligibleForTransformation) {
            transformationResult = tradeTransformationService.transformCashToDerivative(savedTrade);
            Map<String, Object> derivativeTrade = (Map<String, Object>) transformationResult.get("derivativeTrade");
            blotterEntry = tradeTransformationService.createSwapBlotter(derivativeTrade);
        }
        
        // 6. Build comprehensive result
        result.put("status", "SUCCESS");
        result.put("message", "Raw trade processed successfully");
        result.put("messageId", rawTradeMessage.getMessageId());
        result.put("trade", savedTrade);
        result.put("validation", validationResult);
        result.put("enrichment", enrichmentResult);
        result.put("referenceValidation", referenceValidation);
        result.put("transformationEligible", isEligibleForTransformation);
        
        if (transformationResult != null) {
            result.put("transformation", transformationResult);
            result.put("blotterEntry", blotterEntry);
        }
        
        return result;
    }

    /**
     * Convert raw trade message to Trade entity
     */
    private Trade convertRawMessageToTrade(RawTradeMessage rawTradeMessage) {
        Trade trade = new Trade();
        trade.setTradeId(rawTradeMessage.getTradeId());
        trade.setSymbol(rawTradeMessage.getSymbol());
        trade.setQuantity(rawTradeMessage.getQuantity());
        trade.setPrice(rawTradeMessage.getPrice());
        trade.setSide(rawTradeMessage.getSide());
        trade.setTradeDate(rawTradeMessage.getTradeDate());
        trade.setCreatedAt(LocalDateTime.now());
        trade.setUpdatedAt(LocalDateTime.now());
        return trade;
    }

    /**
     * Publish processing result to output topic
     */
    private void publishProcessingResult(String messageId, Map<String, Object> processingResult) {
        String outputTopic = "processed-trades";
        kafkaTemplate.send(outputTopic, messageId, processingResult);
        logger.info("Published processing result for message: {} to topic: {}", messageId, outputTopic);
    }

    /**
     * Publish failed message to dead letter queue
     */
    private void publishToDeadLetterQueue(RawTradeMessage rawTradeMessage, String errorMessage) {
        Map<String, Object> deadLetterMessage = new HashMap<>();
        deadLetterMessage.put("originalMessage", rawTradeMessage);
        deadLetterMessage.put("errorMessage", errorMessage);
        deadLetterMessage.put("timestamp", LocalDateTime.now());
        deadLetterMessage.put("retryCount", 0);
        
        String deadLetterTopic = "trade-capture-dlq";
        kafkaTemplate.send(deadLetterTopic, rawTradeMessage.getMessageId(), deadLetterMessage);
        logger.info("Published message: {} to dead letter queue: {}", rawTradeMessage.getMessageId(), deadLetterTopic);
    }
} 