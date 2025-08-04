package com.synthetics.equityswap.tradecapture;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Trade Capture & Enrichment Service
 * 
 * Transforms cash trades into derivative contracts with enrichment and validation
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableKafka
public class TradeCaptureApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(TradeCaptureApplication.class, args);
    }
} 