package com.synthetics.equityswap.tradecapture.controller;

import com.synthetics.equityswap.tradecapture.service.ReferenceDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reference-data")
@CrossOrigin(origins = "*")
public class ReferenceDataController {
    
    @Autowired
    private ReferenceDataService referenceDataService;
    
    @GetMapping("/symbols")
    public ResponseEntity<List<String>> getSymbols(@RequestParam(value = "query", required = false) String query) {
        List<String> symbols = referenceDataService.getSymbols(query);
        return ResponseEntity.ok(symbols);
    }
    
    @GetMapping("/clients")
    public ResponseEntity<List<String>> getClients(@RequestParam(value = "query", required = false) String query) {
        List<String> clients = referenceDataService.getClients(query);
        return ResponseEntity.ok(clients);
    }
    
    @GetMapping("/markets")
    public ResponseEntity<List<String>> getMarkets(@RequestParam(value = "query", required = false) String query) {
        List<String> markets = referenceDataService.getMarkets(query);
        return ResponseEntity.ok(markets);
    }
    
    @GetMapping("/currencies")
    public ResponseEntity<List<String>> getCurrencies(@RequestParam(value = "query", required = false) String query) {
        List<String> currencies = referenceDataService.getCurrencies(query);
        return ResponseEntity.ok(currencies);
    }
    
    @GetMapping("/counterparties")
    public ResponseEntity<List<String>> getCounterparties(@RequestParam(value = "query", required = false) String query) {
        List<String> counterparties = referenceDataService.getCounterparties(query);
        return ResponseEntity.ok(counterparties);
    }
    
    @GetMapping("/risk-levels")
    public ResponseEntity<List<String>> getRiskLevels() {
        List<String> riskLevels = Arrays.asList("LOW", "MEDIUM", "HIGH", "CRITICAL");
        return ResponseEntity.ok(riskLevels);
    }
    
    @GetMapping("/trade-sides")
    public ResponseEntity<List<String>> getTradeSides() {
        List<String> tradeSides = Arrays.asList("BUY", "SELL");
        return ResponseEntity.ok(tradeSides);
    }
    
    @GetMapping("/all")
    public ResponseEntity<Object> getAllReferenceData() {
        return ResponseEntity.ok(referenceDataService.getAllReferenceData());
    }
} 